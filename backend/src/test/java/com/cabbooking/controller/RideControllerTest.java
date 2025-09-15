package com.cabbooking.controller;

import com.cabbooking.model.Ride;
import com.cabbooking.service.RideService;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RideController.class)
@AutoConfigureMockMvc(addFilters = false)
class RideControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RideService rideService;  // ✅ Mock the service, not repos

    @Test
    void testGetRidesByDriverEmail_Found() throws Exception {
        Ride ride = new Ride();
        ride.setId(100L);

        Mockito.when(rideService.getRidesByDriverEmail("driver@example.com"))
               .thenReturn(List.of(ride));

        mockMvc.perform(get("/rides/assigned/driver@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100L));
    }

    @Test
    void testGetRidesByDriverEmail_NotFound() throws Exception {
        Mockito.when(rideService.getRidesByDriverEmail("driver@example.com"))
               .thenReturn(List.of());

        mockMvc.perform(get("/rides/assigned/driver@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetLatestRideForCustomer_Found() throws Exception {
        Ride ride = new Ride();
        ride.setId(1L);

        Mockito.when(rideService.getLatestRideForCustomer(1L))
               .thenReturn(ride);

        mockMvc.perform(get("/rides/customer/1/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void testGetLatestRideForCustomer_NotFound() throws Exception {
        Mockito.when(rideService.getLatestRideForCustomer(1L))
               .thenReturn(null);

        mockMvc.perform(get("/rides/customer/1/latest"))
                .andExpect(status().isOk())  // since controller always returns ok
                .andExpect(content().string("")); // body will be empty
    }

    @Test
    void testGetRidesByCustomerId() throws Exception {
        Ride ride1 = new Ride();
        ride1.setId(1L);
        Ride ride2 = new Ride();
        ride2.setId(2L);

        Mockito.when(rideService.getRidesByCustomerId(1L))
               .thenReturn(Arrays.asList(ride1, ride2));

        mockMvc.perform(get("/rides/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
