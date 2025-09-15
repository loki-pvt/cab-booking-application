package com.cabbooking.controller;

import com.cabbooking.service.RideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/rides")
@CrossOrigin(origins = "http://localhost:4200")
public class RideController {

    @Autowired
    private RideService rideService;
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllRides() {
        return ResponseEntity.ok(rideService.getAllRides());
    }
 

    @GetMapping("/assigned/{driverEmail}")
    public ResponseEntity<?> getRidesByDriverEmail(@PathVariable String driverEmail) {
        return ResponseEntity.ok(rideService.getRidesByDriverEmail(driverEmail));
    }

    @GetMapping("/customer/{customerId}/latest")
    public ResponseEntity<?> getLatestRideForCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(rideService.getLatestRideForCustomer(customerId));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getRidesByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(rideService.getRidesByCustomerId(customerId));
    }

    @PutMapping("/end/{requestId}")
    public ResponseEntity<?> endRideAndSave(@PathVariable Long requestId) {
        String result = rideService.endRideAndSave(requestId);
        if (result.contains("already") || result.contains("not marked")) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{driverId}/previous-rides")
    public ResponseEntity<?> getPreviousRides(@PathVariable Long driverId) {
        return ResponseEntity.ok(rideService.getPreviousRides(driverId));
    }

    @GetMapping("/{driverId}/analytics")
    public ResponseEntity<?> getDriverEarningsAnalytics(@PathVariable Long driverId) {
        return ResponseEntity.ok(rideService.getDriverEarningsAnalytics(driverId));
    }
}

