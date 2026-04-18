package com.mans.organ_donation_system.model.enums;

/**
 * Уровни срочности для реципиентов
 * Используется в алгоритме матчинга для приоритизации
 */
public enum UrgencyLevel {
    CRITICAL("Critical", 3),  // Критический - высший приоритет
    HIGH("High", 2),          // Высокий
    LOW("Low", 1);            // Низкий

    private final String displayName;
    private final int priority; // Для сортировки в алгоритме матчинга

    UrgencyLevel(String displayName, int priority) {
        this.displayName = displayName;
        this.priority = priority;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
