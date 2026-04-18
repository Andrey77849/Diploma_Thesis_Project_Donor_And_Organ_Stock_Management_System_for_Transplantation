package com.mans.organ_donation_system.exception;

import com.mans.organ_donation_system.model.enums.OrganType;

/**
 * Исключение при отсутствии подходящего реципиента для органа
 */
public class NoMatchingRecipientException extends RuntimeException {
    
    public NoMatchingRecipientException(OrganType organType, String bloodType) {
        super(String.format("Не найдено подходящих реципиентов для органа типа %s с группой крови %s", 
                organType.getName(), bloodType));
    }
    
    public NoMatchingRecipientException(String message) {
        super(message);
    }
}
