package com.messaging.app.strategy;

import com.messaging.app.entity.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationChannel implements NotificationChannelStrategy {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationChannel.class);

    public static final String CHANNEL_CODE = "EMAIL";

    @Override
    public String getChannelCode() {
        return CHANNEL_CODE;
    }

    @Override
    public void send(NotificationDispatchContext context) {
        AppUser user = context.user();
        log.info(
                "[EMAIL] to {} <{}> | category={} | {}",
                user.getName(),
                user.getEmail(),
                context.category().getName(),
                context.messageBody()
        );
    }
}
