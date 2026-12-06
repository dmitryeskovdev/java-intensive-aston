package com.eskov.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UserRequestDto(
        @NotBlank(message = "Имя не должно быть пустым")
        @Pattern(
                regexp = "^[a-zA-Zа-яА-ЯёЁ]{1,64}$",
                message = "Имя должно содержать только буквы (от 1 до 64 символов)"
        )
        String name,

        @NotBlank(message = "Email не должен быть пустым")
        @Pattern(
                regexp = "^[a-zA-Z0-9]{1,128}@[a-zA-Z]{1,32}\\.[a-zA-Z]{1,8}$",
                message = "Некорректный формат email"
        )
        String email,

        @NotNull(message = "Возраст обязателен")
        @Min(value = 18, message = "Возраст должен быть не менее 18 лет")
        @Max(value = 80, message = "Возраст не должен превышать 80 лет")
        Integer age
) { }
