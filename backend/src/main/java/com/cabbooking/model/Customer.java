package com.cabbooking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "customer")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String password;

    private String phone;

    private String role;

    private String city;

    private String state;

    private String pincode;

    private String preferredPaymentMethod;

    @Column(name = "emergency_contact_1", nullable = false)
    private String emergencyContact1; 

    @Column(name = "emergency_contact_2")
    private String emergencyContact2; 
}
