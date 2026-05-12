package com.messaging.app.dto;

public record DispatchAttemptDto(
        long userId,
        String userName,
        String channelCode,
        String channelDisplayName,
        boolean success,
        String errorDetail
) {
}
