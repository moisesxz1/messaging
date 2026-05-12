package com.messaging.app.strategy;

import com.messaging.app.entity.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationChannel implements NotificationChannelStrategy {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationChannel.class);

    public static final String CHANNEL_CODE = "SMS";

    @Override
    public String getChannelCode() {
        return CHANNEL_CODE;
    }

    @Override
    public void send(NotificationDispatchContext context) {
        AppUser user = context.user();
        log.info(
                "[SMS] to {} ({}) | category={} | {}",
                user.getName(),
                user.getPhone(),
                context.category().getName(),
                context.messageBody()
        );
    }
}
