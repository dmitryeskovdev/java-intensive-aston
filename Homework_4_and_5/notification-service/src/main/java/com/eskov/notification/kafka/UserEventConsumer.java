package com.eskov.notification.kafka;

import com.eskov.notification.dto.UserEventDto;
import com.eskov.notification.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka-консьюмер для прослушивания и обработки событий,
 * связанных с операциями над пользователями.
 */
@Component
public class UserEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventConsumer.class);

    private final EmailService emailService;

    public UserEventConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Обрабатывает входящее событие из топика Kafka и запускает отправку email-уведомления.
     *
     * @param event DTO с данными о пользователе и типом совершенной операции
     */
    @KafkaListener(topics = "${app.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void handleUserEvent(UserEventDto event) {
        log.info("Received user event from Kafka: {}", event);
        emailService.sendUserNotification(event.email(), event.operation());
    }
}
