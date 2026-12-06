package com.example.rh_managment.service;

import com.example.rh_managment.dto.request.LoginRequestDto;
import com.example.rh_managment.dto.response.LoginResponseDto;

public interface AuthService {
    LoginResponseDto login(LoginRequestDto dto);
}