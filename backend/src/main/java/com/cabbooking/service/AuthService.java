package com.cabbooking.service;

import com.cabbooking.dto.LoginDTO;
import com.cabbooking.exception.InvalidCredentialsException;
import com.cabbooking.exception.UserAlreadyExistsException;
import com.cabbooking.model.Admin;
import com.cabbooking.model.Customer;
import com.cabbooking.model.Driver;
import com.cabbooking.repository.AdminRepository;
import com.cabbooking.repository.CustomerRepository;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DriverRepository driverRepository;

    public Customer registerRider(Customer customer) {
        if (customerRepository.findByEmail(customer.getEmail()) != null) {
            throw new UserAlreadyExistsException("Customer with this email already exists");
        }
        customer.setPassword(PasswordEncoderUtil.encode(customer.getPassword()));
        customer.setRole("CUSTOMER");
        return customerRepository.save(customer);
    }

    public Driver registerDriver(Driver driver) {
        if (driverRepository.findByEmail(driver.getEmail()) != null) {
            throw new UserAlreadyExistsException("Driver with this email already exists");
        }
        driver.setPassword(PasswordEncoderUtil.encode(driver.getPassword()));
        driver.setStatus("AVAILABLE");
        driver.setRole("DRIVER");
        return driverRepository.save(driver);
    }

    public Object login(LoginDTO loginRequest) {
        String email = loginRequest.getEmail();
        String password = loginRequest.getPassword();

        
        Admin admin = adminRepository.findByEmail(email);
        if (admin != null && password.equals(admin.getPassword())) {
            return admin;
        }

       
        Customer customer = customerRepository.findByEmail(email);
        if (customer != null && PasswordEncoderUtil.matches(password, customer.getPassword())) {
            return customer;
        }

        
        Driver driver = driverRepository.findByEmail(email);
        if (driver != null && PasswordEncoderUtil.matches(password, driver.getPassword())) {
            return driver;
        }

        throw new InvalidCredentialsException("Invalid email or password");
    }
}
