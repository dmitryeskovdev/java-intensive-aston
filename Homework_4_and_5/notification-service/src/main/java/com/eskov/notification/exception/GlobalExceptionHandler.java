package com.eskov.notification.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Глобальный перехватчик исключений для REST-контроллеров сервиса уведомлений.
 * Преобразует внутренние и валидационные исключения в стандартизированные HTTP-ответы.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатывает ошибки валидации входящих DTO.
     *
     * @param ex исключение, содержащее список нарушенных ограничений полей
     * @return HTTP 400 Bad Request со словарем ошибок в формате «имя поля — сообщение»
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    /**
     * Обрабатывает исключения при передаче некорректных аргументов в бизнес-логику.
     *
     * @param ex выброшенное исключение {@link IllegalArgumentException}
     * @return HTTP 400 Bad Request с описанием ошибки в ключе {@code error}
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    /**
     * Обрабатывает сбои при взаимодействии с почтовым сервером.
     *
     * @param ex исключение почтового клиента {@link MailException}
     * @return HTTP 500 Internal Server Error с сообщением о сбое отправки
     */
    @ExceptionHandler(MailException.class)
    public ResponseEntity<Map<String, String>> handleMailError(MailException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Ошибка при отправке письма: " + ex.getMessage()));
    }
}
