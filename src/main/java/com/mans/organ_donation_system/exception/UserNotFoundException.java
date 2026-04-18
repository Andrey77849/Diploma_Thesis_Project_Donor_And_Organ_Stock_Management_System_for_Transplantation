package com.mans.organ_donation_system.exception;

/**
 * Исключение при отсутствии пользователя в базе данных
 */
public class UserNotFoundException extends ResourceNotFoundException {
    
    public UserNotFoundException(String username) {
        super("Пользователь '" + username + "' не найден");
    }
    
    public UserNotFoundException(Long id) {
        super("Пользователь с ID " + id + " не найден");
    }
}
