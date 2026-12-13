package com.eskov.notification.service;

import com.eskov.notification.dto.OperationType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private static final String SUBJECT_CREATED_TEMPLATE = "Добро пожаловать на %s";
    private static final String SUBJECT_DELETED_TEMPLATE = "Удаление аккаунта на %s";
    private static final String BODY_CREATED_TEMPLATE = "Здравствуйте! Ваш аккаунт на сайте %s был успешно создан.";
    private static final String BODY_DELETED_TEXT = "Здравствуйте! Ваш аккаунт был удалён.";

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String siteName;

    public EmailServiceImpl(JavaMailSender mailSender,
                            @Value("${app.mail.from}") String fromAddress,
                            @Value("${app.mail.site-name}") String siteName) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.siteName = siteName;
    }

    @Override
    public void sendUserNotification(String email, OperationType operation) {
        if (email == null || email.isBlank() || operation == null) {
            throw new IllegalArgumentException("Email и тип операции не могут быть пустыми");
        }

        String subject = buildSubject(operation);
        String text = buildMessageText(operation);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(text);

        log.info("Sending email notification to '{}' for operation {}", email, operation);
        mailSender.send(message);
        log.info("Email successfully sent to '{}'", email);
    }

    private String buildSubject(OperationType operation) {
        return switch (operation) {
            case CREATED -> SUBJECT_CREATED_TEMPLATE.formatted(siteName);
            case DELETED -> SUBJECT_DELETED_TEMPLATE.formatted(siteName);
        };
    }

    private String buildMessageText(OperationType operation) {
        return switch (operation) {
            case CREATED -> BODY_CREATED_TEMPLATE.formatted(siteName);
            case DELETED -> BODY_DELETED_TEXT;
        };
    }
}
