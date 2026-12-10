package com.udemy.spring_boot.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.udemy.spring_boot.config.EmailConfig;
import com.udemy.spring_boot.data.dto.request.EmailRequestDTO;
import com.udemy.spring_boot.exception.BadRequestException;
import com.udemy.spring_boot.mail.EmailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@Service
public class EmailService {

    private final EmailSender emailSender;
    private final EmailConfig emailConfig;

    public EmailService(EmailSender emailSender, EmailConfig emailConfig) {
        this.emailSender = emailSender;
        this.emailConfig = emailConfig;
    }

    public void sendSimpleEmail(EmailRequestDTO requestDTO) {
        emailSender.to(requestDTO.to()).withSubject(requestDTO.subject()).withMessage(requestDTO.body()).send(emailConfig);
    }

    public void sendEmailWithAttachment(String emailRequestJson, MultipartFile attachment) {
        if (attachment == null || attachment.isEmpty()) {
            throw new BadRequestException("Please set a valid attachment");
        }

        File tempFile = null;
        try {
            EmailRequestDTO requestDTO = new ObjectMapper().readValue(emailRequestJson, EmailRequestDTO.class);
            String originalName = attachment.getOriginalFilename();
            String safeSuffix = (originalName != null && !originalName.isBlank())
                    ? "-" + Paths.get(originalName).getFileName().toString()
                    : ".tmp";

            tempFile = File.createTempFile("attachment", safeSuffix);
            attachment.transferTo(tempFile);

            emailSender
                    .to(requestDTO.to())
                    .withSubject(requestDTO.subject())
                    .withMessage(requestDTO.body())
                    .attach(tempFile.getAbsolutePath())
                    .send(emailConfig);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Error parsing email request JSON");
        } catch (IOException e) {
            throw new RuntimeException("Error processing the attachment", e);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
