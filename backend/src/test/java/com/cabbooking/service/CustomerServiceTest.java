package com.cabbooking.service;

import com.cabbooking.model.Customer;
import com.cabbooking.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void testAddCustomer() {
        Customer customer = new Customer();
        customer.setName("Alice");

        Mockito.when(customerRepository.save(customer)).thenReturn(customer);

        Customer saved = customerService.addCustomer(customer);
        assertEquals("Alice", saved.getName());
    }

    @Test
    void testGetAllCustomers() {
        Customer c1 = new Customer();
        c1.setName("Alice");
        Customer c2 = new Customer();
        c2.setName("Bob");

        Mockito.when(customerRepository.findAll()).thenReturn(Arrays.asList(c1, c2));

        List<Customer> customers = customerService.getAllCustomers();
        assertEquals(2, customers.size());
    }

    @Test
    void testGetCustomerById_Found() {
        Customer customer = new Customer();
        customer.setName("Alice");

        Mockito.when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        Optional<Customer> result = customerService.getCustomerById(1L);
        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().getName());
    }

    @Test
    void testGetCustomerById_NotFound() {
        Mockito.when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Customer> result = customerService.getCustomerById(1L);
        assertFalse(result.isPresent());
    }

    @Test
    void testDeleteCustomer_Success() {
        Customer customer = new Customer();
        Mockito.when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        boolean deleted = customerService.deleteCustomer(1L);
        assertTrue(deleted);
        Mockito.verify(customerRepository).deleteById(1L);
    }

    @Test
    void testDeleteCustomer_NotFound() {
        Mockito.when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        boolean deleted = customerService.deleteCustomer(1L);
        assertFalse(deleted);
    }

    @Test
    void testUpdateCustomer_Success() {
        Customer existing = new Customer();
        existing.setName("Old Name");

        Customer updated = new Customer();
        updated.setName("New Name");
        updated.setPhone("12345");

        Mockito.when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        Mockito.when(customerRepository.save(Mockito.any(Customer.class))).thenAnswer(i -> i.getArguments()[0]);

        Optional<Customer> result = customerService.updateCustomer(1L, updated);
        assertTrue(result.isPresent());
        assertEquals("New Name", result.get().getName());
        assertEquals("12345", result.get().getPhone());
    }
}
