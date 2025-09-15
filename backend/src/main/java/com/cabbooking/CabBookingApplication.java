package com.cabbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@EnableTransactionManagement
@SpringBootApplication
public class CabBookingApplication {

    public static void main(String[] args) {

        SpringApplication.run(CabBookingApplication.class, args);
    }
}
