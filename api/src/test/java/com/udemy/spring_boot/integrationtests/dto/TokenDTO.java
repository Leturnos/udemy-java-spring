package com.udemy.spring_boot.integrationtests.dto;

import java.util.Date;

public record TokenDTO(String username, Boolean authenticated, Date created, Date expiration,
                       String accessToken, String refreshToken) {
}
