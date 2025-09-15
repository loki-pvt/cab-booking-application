package com.cabbooking.repository;

import com.cabbooking.model.DriverRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface DriverRequestRepository extends JpaRepository<DriverRequest, Long> {
    List<DriverRequest> findByStatus(String status);
    Optional<DriverRequest> findByEmailAndStatusIn(String email, List<String> statuses);

}
