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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RideServiceTest {

    @Mock
    private RideRepository rideRepo;

    @Mock
    private DriverRepository driverRepo;

    @Mock
    private RideRequestRepository rideRequestRepo;

    @InjectMocks
    private RideService rideService;

    // 1. Test getRidesByDriverEmail()
    @Test
    void testGetRidesByDriverEmail_Success() {
        Driver driver = new Driver();
        driver.setId(10L);
        driver.setEmail("driver@mail.com");

        when(driverRepo.findByEmail("driver@mail.com")).thenReturn(driver);
        when(rideRepo.findByDriverId(10L)).thenReturn(List.of(new Ride()));

        List<Ride> rides = rideService.getRidesByDriverEmail("driver@mail.com");
        assertEquals(1, rides.size());
    }

    @Test
    void testGetRidesByDriverEmail_DriverNotFound() {
        when(driverRepo.findByEmail("wrong@mail.com")).thenReturn(null);
        assertThrows(DriverNotFoundException.class,
                () -> rideService.getRidesByDriverEmail("wrong@mail.com"));
    }

    // 2. Test getLatestRideForCustomer()
    @Test
    void testGetLatestRideForCustomer_Success() {
        Ride ride = new Ride();
        ride.setCustomerId(1L);

        when(rideRepo.findTopByCustomerIdOrderByIdDesc(1L)).thenReturn(ride);

        Ride result = rideService.getLatestRideForCustomer(1L);
        assertEquals(1L, result.getCustomerId());
    }

    @Test
    void testGetLatestRideForCustomer_NotFound() {
        when(rideRepo.findTopByCustomerIdOrderByIdDesc(1L)).thenReturn(null);
        assertThrows(RideNotFoundException.class,
                () -> rideService.getLatestRideForCustomer(1L));
    }

    // 3. Test getRidesByCustomerId()
    @Test
    void testGetRidesByCustomerId() {
        when(rideRepo.findByCustomerId(1L)).thenReturn(List.of(new Ride(), new Ride()));
        List<Ride> rides = rideService.getRidesByCustomerId(1L);
        assertEquals(2, rides.size());
    }

    // 4. Test endRideAndSave()
    @Test
    void testEndRideAndSave_Success() {
        RideRequest request = new RideRequest();
        request.setId(100L);
        request.setCustomerId(1L);
        request.setCustomerName("Alice");
        request.setDriverId(10L);
        request.setDriverEmail("driver@mail.com");
        request.setPickupLocation("A");
        request.setDropLocation("B");
        request.setPickupTime(LocalDateTime.now());
        request.setTotalFare(200.0);
        request.setStatus("RIDE_ENDED");

        when(rideRequestRepo.findById(100L)).thenReturn(Optional.of(request));
        when(rideRepo.existsByCustomerIdAndPickupTime(1L, request.getPickupTime())).thenReturn(false);

        String result = rideService.endRideAndSave(100L);
        assertEquals("Ride ended and saved to ride history.", result);
        verify(rideRepo, times(1)).save(any(Ride.class));
    }

    @Test
    void testEndRideAndSave_RequestNotFound() {
        when(rideRequestRepo.findById(200L)).thenReturn(Optional.empty());
        assertThrows(RideRequestNotFoundException.class,
                () -> rideService.endRideAndSave(200L));
    }

    @Test
    void testEndRideAndSave_NotEndedYet() {
        RideRequest request = new RideRequest();
        request.setId(101L);
        request.setStatus("PENDING");

        when(rideRequestRepo.findById(101L)).thenReturn(Optional.of(request));

        String result = rideService.endRideAndSave(101L);
        assertEquals("Ride is not marked as ended yet.", result);
    }

    @Test
    void testEndRideAndSave_AlreadyExists() {
        RideRequest request = new RideRequest();
        request.setId(102L);
        request.setCustomerId(1L);
        request.setPickupTime(LocalDateTime.now());
        request.setStatus("RIDE_ENDED");

        when(rideRequestRepo.findById(102L)).thenReturn(Optional.of(request));
        when(rideRepo.existsByCustomerIdAndPickupTime(1L, request.getPickupTime())).thenReturn(true);

        String result = rideService.endRideAndSave(102L);
        assertEquals("Ride already stored for this session.", result);
    }

    // 5. Test getPreviousRides()
    @Test
    void testGetPreviousRides() {
        when(rideRepo.findByDriverIdAndStatus(10L, "COMPLETED")).thenReturn(List.of(new Ride(), new Ride()));
        List<Ride> rides = rideService.getPreviousRides(10L);
        assertEquals(2, rides.size());
    }

    // 6. Test getDriverEarningsAnalytics()
    @Test
    void testGetDriverEarningsAnalytics_Success() {
        Ride ride = new Ride();
        ride.setDriverId(10L);
        ride.setFare(100.0);
        ride.setRideTime(LocalDateTime.now());
        ride.setStatus("COMPLETED");

        when(driverRepo.existsById(10L)).thenReturn(true);
        when(rideRepo.findByDriverIdAndStatus(10L, "COMPLETED")).thenReturn(List.of(ride));

        Map<String, Map<String, Double>> analytics = rideService.getDriverEarningsAnalytics(10L);
        assertTrue(analytics.get("daily").size() > 0);
        assertTrue(analytics.get("weekly").size() > 0);
        assertTrue(analytics.get("monthly").size() > 0);
    }

    @Test
    void testGetDriverEarningsAnalytics_DriverNotFound() {
        when(driverRepo.existsById(20L)).thenReturn(false);
        assertThrows(DriverNotFoundException.class,
                () -> rideService.getDriverEarningsAnalytics(20L));
    }
}
