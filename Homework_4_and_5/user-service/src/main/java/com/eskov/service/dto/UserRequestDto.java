package com.eskov.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * DTO запроса на создание или обновление данных пользователя.
 *
 * @param name  имя пользователя
 * @param email электронная почта пользователя
 * @param age   возраст пользователя
 */
@Schema(description = "Данные для создания или обновления пользователя")
public record UserRequestDto(
        @Schema(description = "Имя пользователя (только буквы, от 1 до 64 символов)", example = "Dmitry")
        @NotBlank(message = "Имя не должно быть пустым")
        @Pattern(
                regexp = "^[a-zA-Zа-яА-ЯёЁ]{1,64}$",
                message = "Имя должно содержать только буквы (от 1 до 64 символов)"
        )
        String name,

        @Schema(description = "Уникальный адрес электронной почты", example = "dmitry@example.com")
        @NotBlank(message = "Email не должен быть пустым")
        @Pattern(
                regexp = "^[a-zA-Z0-9]{1,128}@[a-zA-Z]{1,32}\\.[a-zA-Z]{1,8}$",
                message = "Некорректный формат email"
        )
        String email,

        @Schema(description = "Возраст пользователя (от 18 до 80 лет)", example = "25", minimum = "18", maximum = "80")
        @NotNull(message = "Возраст обязателен")
        @Min(value = 18, message = "Возраст должен быть не менее 18 лет")
        @Max(value = 80, message = "Возраст не должен превышать 80 лет")
        Integer age
) { }
