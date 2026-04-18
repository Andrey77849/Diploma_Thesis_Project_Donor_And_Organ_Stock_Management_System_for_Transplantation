package com.mans.organ_donation_system.model.enums;

/**
 * Статусы реципиента в системе ожидания
 */
public enum RecipientStatus {
    WAITING("Waiting", "В очереди"),           // Ожидает орган
    MATCHED("Matched", "Подобран"),            // Орган подобран, ожидает операции
    TRANSPLANTED("Transplanted", "Трансплантирован"), // Операция проведена
    REMOVED("Removed", "Удален из очереди"),   // Удален (по медицинским причинам)
    DECEASED("Deceased", "Умер");              // Умер до операции

    private final String name;
    private final String displayNameRu;

    RecipientStatus(String name, String displayNameRu) {
        this.name = name;
        this.displayNameRu = displayNameRu;
    }

    public String getName() {
        return name;
    }

    public String getDisplayNameRu() {
        return displayNameRu;
    }

    @Override
    public String toString() {
        return name;
    }
}
