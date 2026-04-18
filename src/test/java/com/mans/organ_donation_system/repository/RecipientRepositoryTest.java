package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.model.enums.OrganType;
import com.mans.organ_donation_system.model.enums.UrgencyLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тесты для RecipientRepository
 */
@DataJpaTest
@ActiveProfiles("test")
class RecipientRepositoryTest {

    @Autowired
    private RecipientRepository recipientRepository;

    @BeforeEach
    void setUp() {
        recipientRepository.deleteAll();
    }

    private Recipient createRecipient(String name, OrganType organType, String bloodType, UrgencyLevel urgency) {
        Recipient recipient = new Recipient();
        recipient.setFullName(name);
        recipient.setNeededOrgan(organType);
        recipient.setBloodType(bloodType);
        recipient.setUrgencyLevel(urgency);
        return recipient;
    }

    @Test
    @DisplayName("Поиск по типу органа и группе крови")
    void findByNeededOrganAndBloodType_ShouldReturnMatches() {
        recipientRepository.save(createRecipient("Иван", OrganType.KIDNEY, "A+", UrgencyLevel.HIGH));
        recipientRepository.save(createRecipient("Петр", OrganType.KIDNEY, "A+", UrgencyLevel.LOW));
        recipientRepository.save(createRecipient("Мария", OrganType.HEART, "A+", UrgencyLevel.CRITICAL));

        List<Recipient> results = recipientRepository.findByNeededOrganAndBloodType(OrganType.KIDNEY, "A+");

        assertThat(results).hasSize(2);
        assertThat(results).extracting(Recipient::getFullName)
                .containsExactlyInAnyOrder("Иван", "Петр");
    }

    @Test
    @DisplayName("Поиск по типу органа и списку групп крови")
    void findByNeededOrganAndBloodTypeIn_ShouldReturnCompatibleMatches() {
        recipientRepository.save(createRecipient("Иван", OrganType.KIDNEY, "A+", UrgencyLevel.HIGH));
        recipientRepository.save(createRecipient("Петр", OrganType.KIDNEY, "O+", UrgencyLevel.LOW));
        recipientRepository.save(createRecipient("Мария", OrganType.KIDNEY, "B+", UrgencyLevel.CRITICAL));

        List<Recipient> results = recipientRepository.findByNeededOrganAndBloodTypeIn(
                OrganType.KIDNEY, Arrays.asList("A+", "O+"));

        assertThat(results).hasSize(2);
        assertThat(results).extracting(Recipient::getFullName)
                .containsExactlyInAnyOrder("Иван", "Петр");
    }

    @Test
    @DisplayName("Поиск по уровню срочности")
    void findByUrgencyLevel_ShouldReturnCriticalPatients() {
        recipientRepository.save(createRecipient("Иван", OrganType.KIDNEY, "A+", UrgencyLevel.CRITICAL));
        recipientRepository.save(createRecipient("Петр", OrganType.HEART, "O+", UrgencyLevel.LOW));

        List<Recipient> critical = recipientRepository.findByUrgencyLevel(UrgencyLevel.CRITICAL);

        assertThat(critical).hasSize(1);
        assertThat(critical.get(0).getFullName()).isEqualTo("Иван");
    }
}
