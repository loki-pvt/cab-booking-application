package com.cabbooking.controller;

import com.cabbooking.model.RideRequest;
import com.cabbooking.service.RideRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/ride-requests")
@CrossOrigin(origins = "http://localhost:4200")
public class RideRequestController {

    @Autowired
    private RideRequestService rideRequestService;

    @PostMapping
    public ResponseEntity<RideRequest> createRideRequest(@RequestBody RideRequest rideRequest) {
        return ResponseEntity.ok(rideRequestService.createRideRequest(rideRequest));
    }

    @GetMapping("/pending")
    public List<RideRequest> getAllPending() {
        return rideRequestService.getAllPending();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> cancelRideRequest(@PathVariable Long id) {
        rideRequestService.cancelRideRequest(id);
        return ResponseEntity.ok("Ride request cancelled.");
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<?> acceptRideRequest(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return rideRequestService.acceptRideRequest(id, payload);
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<?> startRide(@PathVariable Long id) {
        return rideRequestService.startRide(id);
    }

    @PutMapping("/{id}/end")
    public ResponseEntity<?> endRide(@PathVariable Long id) {
        return rideRequestService.endRide(id);
    }

    @GetMapping("/status/{customerId}")
    public ResponseEntity<RideRequest> checkLatestStatus(@PathVariable Long customerId) {
        RideRequest latest = rideRequestService.checkLatestStatus(customerId);
        if (latest == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(latest);
    }

    @GetMapping("/assigned/{driverEmail}")
    public List<RideRequest> getAssignedRides(@PathVariable String driverEmail) {
        return rideRequestService.getAssignedRides(driverEmail);
    }

    @GetMapping("/customer/{customerId}")
    public List<RideRequest> getRequestsByCustomerId(@PathVariable Long customerId) {
        return rideRequestService.getRequestsByCustomerId(customerId);
    }
}

