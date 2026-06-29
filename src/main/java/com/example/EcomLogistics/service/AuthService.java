package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.auth.AuthResponse;
import com.example.EcomLogistics.dto.auth.LoginRequest;
import com.example.EcomLogistics.dto.auth.RefreshTokenRequest;
import com.example.EcomLogistics.dto.auth.RegisterRequest;
import com.example.EcomLogistics.dto.UserDto;

public interface AuthService {
    AuthResponse register(RegisterRequest request, String ipAddress);
    AuthResponse login(LoginRequest request, String ipAddress);
    AuthResponse refreshToken(RefreshTokenRequest request);
    void logout(String refreshTokenValue, String ipAddress);
    UserDto getCurrentUser(String username);
}
