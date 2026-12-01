package com.example.gallery.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Общий формат JSON-ответа об ошибке
    private ResponseEntity<Map<String, Object>> buildBody(HttpStatus status, String message,
                                                          String hint, String type) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);   // что произошло
        body.put("hint", hint);         // как исправить
        body.put("exceptionType", type);
        return ResponseEntity.status(status).body(body);
    }

        @ExceptionHandler(ValidationException.class)
        public ResponseEntity<Map<String, Object>> handleValidation(ValidationException ex) {
            log.warn("Validation error: {} | Hint: {}", ex.getMessage(), ex.getHint());
            return buildBody(HttpStatus.BAD_REQUEST, ex.getMessage(), ex.getHint(), "ValidationException");
        }

        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleNotFound(EntityNotFoundException ex) {
            log.warn("Entity not found: {} | Hint: {}", ex.getMessage(), ex.getHint());
            return buildBody(HttpStatus.NOT_FOUND, ex.getMessage(), ex.getHint(), "EntityNotFoundException");
        }

        @ExceptionHandler(BusinessRuleException.class)
        public ResponseEntity<Map<String, Object>> handleBusinessRule(BusinessRuleException ex) {
            log.warn("Business rule violated: {} | Hint: {}", ex.getMessage(), ex.getHint());
            return buildBody(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), ex.getHint(), "BusinessRuleException");
        }

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<Map<String, Object>> handleCredentials(InvalidCredentialsException ex) {
            log.warn("Invalid credentials: {} | Hint: {}", ex.getMessage(), ex.getHint());
            return buildBody(HttpStatus.UNAUTHORIZED, ex.getMessage(), ex.getHint(), "InvalidCredentialsException");
        }

        @ExceptionHandler(DuplicateEntityException.class)
        public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateEntityException ex) {
            log.warn("Duplicate entity: {} | Hint: {}", ex.getMessage(), ex.getHint());
            return buildBody(HttpStatus.CONFLICT, ex.getMessage(), ex.getHint(), "DuplicateEntityException");
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
            log.warn("Access denied: {} | Hint: {}", ex.getMessage(), ex.getHint());
            return buildBody(HttpStatus.FORBIDDEN, ex.getMessage(), ex.getHint(), "AccessDeniedException");
        }

        @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
        public ResponseEntity<Map<String, Object>> handleSpringAccessDenied(
                org.springframework.security.access.AccessDeniedException ex) {
            log.warn("Spring Security access denied: {}", ex.getMessage());
            return buildBody(HttpStatus.FORBIDDEN,
                    "Access denied by Spring Security",
                    "Check your role permissions or authenticate again",
                    "SpringAccessDeniedException");
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
            log.error("Unexpected error", ex);
            return buildBody(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unexpected server error: " + ex.getMessage(),
                    "Try again later or contact the administrator",
                    ex.getClass().getSimpleName());
        }
    }
