package com.cabbooking.controller;

import com.cabbooking.model.Customer;
import com.cabbooking.service.CustomerService;
import com.cabbooking.service.EmergencyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.cabbooking.repository.CustomerRepository;

import java.util.Arrays;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private EmergencyService emergencyService;

    @MockBean
    private CustomerRepository customerRepository; // <-- Add this

    @Test
    void testRegisterCustomer() throws Exception {
        Customer customer = new Customer();
        customer.setName("Alice");

        Mockito.when(customerService.addCustomer(Mockito.any(Customer.class))).thenReturn(customer);

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void testGetAllCustomers() throws Exception {
        Customer c1 = new Customer();
        c1.setName("Alice");
        Customer c2 = new Customer();
        c2.setName("Bob");

        Mockito.when(customerService.getAllCustomers()).thenReturn(Arrays.asList(c1, c2));

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetCustomerById_Found() throws Exception {
        Customer customer = new Customer();
        customer.setName("Alice");

        Mockito.when(customerService.getCustomerById(1L)).thenReturn(Optional.of(customer));

        mockMvc.perform(get("/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void testDeleteCustomer() throws Exception {
        Mockito.when(customerService.deleteCustomer(1L)).thenReturn(true);

        mockMvc.perform(delete("/customers/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testPanic() throws Exception {
        Mockito.doNothing().when(emergencyService).sendPanicAlert(1L);

        mockMvc.perform(post("/customers/1/panic"))
                .andExpect(status().isOk())
                .andExpect(content().string("Emergency alert sent."));

        Mockito.verify(emergencyService).sendPanicAlert(1L);
    }
}
