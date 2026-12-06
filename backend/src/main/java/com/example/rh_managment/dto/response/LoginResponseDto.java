package com.example.rh_managment.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class LoginResponseDto {

    private String accessToken;
    private String tokenType;        // toujours "Bearer"
    private long expiresInMinutes;
    private String username;
    private List<String> roles;
}