package com.mans.organ_donation_system.model.enums;

/**
 * Статусы органа в системе донорства
 */
public enum OrganStatus {
    AVAILABLE("Available"),      // Доступен для трансплантации
    RESERVED("Reserved"),        // Зарезервирован для операции
    TRANSPLANTED("Transplanted"), // Трансплантирован
    EXPIRED("Expired");          // Истек срок годности

    private final String displayName;

    OrganStatus(String displayName) {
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
