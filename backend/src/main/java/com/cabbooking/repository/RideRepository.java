package com.cabbooking.repository;

import com.cabbooking.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByDriverId(Long driverId);

    Ride findTopByCustomerIdOrderByIdDesc(Long customerId);

    List<Ride> findByCustomerId(Long customerId);

    boolean existsByCustomerIdAndPickupTime(Long customerId, LocalDateTime pickupTime);

    @Query("SELECT COALESCE(SUM(r.fare), 0) FROM Ride r WHERE r.driverEmail = :email AND r.status = 'COMPLETED'")
    BigDecimal getTotalCompletedEarnings(String email);
    List<Ride> findByDriverIdAndStatus(Long driverId, String status);
}
