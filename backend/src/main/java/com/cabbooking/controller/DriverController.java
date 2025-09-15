package com.cabbooking.controller;

import com.cabbooking.model.Driver;
import com.cabbooking.service.DriverService;
import com.cabbooking.dto.StatusUpdateDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/drivers")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @PostMapping
    public Driver createDriver(@RequestBody Driver driver) {
        return driverService.createDriver(driver);
    }

    @GetMapping
    public List<Driver> getAllDrivers() {
        return driverService.getAllDrivers();
    }

    @GetMapping("/{id}")
    public Driver getDriverById(@PathVariable Long id) {
        return driverService.getDriverById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteDriver(@PathVariable Long id) {
        driverService.deleteDriver(id);
    }
    
    @GetMapping("/email/{email}")
    public Driver getDriverByEmail(@PathVariable String email) {
        return driverService.getDriverByEmail(email);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDriver(@PathVariable Long id, @RequestBody Driver incoming) {
        return driverService.updateDriver(id, incoming);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateDriverStatus(@PathVariable Long id, @RequestBody StatusUpdateDTO statusDTO) {
        return driverService.updateDriverStatus(id, statusDTO);
    }

    @PutMapping("/{id}/location")
    public ResponseEntity<?> updateDriverLocation(@PathVariable Long id, @RequestBody Map<String, String> locationData) {
        return driverService.updateDriverLocation(id, locationData);
    }
}
