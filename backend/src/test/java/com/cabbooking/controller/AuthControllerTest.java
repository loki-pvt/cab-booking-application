package com.cabbooking.controller;

import com.cabbooking.dto.LoginDTO;
import com.cabbooking.model.Customer;
import com.cabbooking.model.Driver;
import com.cabbooking.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable Spring Security filters
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRegisterRider() throws Exception {
        Customer customer = new Customer();
        customer.setEmail("rider@example.com");

        Mockito.when(authService.registerRider(Mockito.any(Customer.class))).thenReturn(customer);

        mockMvc.perform(post("/auth/rider/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("rider@example.com"));
    }

    @Test
    void testRegisterDriver() throws Exception {
        Driver driver = new Driver();
        driver.setEmail("driver@example.com");

        Mockito.when(authService.registerDriver(Mockito.any(Driver.class))).thenReturn(driver);

        mockMvc.perform(post("/auth/driver/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(driver)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("driver@example.com"));
    }

    @Test
    void testLoginUser() throws Exception {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setEmail("user@example.com");
        loginDTO.setPassword("pass");

        Customer customer = new Customer();
        customer.setEmail("user@example.com");

        Mockito.when(authService.login(Mockito.any(LoginDTO.class))).thenReturn(customer);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"));
    }
}
