package com.eskov.notification.service;

import com.eskov.notification.dto.OperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailServiceImpl(mailSender, "noreply@eskov.com", "eskov.com");
    }

    @Test
    void sendUserNotification_Created_Success() {
        emailService.sendUserNotification("user@test.com", OperationType.CREATED);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage sent = captor.getValue();
        assertEquals("noreply@eskov.com", sent.getFrom());
        assertNotNull(sent.getTo());
        assertEquals("user@test.com", sent.getTo()[0]);
        assertEquals("Добро пожаловать на eskov.com", sent.getSubject());
        assertEquals("Здравствуйте! Ваш аккаунт на сайте eskov.com был успешно создан.", sent.getText());
    }

    @Test
    void sendUserNotification_Deleted_Success() {
        emailService.sendUserNotification("user@test.com", OperationType.DELETED);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage sent = captor.getValue();
        assertEquals("Удаление аккаунта на eskov.com", sent.getSubject());
        assertEquals("Здравствуйте! Ваш аккаунт был удалён.", sent.getText());
    }

    @Test
    void sendUserNotification_InvalidArguments_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> emailService.sendUserNotification("", OperationType.CREATED));
        assertThrows(IllegalArgumentException.class,
                () -> emailService.sendUserNotification(null, OperationType.CREATED));
        assertThrows(IllegalArgumentException.class,
                () -> emailService.sendUserNotification("user@test.com", null));

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendUserNotification_MailSenderFails_PropagatesException() {
        doThrow(new MailSendException("SMTP server unavailable"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(MailSendException.class,
                () -> emailService.sendUserNotification("user@test.com", OperationType.CREATED));
    }
}
