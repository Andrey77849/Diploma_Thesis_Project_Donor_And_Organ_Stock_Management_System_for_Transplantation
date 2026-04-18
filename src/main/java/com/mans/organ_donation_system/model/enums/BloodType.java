package com.mans.organ_donation_system.model.enums;

import java.util.Arrays;
import java.util.List;

/**
 * Группы крови с матрицей совместимости для трансплантации
 * 
 * Правила совместимости:
 * - O- является универсальным донором
 * - AB+ является универсальным реципиентом
 * - Резус-отрицательный может получать только от резус-отрицательного
 */
public enum BloodType {
    O_NEGATIVE("O-", Arrays.asList("O-")),
    O_POSITIVE("O+", Arrays.asList("O-", "O+")),
    A_NEGATIVE("A-", Arrays.asList("O-", "A-")),
    A_POSITIVE("A+", Arrays.asList("O-", "O+", "A-", "A+")),
    B_NEGATIVE("B-", Arrays.asList("O-", "B-")),
    B_POSITIVE("B+", Arrays.asList("O-", "O+", "B-", "B+")),
    AB_NEGATIVE("AB-", Arrays.asList("O-", "A-", "B-", "AB-")),
    AB_POSITIVE("AB+", Arrays.asList("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+")); // Universal recipient

    private final String displayName;
    private final List<String> compatibleDonorTypes;

    BloodType(String displayName, List<String> compatibleDonorTypes) {
        this.displayName = displayName;
        this.compatibleDonorTypes = compatibleDonorTypes;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Получить список групп крови доноров, совместимых с этим реципиентом
     */
    public List<String> getCompatibleDonorTypes() {
        return compatibleDonorTypes;
    }

    /**
     * Проверить, совместим ли донор с реципиентом
     */
    public boolean isCompatibleWith(String donorBloodType) {
        return compatibleDonorTypes.contains(donorBloodType);
    }

    /**
     * Найти BloodType по строковому значению
     */
    public static BloodType fromString(String bloodType) {
        for (BloodType bt : BloodType.values()) {
            if (bt.displayName.equals(bloodType)) {
                return bt;
            }
        }
        throw new IllegalArgumentException("Unknown blood type: " + bloodType);
    }

    /**
     * Получить все совместимые группы крови доноров для данного реципиента
     */
    public static List<String> getCompatibleDonorsFor(String recipientBloodType) {
        return fromString(recipientBloodType).getCompatibleDonorTypes();
    }

    /**
     * Получить список групп крови реципиентов, совместимых с донором
     */
    public static List<String> getCompatibleRecipientsFor(String donorBloodType) {
        return Arrays.stream(BloodType.values())
                .filter(recipientType -> recipientType.isCompatibleWith(donorBloodType))
                .map(BloodType::getDisplayName)
                .toList();
    }

    @Override
    public String toString() {
        return displayName;
    }
}
