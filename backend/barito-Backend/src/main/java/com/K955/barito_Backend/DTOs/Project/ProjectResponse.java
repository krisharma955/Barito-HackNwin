package com.K955.barito_Backend.DTOs.Project;

import com.K955.barito_Backend.DTOs.User.UserProfileResponse;

import java.time.Instant;

public record ProjectResponse(
        Long id,
        String name,
        UserProfileResponse user,
        Instant createdAt,
        Instant updatedAt
) {
}
