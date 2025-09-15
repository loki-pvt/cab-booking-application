package com.cabbooking.repository;

import com.cabbooking.model.Withdrawal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {

    @Query("SELECT COALESCE(SUM(w.amount), 0) FROM Withdrawal w WHERE w.driverEmail = :email")
    BigDecimal getTotalWithdrawn(String email);
}
