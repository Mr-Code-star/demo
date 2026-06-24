package com.example.demo.shared.interfaces.rest;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException exception,
            WebRequest request) {

        // Usar el locale del request
        Locale locale = request.getLocale();
        String message = messageSource.getMessage("validation.error.general", null, locale);

        Map<String, Object> errors = Map.of(
                "message", message,
                "errors", exception.getFieldErrors().stream()
                        .map(fieldError -> {
                            String errorMessage = messageSource.getMessage(fieldError, locale);
                            return Map.of(
                                    "field", fieldError.getField(),
                                    "message", errorMessage
                            );
                        })
                        .collect(Collectors.toList())
        );

        log.warn("Validation failed: {}", errors);
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(
            IllegalArgumentException exception,
            WebRequest request) {

        Locale locale = request.getLocale();
        String messageKey = exception.getMessage() != null ? exception.getMessage() : "errors.found";
        String message = Objects.requireNonNullElse(
                messageSource.getMessage(messageKey, null, messageKey, locale),
                messageKey
        );

        log.warn("Illegal argument: {}", message);
        return ResponseEntity.badRequest().body(Map.of(
                "error", messageKey,
                "message", message
        ));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Map<String, String>> handleGeneralException(
            Exception exception,
            WebRequest request) {

        Locale locale = request.getLocale();
        String message = messageSource.getMessage("favorite.source.error.general", null, locale);
        log.error("Unexpected error: ", exception);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error", "favorite.source.error.general",
                        "message", message
                ));
    }
}