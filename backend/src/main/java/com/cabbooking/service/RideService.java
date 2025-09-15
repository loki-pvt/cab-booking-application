package com.cabbooking.service;

import com.cabbooking.exception.DriverNotFoundException;
import com.cabbooking.exception.RideNotFoundException;
import com.cabbooking.exception.RideRequestNotFoundException;
import com.cabbooking.model.Driver;
import com.cabbooking.model.Ride;
import com.cabbooking.model.RideRequest;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.repository.RideRepository;
import com.cabbooking.repository.RideRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepo;

    @Autowired
    private DriverRepository driverRepo;

    @Autowired
    private RideRequestRepository rideRequestRepo;
    
    public List<Ride> getAllRides() {
        return rideRepo.findAll();
    }


    public List<Ride> getRidesByDriverEmail(String driverEmail) {
        Driver driver = driverRepo.findByEmail(driverEmail);
        if (driver == null) {
            throw new DriverNotFoundException("Driver not found with email: " + driverEmail);
        }
        return rideRepo.findByDriverId(driver.getId());
    }

    // 2. Latest ride for a customer
    public Ride getLatestRideForCustomer(Long customerId) {
        Ride latest = rideRepo.findTopByCustomerIdOrderByIdDesc(customerId);
        if (latest == null) {
            throw new RideNotFoundException("No rides found for customer ID: " + customerId);
        }
        return latest;
    }

    public List<Ride> getRidesByCustomerId(Long customerId) {
        return rideRepo.findByCustomerId(customerId);
    }

    public String endRideAndSave(Long requestId) {
        RideRequest request = rideRequestRepo.findById(requestId)
                .orElseThrow(() -> new RideRequestNotFoundException("Ride request not found with ID: " + requestId));

        if (!"RIDE_ENDED".equalsIgnoreCase(request.getStatus())) {
            return "Ride is not marked as ended yet.";
        }

        boolean exists = rideRepo.existsByCustomerIdAndPickupTime(
                request.getCustomerId(), request.getPickupTime());
        if (exists) {
            return "Ride already stored for this session.";
        }

        Ride ride = new Ride();
        ride.setCustomerId(request.getCustomerId());
        ride.setCustomerName(request.getCustomerName());
        ride.setDriverId(request.getDriverId());
        ride.setDriverEmail(request.getDriverEmail());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setPickupTime(request.getPickupTime());
        ride.setRideTime(LocalDateTime.now());
        ride.setFare(request.getTotalFare());
        ride.setStatus("COMPLETED");

        rideRepo.save(ride);
        return "Ride ended and saved to ride history.";
    }

   
    public List<Ride> getPreviousRides(Long driverId) {
        return rideRepo.findByDriverIdAndStatus(driverId, "COMPLETED");
    }

    public Map<String, Map<String, Double>> getDriverEarningsAnalytics(Long driverId) {
        if (!driverRepo.existsById(driverId)) {
            throw new DriverNotFoundException("Driver with ID " + driverId + " not found.");
        }

        List<Ride> rides = rideRepo.findByDriverIdAndStatus(driverId, "COMPLETED");

        Map<String, Double> daily = new LinkedHashMap<>();
        Map<String, Double> weekly = new LinkedHashMap<>();
        Map<String, Double> monthly = new LinkedHashMap<>();

        for (Ride ride : rides) {
            LocalDateTime time = ride.getRideTime();
            double fare = ride.getFare();

            // Daily: yyyy-MM-dd
            String dayKey = time.toLocalDate().toString();
            daily.put(dayKey, daily.getOrDefault(dayKey, 0.0) + fare);

            // Weekly: yyyy-WW
            int week = time.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear());
            String weekKey = time.getYear() + "-W" + week;
            weekly.put(weekKey, weekly.getOrDefault(weekKey, 0.0) + fare);

            // Monthly: yyyy-MM
            String monthKey = time.getYear() + "-" + String.format("%02d", time.getMonthValue());
            monthly.put(monthKey, monthly.getOrDefault(monthKey, 0.0) + fare);
        }

        Map<String, Map<String, Double>> response = new HashMap<>();
        response.put("daily", daily);
        response.put("weekly", weekly);
        response.put("monthly", monthly);

        return response;
    }
}
