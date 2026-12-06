package com.eskov.notification.service;

import com.eskov.notification.dto.OperationType;

public interface EmailService {
    void sendUserNotification(String email, OperationType operation);
}
