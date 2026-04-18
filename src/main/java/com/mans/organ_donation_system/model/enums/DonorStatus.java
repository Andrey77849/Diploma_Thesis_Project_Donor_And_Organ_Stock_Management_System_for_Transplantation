package com.mans.organ_donation_system.model.enums;

/**
 * Статусы донора в системе
 */
public enum DonorStatus {
    ACTIVE("Active"),       // Активный донор
    PROCESSED("Processed"), // Обработан (органы изъяты)
    INACTIVE("Inactive");   // Неактивен

    private final String displayName;

    DonorStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
