package com.messaging.app.strategy;

import com.messaging.app.entity.AppUser;
import com.messaging.app.entity.Category;

public record NotificationDispatchContext(
        AppUser user,
        Category category,
        String messageBody
) {
}
