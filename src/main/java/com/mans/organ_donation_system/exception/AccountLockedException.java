package com.mans.organ_donation_system.exception;

import java.time.LocalDateTime;

/**
 * Исключение при попытке входа в заблокированный аккаунт
 */
public class AccountLockedException extends RuntimeException {
    
    private final LocalDateTime unlockTime;

    public AccountLockedException(String username, LocalDateTime unlockTime) {
        super(String.format("Аккаунт '%s' заблокирован. Разблокировка в: %s", username, unlockTime));
        this.unlockTime = unlockTime;
    }

    public LocalDateTime getUnlockTime() {
        return unlockTime;
    }
}
