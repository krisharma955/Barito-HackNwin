package com.K955.barito_Backend.DTOs.Project;

import jakarta.validation.constraints.NotBlank;

public record ProjectRequest(

        @NotBlank
        String name
) {
}
