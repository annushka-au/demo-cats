package com.cats.demo.dto;

/** Response body for POST /api/auth/login. */
public class LoginResponseDTO {

    private final String token;
    private final String username;
    private final String fullName;

    public LoginResponseDTO(String token, String username, String fullName) {
        this.token = token;
        this.username = username;
        this.fullName = fullName;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }
}
