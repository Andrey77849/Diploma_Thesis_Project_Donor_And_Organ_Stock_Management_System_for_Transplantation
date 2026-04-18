package com.mans.organ_donation_system.model.enums;

/**
 * Исходы трансплантации
 */
public enum TransplantOutcome {
    PENDING("Pending"),       // Ожидает проведения
    COMPLETED("Completed"),   // Завершена успешно
    SUCCESS("Success"),       // Успешная операция
    FAILED("Failed"),         // Неудачная операция
    CANCELLED("Cancelled");   // Отменена

    private final String displayName;

    TransplantOutcome(String displayName) {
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
