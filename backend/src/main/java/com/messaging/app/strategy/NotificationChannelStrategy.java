package com.messaging.app.strategy;

/**
 * Strategy interface for sending a notification through a specific channel.
 */
public interface NotificationChannelStrategy {

    /**
     * Stable code matching {@code channel_types.code} (e.g. SMS, EMAIL, PUSH).
     */
    String getChannelCode();

    void send(NotificationDispatchContext context);
}
