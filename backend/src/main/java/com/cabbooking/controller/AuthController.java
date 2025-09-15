package com.cabbooking.controller;

import com.cabbooking.service.AuthService;
import com.cabbooking.dto.LoginDTO;
import com.cabbooking.model.Customer;
import com.cabbooking.model.Driver;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/auth")
public class AuthController {
	
	
	@Autowired
    private AuthService authService;

    @PostMapping("/rider/register")
    public Customer registerRider(@RequestBody Customer customer) {
        return authService.registerRider(customer);
    }

    @PostMapping("/driver/register")
    public Driver registerDriver(@RequestBody Driver driver) {
        return authService.registerDriver(driver);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginDTO loginRequest) {
        Object user = authService.login(loginRequest);
        return ResponseEntity.ok(user);
    }

}
