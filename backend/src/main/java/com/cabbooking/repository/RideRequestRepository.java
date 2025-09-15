package com.cabbooking.repository;

import com.cabbooking.model.RideRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideRequestRepository extends JpaRepository<RideRequest, Long> {
    List<RideRequest> findByStatus(String status);
    RideRequest findTopByCustomerIdOrderByIdDesc(Long customerId);
    List<RideRequest> findByDriverEmail(String driverEmail);
    List<RideRequest> findByCustomerId(Long customerId);

}
