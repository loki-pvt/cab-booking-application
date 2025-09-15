package com.cabbooking.service;

import com.cabbooking.dto.LoginDTO;
import com.cabbooking.exception.InvalidCredentialsException;
import com.cabbooking.exception.UserAlreadyExistsException;
import com.cabbooking.model.Customer;
import com.cabbooking.model.Driver;
import com.cabbooking.model.Admin;
import com.cabbooking.repository.CustomerRepository;
import com.cabbooking.repository.DriverRepository;
import com.cabbooking.repository.AdminRepository;
import com.cabbooking.util.PasswordEncoderUtil;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void testRegisterRider_Success() {
        Customer customer = new Customer();
        customer.setEmail("rider@example.com");
        customer.setPassword("password");

        Mockito.when(customerRepository.findByEmail(customer.getEmail())).thenReturn(null);
        Mockito.when(customerRepository.save(Mockito.any(Customer.class))).thenAnswer(i -> i.getArguments()[0]);

        Customer saved = authService.registerRider(customer);

        assertEquals("CUSTOMER", saved.getRole());
        assertTrue(PasswordEncoderUtil.matches("password", saved.getPassword()));
    }

    @Test
    void testRegisterRider_UserAlreadyExists() {
        Customer customer = new Customer();
        customer.setEmail("rider@example.com");

        Mockito.when(customerRepository.findByEmail(customer.getEmail())).thenReturn(customer);

        assertThrows(UserAlreadyExistsException.class, () -> authService.registerRider(customer));
    }

    @Test
    void testLogin_AdminSuccess() {
        Admin admin = new Admin();
        admin.setEmail("admin@example.com");
        admin.setPassword("adminpass");

        Mockito.when(adminRepository.findByEmail("admin@example.com")).thenReturn(admin);

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setEmail("admin@example.com");
        loginDTO.setPassword("adminpass");

        Object result = authService.login(loginDTO);
        assertTrue(result instanceof Admin);
    }

    @Test
    void testLogin_InvalidCredentials() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setEmail("notfound@example.com");
        loginDTO.setPassword("pass");

        Mockito.when(adminRepository.findByEmail(loginDTO.getEmail())).thenReturn(null);
        Mockito.when(customerRepository.findByEmail(loginDTO.getEmail())).thenReturn(null);
        Mockito.when(driverRepository.findByEmail(loginDTO.getEmail())).thenReturn(null);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginDTO));
    }

    @Test
    void testRegisterDriver_Success() {
        Driver driver = new Driver();
        driver.setEmail("driver@example.com");
        driver.setPassword("driverpass");

        Mockito.when(driverRepository.findByEmail(driver.getEmail())).thenReturn(null);
        Mockito.when(driverRepository.save(Mockito.any(Driver.class))).thenAnswer(i -> i.getArguments()[0]);

        Driver saved = authService.registerDriver(driver);

        assertEquals("DRIVER", saved.getRole());
        assertEquals("AVAILABLE", saved.getStatus());
        assertTrue(PasswordEncoderUtil.matches("driverpass", saved.getPassword()));
    }
}
