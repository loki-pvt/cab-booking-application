package com.cabbooking.service;


import com.cabbooking.exception.DriverNotFoundException;
import com.cabbooking.exception.InsufficientBalanceException;
import com.cabbooking.dto.WithdrawRequest;
import com.cabbooking.model.Driver;
import com.cabbooking.model.Withdrawal;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.repository.WithdrawalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class WithdrawalService {

    @Autowired
    DriverRepository driverRepository;

    @Autowired
    WithdrawalRepository withdrawalRepository;

    public BigDecimal getAvailableBalance(String email) {
        Driver driver = driverRepository.findByEmail(email);
        return driver != null ? driver.getEarning() : BigDecimal.ZERO;
    }

    public Withdrawal processWithdrawal(WithdrawRequest request) {
        Driver driver = driverRepository.findByEmail(request.getEmail());

        if (driver == null) {
            throw new DriverNotFoundException("Driver with email " + request.getEmail() + " not found");
        }

        BigDecimal currentBalance = driver.getEarning();
        if (currentBalance.compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance to withdraw");
        }

        BigDecimal newBalance = currentBalance.subtract(request.getAmount());
        driver.setEarning(newBalance);
        driverRepository.save(driver);

        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setDriverEmail(driver.getEmail());
        withdrawal.setAmount(request.getAmount());
        withdrawal.setUpiId(request.getUpiId());

        return withdrawalRepository.save(withdrawal);
    }
}

