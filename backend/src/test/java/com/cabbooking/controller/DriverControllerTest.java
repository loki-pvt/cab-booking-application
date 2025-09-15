package com.cabbooking.controller;

import com.cabbooking.model.Driver;
import com.cabbooking.service.DriverService;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.dto.StatusUpdateDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DriverController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters
class DriverControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DriverService driverService;

    @MockBean
    private DriverRepository driverRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateDriver() throws Exception {
        Driver driver = new Driver();
        driver.setName("John");

        Mockito.when(driverService.createDriver(Mockito.any(Driver.class))).thenReturn(driver);

        mockMvc.perform(post("/drivers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(driver)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void testGetAllDrivers() throws Exception {
        Driver d1 = new Driver();
        d1.setName("John");
        Driver d2 = new Driver();
        d2.setName("Mike");

        Mockito.when(driverService.getAllDrivers()).thenReturn(Arrays.asList(d1, d2));

        mockMvc.perform(get("/drivers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testUpdateDriverStatus() throws Exception {
        StatusUpdateDTO dto = new StatusUpdateDTO();
        dto.setStatus("BUSY");

        Driver driver = new Driver();
        driver.setId(1L);
        driver.setStatus("BUSY");

        // Mock service call (not repository!)
        Mockito.when(driverService.updateDriverStatus(
                Mockito.eq(1L),
                Mockito.any(StatusUpdateDTO.class)
        )).thenAnswer(invocation -> ResponseEntity.ok(driver));


        mockMvc.perform(put("/drivers/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BUSY"));
    }


    @Test
    void testUpdateDriverLocation() throws Exception {
        Map<String, String> locationData = new HashMap<>();
        locationData.put("city", "CityA");
        locationData.put("state", "StateA");
        locationData.put("pincode", "12345");

        // Mock service call instead of repository
        Mockito.when(driverService.updateDriverLocation(Mockito.eq(1L), Mockito.anyMap()))
               .thenAnswer(invocation -> ResponseEntity.ok("Location updated successfully."));

        mockMvc.perform(put("/drivers/1/location")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(locationData)))
                .andExpect(status().isOk())
                .andExpect(content().string("Location updated successfully."));
    }

}
