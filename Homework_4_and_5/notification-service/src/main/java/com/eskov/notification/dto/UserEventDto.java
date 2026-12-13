package com.eskov.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO события, связанного с изменением состояния пользователя.
 * Используется для приема данных как через REST API, так и из брокера сообщений.
 *
 * @param email     адрес электронной почты пользователя
 * @param operation тип выполненной операции над пользователем
 */
public record UserEventDto(
        @NotBlank(message = "Email не может быть пустым")
        @Email(message = "Некорректный формат email")
        String email,

        @NotNull(message = "Тип операции обязателен (CREATED или DELETED)")
        OperationType operation
) { }
