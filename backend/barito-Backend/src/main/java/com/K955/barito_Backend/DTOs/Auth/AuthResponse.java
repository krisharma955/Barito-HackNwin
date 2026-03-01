package com.K955.barito_Backend.DTOs.Auth;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String name,
        String email
) {
}
