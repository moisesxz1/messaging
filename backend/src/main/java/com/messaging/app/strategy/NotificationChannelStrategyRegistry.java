package com.messaging.app.strategy;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Selects the appropriate {@link NotificationChannelStrategy} per channel code (Strategy pattern).
 */
@Component
public class NotificationChannelStrategyRegistry {

    private final Map<String, NotificationChannelStrategy> byChannelCode;

    public NotificationChannelStrategyRegistry(List<NotificationChannelStrategy> strategies) {
        this.byChannelCode = strategies.stream()
                .collect(Collectors.toMap(NotificationChannelStrategy::getChannelCode, Function.identity()));
    }

    public NotificationChannelStrategy getRequired(String channelCode) {
        NotificationChannelStrategy strategy = byChannelCode.get(channelCode);
        if (strategy == null) {
            throw new IllegalStateException("No notification strategy registered for channel: " + channelCode);
        }
        return strategy;
    }
}
