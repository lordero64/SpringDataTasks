package com.egorov.springdatatasks.dto;


import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    private String refreshToken;
    private String type;

    public AuthResponse(String token, String refreshToken) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.type = "Bearer";
    }
}
