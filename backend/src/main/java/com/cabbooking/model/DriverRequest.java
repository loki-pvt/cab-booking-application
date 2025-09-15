package com.cabbooking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "driver_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;
    private String password;

    private String vehicleType;

    @Column(nullable = false)
    private String status = "PENDING";

    private String profilePicturePath;
    private String licenseFilePath;
    private String vehicleNumberFilePath;
    private String idProofFilePath;
}
