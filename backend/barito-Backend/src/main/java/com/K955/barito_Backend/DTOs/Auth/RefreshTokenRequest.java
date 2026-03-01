package com.K955.barito_Backend.DTOs.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequest(

        @NotBlank
        @Size(min = 4, max = 40)
        String name,

        @Email
        @NotBlank
        String email,

        @NotBlank
        @Size(min = 3, max = 50)
        String password,

        @NotBlank
        String token

) {
}
