package com.mans.organ_donation_system.exception;

/**
 * Исключение при отсутствии органа в базе данных
 */
public class OrganNotFoundException extends ResourceNotFoundException {
    
    public OrganNotFoundException(Long id) {
        super("Орган с ID " + id + " не найден");
    }
    
    public OrganNotFoundException(String message) {
        super(message);
    }
}
