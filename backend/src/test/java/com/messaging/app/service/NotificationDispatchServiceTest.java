package com.messaging.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.messaging.app.dto.SendNotificationRequest;
import com.messaging.app.dto.SendNotificationResponse;
import com.messaging.app.entity.AppUser;
import com.messaging.app.entity.Category;
import com.messaging.app.entity.ChannelType;
import com.messaging.app.entity.NotificationLog;
import com.messaging.app.exception.ResourceNotFoundException;
import com.messaging.app.repository.AppUserRepository;
import com.messaging.app.repository.CategoryRepository;
import com.messaging.app.repository.NotificationLogRepository;
import com.messaging.app.strategy.NotificationChannelStrategy;
import com.messaging.app.strategy.NotificationChannelStrategyRegistry;
import com.messaging.app.strategy.NotificationDispatchContext;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationDispatchServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private NotificationLogRepository notificationLogRepository;

    @Mock
    private NotificationChannelStrategyRegistry strategyRegistry;

    @Mock
    private NotificationChannelStrategy smsStrategy;

    private NotificationDispatchService service;

    @BeforeEach
    void setUp() {
        service = new NotificationDispatchService(
                categoryRepository,
                appUserRepository,
                notificationLogRepository,
                strategyRegistry
        );
    }

    @Test
    void send_unknownCategory_throws() {
        when(categoryRepository.findByNameIgnoreCase("Sports")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.send(new SendNotificationRequest("Sports", "Hi")))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(notificationLogRepository, never()).save(any());
    }

    @Test
    void send_trimsCategoryBeforeLookup() {
        Category finance = new Category("Finance");
        when(categoryRepository.findByNameIgnoreCase("Finance")).thenReturn(Optional.of(finance));
        when(appUserRepository.findSubscribersWithChannels("Finance")).thenReturn(List.of());

        SendNotificationResponse response =
                service.send(new SendNotificationRequest("  Finance  ", "Market close"));

        assertThat(response.category()).isEqualTo("Finance");
        assertThat(response.recipientCount()).isZero();
        assertThat(response.dispatchCount()).isZero();
        verify(categoryRepository).findByNameIgnoreCase("Finance");
    }

    @Test
    void send_noSubscribers_returnsEmptyResultAndDoesNotLog() {
        Category sports = new Category("Sports");
        when(categoryRepository.findByNameIgnoreCase("Sports")).thenReturn(Optional.of(sports));
        when(appUserRepository.findSubscribersWithChannels("Sports")).thenReturn(List.of());

        SendNotificationResponse response =
                service.send(new SendNotificationRequest("Sports", "Quiet day"));

        assertThat(response.recipientCount()).isZero();
        assertThat(response.dispatchCount()).isZero();
        assertThat(response.attempts()).isEmpty();
        verify(notificationLogRepository, never()).save(any());
        verifyNoInteractions(strategyRegistry);
    }

    @Test
    void send_deliversToEachPreferredChannel_andPersistsLogs() {
        Category sports = new Category("Sports");
        ChannelType smsChannel = new ChannelType("SMS", "SMS");
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(99L);
        when(user.getName()).thenReturn("Tester");
        when(user.getPreferredChannels()).thenReturn(Set.of(smsChannel));

        when(categoryRepository.findByNameIgnoreCase("Sports")).thenReturn(Optional.of(sports));
        when(appUserRepository.findSubscribersWithChannels("Sports")).thenReturn(List.of(user));
        when(strategyRegistry.getRequired("SMS")).thenReturn(smsStrategy);

        SendNotificationResponse response =
                service.send(new SendNotificationRequest("Sports", "Goal!"));

        assertThat(response.recipientCount()).isEqualTo(1);
        assertThat(response.dispatchCount()).isEqualTo(1);
        assertThat(response.attempts()).hasSize(1);
        assertThat(response.attempts().get(0).success()).isTrue();

        verify(smsStrategy, times(1)).send(any(NotificationDispatchContext.class));

        ArgumentCaptor<NotificationLog> logCaptor = ArgumentCaptor.forClass(NotificationLog.class);
        verify(notificationLogRepository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().isSuccess()).isTrue();
    }

    @Test
    void send_strategyFailure_stillPersistsFailedLog() {
        Category movies = new Category("Movies");
        ChannelType push = new ChannelType("PUSH", "Push");
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(1L);
        when(user.getName()).thenReturn("Bob");
        when(user.getPreferredChannels()).thenReturn(Set.of(push));

        when(categoryRepository.findByNameIgnoreCase("Movies")).thenReturn(Optional.of(movies));
        when(appUserRepository.findSubscribersWithChannels("Movies")).thenReturn(List.of(user));
        when(strategyRegistry.getRequired("PUSH")).thenReturn(smsStrategy);
        org.mockito.Mockito.doThrow(new IllegalStateException("provider down"))
                .when(smsStrategy)
                .send(any(NotificationDispatchContext.class));

        SendNotificationResponse response =
                service.send(new SendNotificationRequest("Movies", "New trailer"));

        assertThat(response.attempts().get(0).success()).isFalse();
        assertThat(response.attempts().get(0).errorDetail()).contains("provider down");

        ArgumentCaptor<NotificationLog> logCaptor = ArgumentCaptor.forClass(NotificationLog.class);
        verify(notificationLogRepository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().isSuccess()).isFalse();
    }
}
