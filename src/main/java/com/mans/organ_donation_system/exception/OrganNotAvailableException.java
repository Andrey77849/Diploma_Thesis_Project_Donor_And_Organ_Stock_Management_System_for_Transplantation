package com.mans.organ_donation_system.exception;

import com.mans.organ_donation_system.model.enums.OrganStatus;

/**
 * Исключение когда орган недоступен для трансплантации
 */
public class OrganNotAvailableException extends IllegalStateException {
    
    public OrganNotAvailableException(Long organId, OrganStatus currentStatus) {
        super(String.format("Орган ID %d недоступен для трансплантации. Текущий статус: %s", 
                organId, currentStatus.getDisplayName()));
    }
    
    public OrganNotAvailableException(String message) {
        super(message);
    }
}
