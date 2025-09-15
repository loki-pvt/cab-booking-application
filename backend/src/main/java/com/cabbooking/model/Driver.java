package com.cabbooking.model;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "driver") // optional, makes table name explicit
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String password;

    private String phone;

    private String role; 

    private String vehicleType;

    private String status; 

    private String city;

    private String state;

    private String pincode;

    @Column(name = "profile_picture")
    private String profilePicture;
    
    @Column(name = "license_file")
    private String licenseFilePath;

    @Column(name = "id_proof_file")
    private String idProofFilePath;

    @Column(name = "vehicle_document_file")
    private String vehicleNumberFilePath;
    
    @Column(name = "earning")
    private BigDecimal earning = BigDecimal.ZERO;
}
