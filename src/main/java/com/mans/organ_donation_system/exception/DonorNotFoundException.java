package com.mans.organ_donation_system.exception;

/**
 * Исключение при отсутствии донора в базе данных
 */
public class DonorNotFoundException extends ResourceNotFoundException {
    
    public DonorNotFoundException(Long id) {
        super("Донор с ID " + id + " не найден");
    }
    
    public DonorNotFoundException(String message) {
        super(message);
    }
}
