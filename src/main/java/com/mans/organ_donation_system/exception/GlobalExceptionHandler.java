package com.mans.organ_donation_system.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Глобальный обработчик исключений для всех REST контроллеров
 * Централизует обработку ошибок и делает контроллеры "тонкими"
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Обработка NoMatchingRecipientException (нет подходящего реципиента)
     */
    @ExceptionHandler(NoMatchingRecipientException.class)
    public ResponseEntity<Map<String, Object>> handleNoMatchingRecipientException(NoMatchingRecipientException e) {
        log.warn("Не найден подходящий реципиент: {}", e.getMessage());
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", "No Matching Recipient");
        error.put("message", e.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Обработка OrganNotAvailableException (орган недоступен)
     */
    @ExceptionHandler(OrganNotAvailableException.class)
    public ResponseEntity<Map<String, Object>> handleOrganNotAvailableException(OrganNotAvailableException e) {
        log.warn("Орган недоступен: {}", e.getMessage());
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.CONFLICT.value());
        error.put("error", "Organ Not Available");
        error.put("message", e.getMessage());
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Обработка OrganExpiredException (срок годности органа истек)
     */
    @ExceptionHandler(OrganExpiredException.class)
    public ResponseEntity<Map<String, Object>> handleOrganExpiredException(OrganExpiredException e) {
        log.warn("Срок годности органа истек: {}", e.getMessage());
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.GONE.value());
        error.put("error", "Organ Expired");
        error.put("message", e.getMessage());
        
        return ResponseEntity.status(HttpStatus.GONE).body(error);
    }

    /**
     * Обработка AccountLockedException (аккаунт заблокирован)
     */
    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<Map<String, Object>> handleAccountLockedException(AccountLockedException e) {
        log.warn("Попытка входа в заблокированный аккаунт: {}", e.getMessage());
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.LOCKED.value());
        error.put("error", "Account Locked");
        error.put("message", e.getMessage());
        error.put("unlockTime", e.getUnlockTime());
        
        return ResponseEntity.status(HttpStatus.LOCKED).body(error);
    }

    /**
     * Обработка ошибок валидации (@Valid)
     * Возвращает детальную информацию о всех полях с ошибками
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException e) {
        Map<String, Object> error = new HashMap<>();
        Map<String, String> fieldErrors = new HashMap<>();
        
        e.getBindingResult().getAllErrors().forEach((err) -> {
            String fieldName = ((FieldError) err).getField();
            String errorMessage = err.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });
        
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Validation Failed");
        error.put("message", "Ошибки валидации данных");
        error.put("errors", fieldErrors);
        
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Обработка ResourceNotFoundException (ресурс не найден - 404)
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(ResourceNotFoundException e) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", "Not Found");
        error.put("message", e.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Обработка RuntimeException (общие ошибки бизнес-логики)
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException e) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Bad Request");
        error.put("message", e.getMessage());
        error.put("path", "/api");
        
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Обработка IllegalStateException (недопустимое состояние)
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalStateException(IllegalStateException e) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.CONFLICT.value());
        error.put("error", "Conflict");
        error.put("message", e.getMessage());
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Обработка IllegalArgumentException (неверные параметры)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException e) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Bad Request");
        error.put("message", e.getMessage());
        
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Обработка всех остальных исключений (fallback)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception e) {
        Map<String, Object> error = new HashMap<>();
        error.put("timestamp", LocalDateTime.now());
        error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.put("error", "Internal Server Error");
        error.put("message", "Произошла непредвиденная ошибка: " + e.getMessage());
        
        // В production можно убрать детали исключения для безопасности
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
