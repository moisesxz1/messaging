package com.messaging.app.controller;

import com.messaging.app.dto.NotificationLogResponse;
import com.messaging.app.dto.SendNotificationRequest;
import com.messaging.app.dto.SendNotificationResponse;
import com.messaging.app.service.NotificationDispatchService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationDispatchService notificationDispatchService;

    public NotificationController(NotificationDispatchService notificationDispatchService) {
        this.notificationDispatchService = notificationDispatchService;
    }

    @PostMapping("/send")
    @ResponseStatus(HttpStatus.OK)
    public SendNotificationResponse send(@Valid @RequestBody SendNotificationRequest request) {
        return notificationDispatchService.send(request);
    }

    @GetMapping("/logs")
    public List<NotificationLogResponse> logs() {
        return notificationDispatchService.listLogsNewestFirst();
    }
}
