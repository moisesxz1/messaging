package com.messaging.app.dto;

import java.time.Instant;

public record NotificationLogResponse(
        long id,
        String categoryName,
        String channelCode,
        String channelDisplayName,
        long userId,
        String userName,
        String userEmail,
        String messageBody,
        boolean success,
        String errorDetail,
        Instant createdAt
) {
}
