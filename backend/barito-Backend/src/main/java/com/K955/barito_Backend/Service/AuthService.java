package com.K955.barito_Backend.Service;

import com.K955.barito_Backend.DTOs.Auth.AuthResponse;
import com.K955.barito_Backend.DTOs.Auth.LoginRequest;
import com.K955.barito_Backend.DTOs.Auth.RefreshTokenRequest;
import com.K955.barito_Backend.DTOs.Auth.SignupRequest;
import jakarta.validation.Valid;

public interface AuthService {
    AuthResponse signup(@Valid SignupRequest request);

    AuthResponse login(@Valid LoginRequest request);

    AuthResponse refreshToken(@Valid RefreshTokenRequest request);

    void logout(String token);
}
