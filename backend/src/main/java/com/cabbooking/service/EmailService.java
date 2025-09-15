package com.cabbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    JavaMailSender mailSender;

    public void sendInvoiceEmail(String toEmail, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("yourgmail@gmail.com");  // Same as in application.properties
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
    public void sendApprovalMail(String toEmail, String name) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("CabBooking: Driver Application Approved");
        message.setText("Dear " + name + ",\n\n" +
                "Congratulations! Your request to become a driver has been approved.\n" +
                "You can now log in and start accepting rides.\n\n" +
                "Best regards,\nCabBooking Team");

        mailSender.send(message);
    }
}
