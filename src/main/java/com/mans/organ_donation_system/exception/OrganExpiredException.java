package com.mans.organ_donation_system.exception;

/**
 * Исключение когда срок годности органа истек
 */
public class OrganExpiredException extends IllegalStateException {
    
    public OrganExpiredException(Long organId) {
        super(String.format("Орган ID %d больше не пригоден для трансплантации. Срок годности истек.", organId));
    }
    
    public OrganExpiredException(String message) {
        super(message);
    }
}
