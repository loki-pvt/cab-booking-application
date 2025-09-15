package com.cabbooking.service;

import com.cabbooking.dto.WithdrawRequest;
import com.cabbooking.exception.DriverNotFoundException;
import com.cabbooking.exception.InsufficientBalanceException;
import com.cabbooking.model.Driver;
import com.cabbooking.model.Withdrawal;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.repository.WithdrawalRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.Mock;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WithdrawalServiceTest {

    private WithdrawalService withdrawalService;
    
    @Mock
    private DriverRepository driverRepository;
    @Mock
    private WithdrawalRepository withdrawalRepository;

    @BeforeEach
    void setup() {
        driverRepository = Mockito.mock(DriverRepository.class);
        withdrawalRepository = Mockito.mock(WithdrawalRepository.class);
        withdrawalService = new WithdrawalService();
        withdrawalService.driverRepository = driverRepository;
        withdrawalService.withdrawalRepository = withdrawalRepository;
    }

    @Test
    void testGetAvailableBalance_ReturnsBalance() {
        Driver driver = new Driver();
        driver.setEmail("driver@example.com");
        driver.setEarning(BigDecimal.valueOf(500));
        Mockito.when(driverRepository.findByEmail("driver@example.com")).thenReturn(driver);

        BigDecimal balance = withdrawalService.getAvailableBalance("driver@example.com");
        assertEquals(BigDecimal.valueOf(500), balance);
    }

    @Test
    void testGetAvailableBalance_NoDriver_ReturnsZero() {
        Mockito.when(driverRepository.findByEmail("nonexistent@example.com")).thenReturn(null);

        BigDecimal balance = withdrawalService.getAvailableBalance("nonexistent@example.com");
        assertEquals(BigDecimal.ZERO, balance);
    }

    @Test
    void testProcessWithdrawal_Success() {
        Driver driver = new Driver();
        driver.setEmail("driver@example.com");
        driver.setEarning(BigDecimal.valueOf(500));
        Mockito.when(driverRepository.findByEmail("driver@example.com")).thenReturn(driver);
        Mockito.when(driverRepository.save(any(Driver.class))).thenReturn(driver);

        Withdrawal savedWithdrawal = new Withdrawal();
        savedWithdrawal.setDriverEmail("driver@example.com");
        savedWithdrawal.setAmount(BigDecimal.valueOf(200));
        savedWithdrawal.setUpiId("driver@upi");
        Mockito.when(withdrawalRepository.save(any(Withdrawal.class))).thenReturn(savedWithdrawal);

        WithdrawRequest request = new WithdrawRequest();
        request.setEmail("driver@example.com");
        request.setAmount(BigDecimal.valueOf(200));
        request.setUpiId("driver@upi");

        Withdrawal result = withdrawalService.processWithdrawal(request);

        assertNotNull(result);
        assertEquals("driver@example.com", result.getDriverEmail());
        assertEquals(BigDecimal.valueOf(200), result.getAmount());
        assertEquals("driver@upi", result.getUpiId());
        assertEquals(BigDecimal.valueOf(300), driver.getEarning());
    }

    @Test
    void testProcessWithdrawal_DriverNotFound() {
        Mockito.when(driverRepository.findByEmail("driver@example.com")).thenReturn(null);

        WithdrawRequest request = new WithdrawRequest();
        request.setEmail("driver@example.com");
        request.setAmount(BigDecimal.valueOf(200));

        assertThrows(DriverNotFoundException.class, () -> withdrawalService.processWithdrawal(request));
    }

    @Test
    void testProcessWithdrawal_InsufficientBalance() {
        Driver driver = new Driver();
        driver.setEmail("driver@example.com");
        driver.setEarning(BigDecimal.valueOf(100));
        Mockito.when(driverRepository.findByEmail("driver@example.com")).thenReturn(driver);

        WithdrawRequest request = new WithdrawRequest();
        request.setEmail("driver@example.com");
        request.setAmount(BigDecimal.valueOf(200));

        assertThrows(InsufficientBalanceException.class, () -> withdrawalService.processWithdrawal(request));
    }
}
