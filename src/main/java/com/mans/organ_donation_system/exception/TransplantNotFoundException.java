package com.mans.organ_donation_system.exception;

/**
 * Исключение при отсутствии трансплантации в базе данных
 */
public class TransplantNotFoundException extends ResourceNotFoundException {
    
    public TransplantNotFoundException(Long id) {
        super("Трансплантация с ID " + id + " не найдена");
    }
    
    public TransplantNotFoundException(String message) {
        super(message);
    }
}
