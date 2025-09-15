package com.cabbooking.controller;

import com.cabbooking.model.DriverRequest;
import com.cabbooking.service.DriverRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/driver-requests")
public class DriverRequestController {

    @Autowired
    private DriverRequestService driverRequestService;

    @PostMapping("/upload")
    public ResponseEntity<String> createDriverRequestWithImage(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            @RequestParam("vehicleType") String vehicleType,
            @RequestParam("profilePicture") MultipartFile profilePicture,
            @RequestParam("licenseFile") MultipartFile licenseFile,
            @RequestParam("vehicleNumberFile") MultipartFile vehicleNumberFile,
            @RequestParam("idProofFile") MultipartFile idProofFile
    ) {
        return driverRequestService.createDriverRequestWithImage(
                name, email, phone, password, vehicleType,
                profilePicture, licenseFile, vehicleNumberFile, idProofFile
        );
    }

    @GetMapping("/pending")
    public List<DriverRequest> getPendingRequests() {
        return driverRequestService.getPendingRequests();
    }

    @PutMapping("/approve/{requestId}")
    public ResponseEntity<?> approveRequest(@PathVariable Long requestId) {
        return driverRequestService.approveRequest(requestId);
    }

    @PutMapping("/reject/{requestId}")
    public ResponseEntity<?> rejectRequest(@PathVariable Long requestId) {
        return driverRequestService.rejectRequest(requestId);
    }
}
