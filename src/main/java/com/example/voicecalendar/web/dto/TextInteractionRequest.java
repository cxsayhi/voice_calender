package com.example.voicecalendar.web.dto;

import jakarta.validation.constraints.NotBlank;

public record TextInteractionRequest(
        String userId,
        @NotBlank String content
) {

    public String normalizedUserId() {
        return userId == null || userId.isBlank() ? "default" : userId;
    }
}
