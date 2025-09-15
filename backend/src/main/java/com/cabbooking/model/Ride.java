package com.cabbooking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "ride")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private String customerName;
    private Long driverId;
    private String driverEmail;
    private String pickupLocation;
    private String dropLocation;

    private LocalDateTime pickupTime;
    private LocalDateTime rideTime;

    private double fare;
    private String status;
}
