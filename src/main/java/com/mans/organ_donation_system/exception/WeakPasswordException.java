package com.mans.organ_donation_system.exception;

import java.util.List;

/**
 * Исключение при слабом пароле
 */
public class WeakPasswordException extends IllegalArgumentException {
    
    private final List<String> validationErrors;

    public WeakPasswordException(List<String> validationErrors) {
        super("Пароль не соответствует требованиям безопасности: " + String.join(", ", validationErrors));
        this.validationErrors = validationErrors;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }
}
