package com.cabbooking.controller;

import com.cabbooking.dto.WithdrawRequest;
import com.cabbooking.exception.DriverNotFoundException;
import com.cabbooking.exception.InsufficientBalanceException;
import com.cabbooking.model.Withdrawal;
import com.cabbooking.service.WithdrawalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WithdrawalController.class)
@AutoConfigureMockMvc(addFilters = false)
class WithdrawalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WithdrawalService withdrawalService;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void testGetBalance() throws Exception {
        Mockito.when(withdrawalService.getAvailableBalance("driver@example.com"))
               .thenReturn(BigDecimal.valueOf(500.0));

        mockMvc.perform(get("/drivers/balance/driver@example.com"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.available").value(500.0));
    }

    @Test
    void testWithdrawSuccess() throws Exception {
        WithdrawRequest request = new WithdrawRequest();
        request.setEmail("driver@example.com");
        request.setAmount(BigDecimal.valueOf(200));
        request.setUpiId("driver@upi");

        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setDriverEmail("driver@example.com");
        withdrawal.setAmount(BigDecimal.valueOf(200));
        withdrawal.setUpiId("driver@upi");

        Mockito.when(withdrawalService.processWithdrawal(Mockito.any()))
               .thenReturn(withdrawal);

        mockMvc.perform(post("/drivers/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Withdrawal successful"))
                .andExpect(jsonPath("$.amount").value(200))
                .andExpect(jsonPath("$.upiId").value("driver@upi"));
    }

    @Test
    void testWithdrawFailure_DriverNotFound() throws Exception {
        WithdrawRequest request = new WithdrawRequest();
        request.setEmail("unknown@example.com");
        request.setAmount(BigDecimal.valueOf(200));
        request.setUpiId("driver@upi");

        Mockito.when(withdrawalService.processWithdrawal(Mockito.any()))
               .thenThrow(new DriverNotFoundException("Driver with email unknown@example.com not found"));

        mockMvc.perform(post("/drivers/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Driver with email unknown@example.com not found"));
    }

    @Test
    void testWithdrawFailure_InsufficientBalance() throws Exception {
        WithdrawRequest request = new WithdrawRequest();
        request.setEmail("driver@example.com");
        request.setAmount(BigDecimal.valueOf(1000));
        request.setUpiId("driver@upi");

        Mockito.when(withdrawalService.processWithdrawal(Mockito.any()))
               .thenThrow(new InsufficientBalanceException("Insufficient balance to withdraw"));

        mockMvc.perform(post("/drivers/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient balance to withdraw"));
    }
}
