package com.cabbooking.service;

import com.cabbooking.exception.UserAlreadyExistsException;
import com.cabbooking.model.Driver;
import com.cabbooking.model.DriverRequest;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.repository.DriverRequestRepository;
import com.cabbooking.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DriverRequestService {

    @Autowired
    private DriverRequestRepository requestRepo;

    @Autowired
    private DriverRepository driverRepo;

    @Autowired
    private EmailService emailService;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String UPLOADS_DIR = System.getProperty("user.dir") + "/uploads/";

    public ResponseEntity<String> createDriverRequestWithImage(
            String name,
            String email,
            String phone,
            String password,
            String vehicleType,
            MultipartFile profilePicture,
            MultipartFile licenseFile,
            MultipartFile vehicleNumberFile,
            MultipartFile idProofFile
    ) {
        if (driverRepo.findByEmail(email) != null ||
            requestRepo.findByEmailAndStatusIn(email, List.of("PENDING", "APPROVED")).isPresent()) {
            throw new UserAlreadyExistsException("A driver with this email already exists.");
        }

        if (profilePicture.getSize() > MAX_FILE_SIZE ||
            licenseFile.getSize() > MAX_FILE_SIZE ||
            vehicleNumberFile.getSize() > MAX_FILE_SIZE ||
            idProofFile.getSize() > MAX_FILE_SIZE) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Each file must be less than " + (MAX_FILE_SIZE / (1024 * 1024)) + " MB.");
        }

        try {
            // 📂 Ensure upload directory exists
            Files.createDirectories(Paths.get(UPLOADS_DIR));

            // Save all files with unique names
            String profilePicName = UUID.randomUUID() + "_" + profilePicture.getOriginalFilename();
            String licenseFileName = UUID.randomUUID() + "_" + licenseFile.getOriginalFilename();
            String vehicleFileName = UUID.randomUUID() + "_" + vehicleNumberFile.getOriginalFilename();
            String idProofFileName = UUID.randomUUID() + "_" + idProofFile.getOriginalFilename();

            Files.copy(profilePicture.getInputStream(), Paths.get(UPLOADS_DIR + profilePicName), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(licenseFile.getInputStream(), Paths.get(UPLOADS_DIR + licenseFileName), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(vehicleNumberFile.getInputStream(), Paths.get(UPLOADS_DIR + vehicleFileName), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(idProofFile.getInputStream(), Paths.get(UPLOADS_DIR + idProofFileName), StandardCopyOption.REPLACE_EXISTING);

            // Save driver request
            DriverRequest request = new DriverRequest();
            request.setName(name);
            request.setEmail(email);
            request.setPhone(phone);
            request.setPassword(password);
            request.setVehicleType(vehicleType);
            request.setStatus("PENDING");
            request.setProfilePicturePath(profilePicName);
            request.setLicenseFilePath(licenseFileName);
            request.setVehicleNumberFilePath(vehicleFileName);
            request.setIdProofFilePath(idProofFileName);

            requestRepo.save(request);

            return ResponseEntity.ok("Driver request submitted successfully.");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to submit driver request. " + e.getMessage());
        }
    }

    public List<DriverRequest> getPendingRequests() {
        return requestRepo.findByStatus("PENDING");
    }

    public ResponseEntity<?> approveRequest(Long requestId) {
        Optional<DriverRequest> optional = requestRepo.findById(requestId);
        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Driver request not found.");
        }

        DriverRequest request = optional.get();
        request.setStatus("APPROVED");
        requestRepo.save(request);

        // Copy request data to Driver entity
        Driver driver = new Driver();
        driver.setRole("DRIVER");
        driver.setStatus("AVAILABLE");
        driver.setName(request.getName());
        driver.setEmail(request.getEmail());
        driver.setPhone(request.getPhone());
        driver.setPassword(PasswordEncoderUtil.encode(request.getPassword()));
        driver.setLicenseFilePath(request.getLicenseFilePath());
        driver.setIdProofFilePath(request.getIdProofFilePath());
        driver.setVehicleNumberFilePath(request.getVehicleNumberFilePath());
        driver.setVehicleType(request.getVehicleType());
        driver.setProfilePicture(request.getProfilePicturePath());

        driverRepo.save(driver);
        emailService.sendApprovalMail(driver.getEmail(), driver.getName());

        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body("Driver approved");
    }

    public ResponseEntity<?> rejectRequest(Long requestId) {
        Optional<DriverRequest> optional = requestRepo.findById(requestId);
        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Driver request not found.");
        }

        DriverRequest request = optional.get();
        request.setStatus("REJECTED");
        requestRepo.save(request);

        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body("Driver rejected");
    }
}
