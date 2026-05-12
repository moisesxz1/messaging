package com.messaging.app.dto;

import java.util.List;

public record SendNotificationResponse(
        String category,
        int recipientCount,
        int dispatchCount,
        List<DispatchAttemptDto> attempts
) {
}
