package com.K955.barito_Backend.DTOs.Chat;

public record ChatRequest(
        String message,
        Long projectId
) {
}
