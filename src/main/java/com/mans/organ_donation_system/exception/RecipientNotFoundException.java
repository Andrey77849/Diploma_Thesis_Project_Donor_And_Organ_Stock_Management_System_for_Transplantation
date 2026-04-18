package com.mans.organ_donation_system.exception;

/**
 * Исключение при отсутствии реципиента в базе данных
 */
public class RecipientNotFoundException extends ResourceNotFoundException {
    
    public RecipientNotFoundException(Long id) {
        super("Реципиент с ID " + id + " не найден");
    }
    
    public RecipientNotFoundException(String message) {
        super(message);
    }
}
