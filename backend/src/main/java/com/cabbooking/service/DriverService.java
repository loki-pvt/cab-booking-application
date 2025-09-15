package com.cabbooking.service;

import com.cabbooking.exception.DriverNotFoundException;
import com.cabbooking.model.Driver;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.dto.StatusUpdateDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.*;

@Service
public class DriverService {

    @Autowired
    private DriverRepository driverRepository;

    public Driver createDriver(Driver driver) {
        return driverRepository.save(driver);
    }

    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    public Driver getDriverById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new DriverNotFoundException("Driver not found with id: " + id));
    }

    public void deleteDriver(Long id) {
        if (!driverRepository.existsById(id)) {
            throw new DriverNotFoundException("Cannot delete. Driver not found with id: " + id);
        }
        driverRepository.deleteById(id);
    }

    public Driver getDriverByEmail(String email) {
        Driver driver = driverRepository.findByEmail(email);
        if (driver == null) {
            throw new DriverNotFoundException("Driver not found with email: " + email);
        }
        return driver;
    }

    public ResponseEntity<?> updateDriver(Long id, Driver incoming) {
        return driverRepository.findById(id)
                .<ResponseEntity<?>>map(existing -> {
                    existing.setName(incoming.getName());
                    existing.setEmail(incoming.getEmail());
                    existing.setPhone(incoming.getPhone());
                    existing.setVehicleType(incoming.getVehicleType());
                    return ResponseEntity.ok(driverRepository.save(existing));
                })
                .orElseGet(() -> ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Driver not found with id " + id));
    }

    public ResponseEntity<?> updateDriverStatus(Long id, StatusUpdateDTO statusDTO) {
        return driverRepository.findById(id)
                .<ResponseEntity<?>>map(driver -> {
                    driver.setStatus(statusDTO.getStatus());
                    driverRepository.save(driver);
                    return ResponseEntity.ok(driver);
                })
                .orElseGet(() -> ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Driver not found with id " + id));
    }

    public ResponseEntity<?> updateDriverLocation(Long id, Map<String, String> locationData) {
        Optional<Driver> optionalDriver = driverRepository.findById(id);
        if (optionalDriver.isPresent()) {
            Driver driver = optionalDriver.get();
            driver.setCity(locationData.get("city"));
            driver.setState(locationData.get("state"));
            driver.setPincode(locationData.get("pincode"));
            driverRepository.save(driver);
            return ResponseEntity.ok("Location updated successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Driver not found.");
        }
    }
}
