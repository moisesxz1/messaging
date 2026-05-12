package com.messaging.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendNotificationRequest(
        @NotBlank(message = "Category is required")
        String category,

        @NotBlank(message = "Message must not be empty")
        @Size(max = 2000, message = "Message is too long")
        String message
) {
}
