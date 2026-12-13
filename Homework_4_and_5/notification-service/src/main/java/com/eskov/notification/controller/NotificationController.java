package com.eskov.notification.controller;

import com.eskov.notification.dto.UserEventDto;
import com.eskov.notification.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контроллер для ручной отправки уведомлений пользователям.
 */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Принимает запрос на отправку email-уведомления и инициирует его рассылку.
     *
     * @param request данные о пользователе и типе операции
     * @return HTTP 200 OK с подтверждением отправки уведомления
     */
    @PostMapping
    public ResponseEntity<String> sendNotification(@Valid @RequestBody UserEventDto request) {
        emailService.sendUserNotification(request.email(), request.operation());
        return ResponseEntity.ok("Уведомление успешно отправлено на " + request.email());
    }
}
