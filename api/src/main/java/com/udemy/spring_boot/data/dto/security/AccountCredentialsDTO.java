package com.udemy.spring_boot.data.dto.security;

import java.io.Serializable;

public record AccountCredentialsDTO(String username, String password, String fullname) implements Serializable {

    private static final long serialVersionUID = 1L;
}
