package com.eskov.notification.service;

import com.eskov.notification.dto.OperationType;

/**
 * Сервис для формирования и отправки email-уведомлений пользователям.
 */
public interface EmailService {

    /**
     * Отправляет пользователю email-уведомление в соответствии с типом операции.
     *
     * @param email     адрес электронной почты получателя
     * @param operation тип операции над пользователем (создание или удаление)
     * @throws IllegalArgumentException если email пустой/null или не указан тип операции
     */
    void sendUserNotification(String email, OperationType operation);
}
