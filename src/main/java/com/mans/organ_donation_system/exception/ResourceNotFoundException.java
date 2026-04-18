package com.mans.organ_donation_system.exception;

/**
 * Исключение для случаев, когда ресурс не найден
 * Используется для возврата HTTP 404
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " с ID " + id + " не найден");
    }
}
