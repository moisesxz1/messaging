package com.messaging.app.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;

class NotificationChannelStrategyRegistryTest {

    @Test
    void getRequired_returnsStrategyForRegisteredChannelCode() {
        NotificationChannelStrategy smsStrategy = mock(NotificationChannelStrategy.class);
        NotificationChannelStrategy emailStrategy = mock(NotificationChannelStrategy.class);
        when(smsStrategy.getChannelCode()).thenReturn("SMS");
        when(emailStrategy.getChannelCode()).thenReturn("EMAIL");

        NotificationChannelStrategyRegistry registry =
                new NotificationChannelStrategyRegistry(List.of(smsStrategy, emailStrategy));

        assertThat(registry.getRequired("EMAIL")).isSameAs(emailStrategy);
        assertThat(registry.getRequired("SMS")).isSameAs(smsStrategy);
    }

    @Test
    void getRequired_unknownChannelCode_throwsClearError() {
        NotificationChannelStrategy smsStrategy = mock(NotificationChannelStrategy.class);
        when(smsStrategy.getChannelCode()).thenReturn("SMS");
        NotificationChannelStrategyRegistry registry =
                new NotificationChannelStrategyRegistry(List.of(smsStrategy));

        assertThatThrownBy(() -> registry.getRequired("PUSH"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PUSH");
    }
}
