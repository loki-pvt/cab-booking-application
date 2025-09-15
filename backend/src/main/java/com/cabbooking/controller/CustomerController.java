package com.cabbooking.controller;

import com.cabbooking.exception.CustomerNotFoundException;
import com.cabbooking.model.Customer;
import com.cabbooking.repository.CustomerRepository;
import com.cabbooking.service.CustomerService;
import com.cabbooking.service.EmergencyService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private EmergencyService emergencyService; 

    @PostMapping
    public Customer registerCustomer(@RequestBody Customer customer) {
        return customerService.addCustomer(customer);
    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable Long id) {
    	return customerService.getCustomerById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));
        
    }

    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable Long id) {
    	if (!customerService.deleteCustomer(id)) {
            throw new CustomerNotFoundException("Customer not found with ID: " + id);
        }
        
    }

    @GetMapping("/email/{email}")
    public Customer getCustomerByEmail(@PathVariable String email) {
        return customerRepository.findByEmail(email);
    }
    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id,
                                            @RequestBody Customer updated) {
    	 return customerService.updateCustomer(id, updated)
                 .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));
    }

    @PutMapping("/{id}/location")
    public ResponseEntity<?> updateCustomerLocation(@PathVariable Long id, @RequestBody Customer locationData) {
        return customerRepository.findById(id)
                .<ResponseEntity<?>>map(customer -> {
                    customer.setCity(locationData.getCity());
                    customer.setState(locationData.getState());
                    customer.setPincode(locationData.getPincode());
                    customerRepository.save(customer);
                    return ResponseEntity.ok("Location updated successfully.");
                })
                .orElseGet(() -> ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Customer not found with id " + id));
    }
    
    @PostMapping("/{customerId}/panic")
    public ResponseEntity<String> panic(@PathVariable Long customerId) {
        emergencyService.sendPanicAlert(customerId);
        return ResponseEntity.ok("Emergency alert sent.");
    }



}
