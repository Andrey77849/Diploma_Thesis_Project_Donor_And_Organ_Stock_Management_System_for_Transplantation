package com.mans.organ_donation_system.model.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для матрицы совместимости групп крови
 */
class BloodTypeTest {

    @Test
    @DisplayName("O- является универсальным донором")
    void oNegative_IsUniversalDonor() {
        // O- может быть донором для всех групп крови
        for (BloodType recipientType : BloodType.values()) {
            assertTrue(recipientType.isCompatibleWith("O-"),
                "O- должен быть совместим с " + recipientType.getDisplayName());
        }
    }

    @Test
    @DisplayName("AB+ является универсальным реципиентом")
    void abPositive_IsUniversalRecipient() {
        // AB+ может получать от всех групп крови
        List<String> compatibleDonors = BloodType.AB_POSITIVE.getCompatibleDonorTypes();
        assertEquals(8, compatibleDonors.size(), 
            "AB+ должен иметь 8 совместимых групп крови доноров");
    }

    @Test
    @DisplayName("Резус-отрицательный может получать только от резус-отрицательного")
    void negativeRhesus_OnlyAcceptsNegative() {
        // A- может получать только от A- и O-
        List<String> aNegativeCompatible = BloodType.A_NEGATIVE.getCompatibleDonorTypes();
        assertTrue(aNegativeCompatible.contains("A-"));
        assertTrue(aNegativeCompatible.contains("O-"));
        assertFalse(aNegativeCompatible.contains("A+"));
        assertFalse(aNegativeCompatible.contains("O+"));
    }

    @ParameterizedTest
    @DisplayName("Проверка совместимости групп крови")
    @CsvSource({
        "A+, A+, true",
        "A+, A-, true",
        "A+, O+, true",
        "A+, O-, true",
        "A+, B+, false",
        "A+, AB+, false",
        "O-, O-, true",
        "O-, A+, false",
        "B+, O-, true",
        "B+, A-, false"
    })
    void bloodTypeCompatibility(String recipientType, String donorType, boolean expected) {
        BloodType recipient = BloodType.fromString(recipientType);
        assertEquals(expected, recipient.isCompatibleWith(donorType),
            String.format("Совместимость %s <- %s должна быть %s", 
                recipientType, donorType, expected));
    }

    @Test
    @DisplayName("fromString корректно парсит группу крови")
    void fromString_ParsesCorrectly() {
        assertEquals(BloodType.A_POSITIVE, BloodType.fromString("A+"));
        assertEquals(BloodType.O_NEGATIVE, BloodType.fromString("O-"));
        assertEquals(BloodType.AB_POSITIVE, BloodType.fromString("AB+"));
    }

    @Test
    @DisplayName("fromString выбрасывает исключение для неизвестной группы крови")
    void fromString_ThrowsForUnknownType() {
        assertThrows(IllegalArgumentException.class, () -> 
            BloodType.fromString("X+"));
    }

    @Test
    @DisplayName("getCompatibleDonorsFor возвращает корректный список")
    void getCompatibleDonorsFor_ReturnsCorrectList() {
        List<String> compatible = BloodType.getCompatibleDonorsFor("B+");
        assertTrue(compatible.contains("B+"));
        assertTrue(compatible.contains("B-"));
        assertTrue(compatible.contains("O+"));
        assertTrue(compatible.contains("O-"));
        assertFalse(compatible.contains("A+"));
        assertFalse(compatible.contains("AB+"));
    }
}
