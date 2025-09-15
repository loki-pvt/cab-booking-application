package com.cabbooking.controller;

import com.cabbooking.model.RideRequest;
import com.cabbooking.service.RideRequestService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(RideRequestController.class)
@AutoConfigureMockMvc(addFilters = false)
class RideRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Mock the service layer since @WebMvcTest doesn’t load it
    @MockBean
    private RideRequestService rideRequestService;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void testCreateRideRequest() throws Exception {
        RideRequest request = new RideRequest();
        request.setCustomerId(1L);
        request.setPickupLocation("A");
        request.setDropLocation("B");

        RideRequest savedRequest = new RideRequest();
        savedRequest.setCustomerId(1L);
        savedRequest.setPickupLocation("A");
        savedRequest.setDropLocation("B");
        savedRequest.setStatus("PENDING");

        Mockito.when(rideRequestService.createRideRequest(Mockito.any(RideRequest.class)))
               .thenReturn(savedRequest);

        mockMvc.perform(post("/ride-requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1L))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}
