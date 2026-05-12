package com.messaging.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notification_logs")
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "channel_type_id")
    private ChannelType channelType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(name = "message_body", nullable = false, length = 2000)
    private String messageBody;

    @Column(nullable = false)
    private boolean success;

    @Column(name = "error_detail", length = 1000)
    private String errorDetail;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected NotificationLog() {
    }

    public NotificationLog(
            Category category,
            ChannelType channelType,
            AppUser user,
            String messageBody,
            boolean success,
            String errorDetail
    ) {
        this.category = category;
        this.channelType = channelType;
        this.user = user;
        this.messageBody = messageBody;
        this.success = success;
        this.errorDetail = errorDetail;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public ChannelType getChannelType() {
        return channelType;
    }

    public AppUser getUser() {
        return user;
    }

    public String getMessageBody() {
        return messageBody;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
