package com.cabbooking.service;

import com.cabbooking.exception.DriverNotFoundException;
import com.cabbooking.model.Driver;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.service.DriverService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    @InjectMocks
    private DriverService driverService;

    @Test
    void testCreateDriver() {
        Driver driver = new Driver();
        driver.setName("John");

        Mockito.when(driverRepository.save(driver)).thenReturn(driver);

        Driver saved = driverService.createDriver(driver);
        assertEquals("John", saved.getName());
    }

    @Test
    void testGetAllDrivers() {
        Driver d1 = new Driver();
        d1.setName("John");
        Driver d2 = new Driver();
        d2.setName("Mike");

        Mockito.when(driverRepository.findAll()).thenReturn(Arrays.asList(d1, d2));

        List<Driver> drivers = driverService.getAllDrivers();
        assertEquals(2, drivers.size());
    }

    @Test
    void testGetDriverById_Found() {
        Driver driver = new Driver();
        driver.setName("John");

        Mockito.when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));

        Driver result = driverService.getDriverById(1L);
        assertEquals("John", result.getName());
    }

    @Test
    void testGetDriverById_NotFound() {
        Mockito.when(driverRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(DriverNotFoundException.class, () -> driverService.getDriverById(1L));
    }

    @Test
    void testDeleteDriver_Success() {
        Mockito.when(driverRepository.existsById(1L)).thenReturn(true);

        driverService.deleteDriver(1L);

        Mockito.verify(driverRepository).deleteById(1L);
    }

    @Test
    void testDeleteDriver_NotFound() {
        Mockito.when(driverRepository.existsById(1L)).thenReturn(false);
        assertThrows(DriverNotFoundException.class, () -> driverService.deleteDriver(1L));
    }

    @Test
    void testGetDriverByEmail_Found() {
        Driver driver = new Driver();
        driver.setEmail("driver@example.com");

        Mockito.when(driverRepository.findByEmail("driver@example.com")).thenReturn(driver);

        Driver result = driverService.getDriverByEmail("driver@example.com");
        assertEquals("driver@example.com", result.getEmail());
    }

    @Test
    void testGetDriverByEmail_NotFound() {
        Mockito.when(driverRepository.findByEmail("driver@example.com")).thenReturn(null);

        assertThrows(DriverNotFoundException.class, () -> driverService.getDriverByEmail("driver@example.com"));
    }
}
