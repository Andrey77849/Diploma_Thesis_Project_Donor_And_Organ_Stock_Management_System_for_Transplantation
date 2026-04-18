package com.mans.organ_donation_system.model.enums;

/**
 * Типы органов для трансплантации
 * Включает медицинские стандарты времени жизнеспособности
 */
public enum OrganType {
    HEART("Heart", "Сердце", 6),
    LUNG("Lung", "Легкие", 6),
    LIVER("Liver", "Печень", 12),
    KIDNEY("Kidney", "Почка", 36),
    PANCREAS("Pancreas", "Поджелудочная железа", 12),
    INTESTINE("Intestine", "Кишечник", 8),
    CORNEA("Cornea", "Роговица", 168); // 7 дней

    private final String name;
    private final String displayNameRu;
    private final int defaultViabilityHours;

    OrganType(String name, String displayNameRu, int defaultViabilityHours) {
        this.name = name;
        this.displayNameRu = displayNameRu;
        this.defaultViabilityHours = defaultViabilityHours;
    }

    public String getName() {
        return name;
    }

    public String getDisplayNameRu() {
        return displayNameRu;
    }

    public int getDefaultViabilityHours() {
        return defaultViabilityHours;
    }

    @Override
    public String toString() {
        return name;
    }
}
