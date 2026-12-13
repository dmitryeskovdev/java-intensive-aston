package com.eskov.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * DTO ответа с информацией о пользователе.
 *
 * @param id        уникальный идентификатор пользователя
 * @param name      имя пользователя
 * @param email     адрес электронной почты
 * @param age       возраст пользователя
 * @param createdAt дата и время создания учетной записи
 */
public record UserResponseDto(
        @Schema(description = "Уникальный идентификатор пользователя", example = "100")
        Long id,

        @Schema(description = "Имя пользователя", example = "Dmitry")
        String name,

        @Schema(description = "Адрес электронной почты", example = "dmitry@example.com")
        String email,

        @Schema(description = "Возраст пользователя", example = "25")
        Integer age,

        @Schema(description = "Дата и время регистрации", example = "2026-12-01T12:00:00")
        LocalDateTime createdAt
) { }
