package com.cabbooking.service;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.mail.javamail.JavaMailSender;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cabbooking.repository.CustomerRepository;
import com.cabbooking.model.Customer;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class EmergencyServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private EmergencyService emergencyService;

    @Test
    void testSendPanicAlert_EmailFails_ThrowsException() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");
        customer.setEmail("john@example.com");
        customer.setEmergencyContact1("contact1@example.com");

        Mockito.when(customerRepository.findById(1L))
               .thenReturn(java.util.Optional.of(customer));

        Mockito.when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        // Throw runtime MailSendException to simulate email failure
        Mockito.doThrow(new org.springframework.mail.MailSendException("SMTP error"))
               .when(mailSender).send(Mockito.any(MimeMessage.class));

        // Expect MailSendException instead of PanicAlertFailedException
        assertThrows(org.springframework.mail.MailSendException.class,
                     () -> emergencyService.sendPanicAlert(1L));
    }







}

