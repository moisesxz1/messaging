package com.messaging.app.strategy;

import com.messaging.app.entity.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PushNotificationChannel implements NotificationChannelStrategy {

    private static final Logger log = LoggerFactory.getLogger(PushNotificationChannel.class);

    public static final String CHANNEL_CODE = "PUSH";

    @Override
    public String getChannelCode() {
        return CHANNEL_CODE;
    }

    @Override
    public void send(NotificationDispatchContext context) {
        AppUser user = context.user();
        log.info(
                "[PUSH] to userId={} ({}) | category={} | {}",
                user.getId(),
                user.getName(),
                context.category().getName(),
                context.messageBody()
        );
    }
}
