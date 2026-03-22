package com.egorov.springdatatasks.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}

