package com.udemy.spring_boot.integrationtests.dto;

import java.io.Serializable;

public record AccountCredentialsDTO(String username, String password, String fullname) implements Serializable {

    private static final long serialVersionUID = 1L;

    public AccountCredentialsDTO(String username, String password) {
        this(username, password, "");
    }
}
