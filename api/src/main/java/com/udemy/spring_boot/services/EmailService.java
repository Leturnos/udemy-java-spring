package com.udemy.spring_boot.services;

import com.udemy.spring_boot.config.EmailConfig;
import com.udemy.spring_boot.mail.EmailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final EmailSender emailSender;
    private final EmailConfig emailConfig;

    public EmailService(EmailSender emailSender, EmailConfig emailConfig) {
        this.emailSender = emailSender;
        this.emailConfig = emailConfig;
    }

    public void sendSimpleEmail(String to, String subject, String body) {
        emailSender.to(to).withSubject(subject).withMessage(body).send(emailConfig);
    }
}
