package com.cabbooking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.InjectMocks;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Autowired;
import com.cabbooking.service.EmailService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

	@Autowired
	@InjectMocks
    private EmailService emailService;
	@Mock
    private JavaMailSender mailSender;

    @BeforeEach
    void setup() {
        mailSender = Mockito.mock(JavaMailSender.class);
        emailService = new EmailService();
        emailService.mailSender = mailSender;
    }

    @Test
    void testSendInvoiceEmail() {
        String toEmail = "customer@example.com";
        String subject = "Invoice";
        String body = "Your invoice details";

        emailService.sendInvoiceEmail(toEmail, subject, body);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        Mockito.verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertEquals(toEmail, sentMessage.getTo()[0]);
        assertEquals(subject, sentMessage.getSubject());
        assertEquals(body, sentMessage.getText());
    }

    @Test
    void testSendApprovalMail() {
        String toEmail = "driver@example.com";
        String name = "John Doe";

        emailService.sendApprovalMail(toEmail, name);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        Mockito.verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertEquals(toEmail, sentMessage.getTo()[0]);
        assertEquals("CabBooking: Driver Application Approved", sentMessage.getSubject());
        String expectedBody = "Dear John Doe,\n\n" +
                "Congratulations! Your request to become a driver has been approved.\n" +
                "You can now log in and start accepting rides.\n\n" +
                "Best regards,\nCabBooking Team";
        assertEquals(expectedBody, sentMessage.getText());
    }
}
