package com.messaging.app.service;

import com.messaging.app.dto.DispatchAttemptDto;
import com.messaging.app.dto.NotificationLogResponse;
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
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationDispatchService {

    private final CategoryRepository categoryRepository;
    private final AppUserRepository appUserRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final NotificationChannelStrategyRegistry strategyRegistry;

    public NotificationDispatchService(
            CategoryRepository categoryRepository,
            AppUserRepository appUserRepository,
            NotificationLogRepository notificationLogRepository,
            NotificationChannelStrategyRegistry strategyRegistry
    ) {
        this.categoryRepository = categoryRepository;
        this.appUserRepository = appUserRepository;
        this.notificationLogRepository = notificationLogRepository;
        this.strategyRegistry = strategyRegistry;
    }

    @Transactional
    public SendNotificationResponse send(SendNotificationRequest request) {
        Category category = categoryRepository.findByNameIgnoreCase(request.category().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Unknown category: " + request.category()));

        List<AppUser> subscribers = appUserRepository.findSubscribersWithChannels(category.getName());
        List<DispatchAttemptDto> attempts = new ArrayList<>();

        for (AppUser user : subscribers) {
            for (ChannelType channel : user.getPreferredChannels()) {
                boolean success = true;
                String errorDetail = null;
                try {
                    NotificationChannelStrategy strategy = strategyRegistry.getRequired(channel.getCode());
                    strategy.send(new NotificationDispatchContext(user, category, request.message()));
                } catch (Exception ex) {
                    success = false;
                    errorDetail = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                }

                notificationLogRepository.save(
                        new NotificationLog(category, channel, user, request.message(), success, errorDetail)
                );
                attempts.add(new DispatchAttemptDto(
                        user.getId(),
                        user.getName(),
                        channel.getCode(),
                        channel.getDisplayName(),
                        success,
                        errorDetail
                ));
            }
        }

        return new SendNotificationResponse(
                category.getName(),
                subscribers.size(),
                attempts.size(),
                attempts
        );
    }

    @Transactional(readOnly = true)
    public List<NotificationLogResponse> listLogsNewestFirst() {
        return notificationLogRepository.findAllOrderedNewestFirst().stream()
                .map(this::toResponse)
                .toList();
    }

    private NotificationLogResponse toResponse(NotificationLog log) {
        return new NotificationLogResponse(
                log.getId(),
                log.getCategory().getName(),
                log.getChannelType().getCode(),
                log.getChannelType().getDisplayName(),
                log.getUser().getId(),
                log.getUser().getName(),
                log.getUser().getEmail(),
                log.getMessageBody(),
                log.isSuccess(),
                log.getErrorDetail(),
                log.getCreatedAt()
        );
    }
}
