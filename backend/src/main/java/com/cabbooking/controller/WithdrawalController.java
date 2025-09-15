package com.cabbooking.controller;

import com.cabbooking.dto.WithdrawRequest;
import com.cabbooking.service.WithdrawalService;
import com.cabbooking.exception.*;
import com.cabbooking.model.Withdrawal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/drivers")
public class WithdrawalController {

    @Autowired
    private WithdrawalService withdrawalService;

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody WithdrawRequest request) {
        try {
            Withdrawal withdrawal = withdrawalService.processWithdrawal(request);
            return ResponseEntity.ok(Map.of(
                    "message", "Withdrawal successful",
                    "amount", withdrawal.getAmount(),
                    "upiId", withdrawal.getUpiId()
            ));
        } catch (DriverNotFoundException | InsufficientBalanceException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping("/balance/{email}")
    public ResponseEntity<?> getBalance(@PathVariable String email) {
        BigDecimal balance = withdrawalService.getAvailableBalance(email);
        return ResponseEntity.ok(Map.of("available", balance));
    }
}

