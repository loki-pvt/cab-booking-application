package com.cabbooking.service;

import com.cabbooking.exception.CustomerNotFoundException;
import com.cabbooking.exception.PanicAlertFailedException;
import com.cabbooking.model.Customer;
import com.cabbooking.repository.CustomerRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmergencyService {

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    JavaMailSender mailSender;	

    public void sendPanicAlert(Long customerId) {
        System.out.println("Fetching customer with ID: " + customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + customerId));

        System.out.println("Found customer: " + customer.getName());

        String subject = "🚨 Panic Alert from " + customer.getName();
        String body = "This is an emergency alert from customer:\n\n"
                + "Name: " + customer.getName() + "\n"
                + "Email: " + customer.getEmail() + "\n"
                + "Time: " + LocalDateTime.now() + "\n\n"
                + "Please take immediate action.";

        sendIfValid(customer.getEmergencyContact1(), subject, body);
        sendIfValid(customer.getEmergencyContact2(), subject, body);
    }
    private void sendIfValid(String contact, String subject, String body) {
        if (contact != null && !contact.isBlank()) {
            sendEmail(contact, subject, body);
        }
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false); 
            helper.setFrom("cabbookingteam@gmail.com");

            mailSender.send(message);

            System.out.println("Email sent to: " + to); 
        } catch (MessagingException e) {
        	throw new PanicAlertFailedException("Failed to send panic alert to: " + to, e);
        }
    }

}
