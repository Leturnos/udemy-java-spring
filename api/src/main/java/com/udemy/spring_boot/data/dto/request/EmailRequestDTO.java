package com.udemy.spring_boot.data.dto.request;

public record EmailRequestDTO(String to, String subject, String body) {
}
