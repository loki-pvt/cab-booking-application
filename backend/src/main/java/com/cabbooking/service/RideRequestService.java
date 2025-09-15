package com.cabbooking.service;

import com.cabbooking.model.Ride;
import com.cabbooking.model.RideRequest;
import com.cabbooking.model.Driver;
import com.cabbooking.repository.CustomerRepository;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.repository.RideRepository;
import com.cabbooking.repository.RideRequestRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class RideRequestService {

    @Autowired
    private RideRequestRepository rideRequestRepo;

    @Autowired
    private RideRepository rideRepo;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmailService emailService;

    // ✅ Create ride request
    public RideRequest createRideRequest(RideRequest rideRequest) {
        rideRequest.setStatus("PENDING");
        return rideRequestRepo.save(rideRequest);
    }

    // ✅ Get all pending
    public List<RideRequest> getAllPending() {
        return rideRequestRepo.findByStatus("PENDING");
    }

    // ✅ Cancel ride
    public void cancelRideRequest(Long id) {
        rideRequestRepo.deleteById(id);
    }

    // ✅ Accept ride request
    public ResponseEntity<?> acceptRideRequest(Long id, Map<String, Object> payload) {
        try {
            Optional<RideRequest> optional = rideRequestRepo.findById(id);
            if (optional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ride request not found.");
            }

            RideRequest request = optional.get();
            request.setStatus("ACCEPTED");

            if (payload.containsKey("driverEmail")) {
                request.setDriverEmail(payload.get("driverEmail").toString());
            }

            var driver = driverRepository.findByEmail(request.getDriverEmail());
            if (driver == null) throw new RuntimeException("Driver not found");

            request.setDriverId(driver.getId());
            rideRequestRepo.save(request);

            // Send invoice
            var user = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found"));

            String invoice = """
                Hello %s,

                Thank you for booking with CabBooking App!

                Ride Details:
                Pickup: %s
                Drop: %s
                Driver: %s
                Vehicle: %s
                Fare: ₹%.2f

                Regards,
                CabBooking Team
            """.formatted(
                user.getName(),
                request.getPickupLocation(),
                request.getDropLocation(),
                driver.getName(),
                driver.getVehicleType(),
                request.getTotalFare()
            );

            emailService.sendInvoiceEmail(user.getEmail(), "Your Ride Invoice", invoice);

            return ResponseEntity.ok(request);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to accept ride: " + e.getMessage()));
        }
    }

    // ✅ Start ride
    public ResponseEntity<?> startRide(Long id) {
        Optional<RideRequest> optional = rideRequestRepo.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ride request not found.");
        }

        RideRequest request = optional.get();
        if (!"ACCEPTED".equals(request.getStatus())) {
            return ResponseEntity.badRequest().body("Ride must be accepted before starting.");
        }

        request.setStatus("RIDE_STARTED");
        request.setPickupTime(LocalDateTime.now());
        rideRequestRepo.save(request);

        return ResponseEntity.ok(request);
    }

    // ✅ End ride
    public ResponseEntity<?> endRide(Long id) {
        Optional<RideRequest> optional = rideRequestRepo.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ride request not found.");
        }

        RideRequest request = optional.get();
        if (!"RIDE_STARTED".equals(request.getStatus())) {
            return ResponseEntity.badRequest().body("Ride must be started before ending.");
        }

        request.setStatus("RIDE_ENDED");
        request.setRideTime(LocalDateTime.now());
        rideRequestRepo.save(request);

        // Save ride in ride table
        boolean alreadySaved = rideRepo.existsByCustomerIdAndPickupTime(request.getCustomerId(), request.getPickupTime());
        if (!alreadySaved) {
            Ride ride = new Ride();
            ride.setCustomerId(request.getCustomerId());
            ride.setCustomerName(request.getCustomerName());
            ride.setDriverId(request.getDriverId());
            ride.setDriverEmail(request.getDriverEmail());
            ride.setPickupLocation(request.getPickupLocation());
            ride.setDropLocation(request.getDropLocation());
            ride.setPickupTime(request.getPickupTime());
            ride.setRideTime(request.getRideTime());
            ride.setFare(request.getTotalFare());
            ride.setStatus("COMPLETED");
            rideRepo.save(ride);
        }

        // Update driver earning
        Optional<Driver> optionalDriver = driverRepository.findById(request.getDriverId());
        if (optionalDriver.isPresent()) {
            Driver driver = optionalDriver.get();
            BigDecimal existingEarning = driver.getEarning() != null ? driver.getEarning() : BigDecimal.ZERO;
            BigDecimal fare = BigDecimal.valueOf(request.getTotalFare());
            driver.setEarning(existingEarning.add(fare));
            driverRepository.save(driver);
        }

        return ResponseEntity.ok("Ride successfully ended and stored.");
    }

    // ✅ Get latest status
    public RideRequest checkLatestStatus(Long customerId) {
        return rideRequestRepo.findTopByCustomerIdOrderByIdDesc(customerId);
    }

    // ✅ Get assigned rides
    public List<RideRequest> getAssignedRides(String driverEmail) {
        return rideRequestRepo.findByDriverEmail(driverEmail);
    }

    // ✅ Get all rides by customer
    public List<RideRequest> getRequestsByCustomerId(Long customerId) {
        return rideRequestRepo.findByCustomerId(customerId);
    }
}
