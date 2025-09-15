package com.cabbooking.service;

import com.cabbooking.model.Customer;
import com.cabbooking.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer addCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public boolean deleteCustomer(Long id) {
    	return customerRepository.findById(id).map(customer -> {
            customerRepository.deleteById(id);
            return true;
        }).orElse(false);
    }

    public Optional<Customer> updateCustomer(Long id, Customer updated) {

        return customerRepository.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setPhone(updated.getPhone());
            existing.setEmergencyContact1(updated.getEmergencyContact1());
            existing.setEmergencyContact2(updated.getEmergencyContact2());

            return customerRepository.save(existing);
        });
    }
}
