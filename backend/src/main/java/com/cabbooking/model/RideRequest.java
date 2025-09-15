package com.cabbooking.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ride_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    @Column(name = "customer_email")
    private String customerEmail;

    private String customerName;
    private String customerPhone;
    private String vehicleType;
    private int passengerCount;
    private String pickupLocation;
    private String dropLocation;
    private double totalFare;
    private String status = "PENDING";
    private double distance; 
    private String driverEmail; 
    private String paymentMethod;
    private Long driverId;             
    private LocalDateTime pickupTime;  
    private LocalDateTime rideTime;
}
