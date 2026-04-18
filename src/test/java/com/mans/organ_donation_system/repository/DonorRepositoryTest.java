package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.model.enums.DonorStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тесты для DonorRepository
 * Использует H2 in-memory database
 */
@DataJpaTest
@ActiveProfiles("test")
class DonorRepositoryTest {

    @Autowired
    private DonorRepository donorRepository;

    private Donor testDonor;

    @BeforeEach
    void setUp() {
        donorRepository.deleteAll();
        
        testDonor = new Donor();
        testDonor.setFirstName("Иван");
        testDonor.setLastName("Иванов");
        testDonor.setBloodType("A+");
        testDonor.setAge(35);
        testDonor.setStatus(DonorStatus.ACTIVE);
    }

    @Test
    @DisplayName("Сохранение донора")
    void saveDonor_ShouldPersist() {
        Donor saved = donorRepository.save(testDonor);
        
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFirstName()).isEqualTo("Иван");
        assertThat(saved.getBloodType()).isEqualTo("A+");
    }

    @Test
    @DisplayName("Поиск донора по ID")
    void findById_ShouldReturnDonor() {
        Donor saved = donorRepository.save(testDonor);
        
        Optional<Donor> found = donorRepository.findById(saved.getId());
        
        assertThat(found).isPresent();
        assertThat(found.get().getLastName()).isEqualTo("Иванов");
    }

    @Test
    @DisplayName("Получение всех доноров")
    void findAll_ShouldReturnAllDonors() {
        donorRepository.save(testDonor);
        
        Donor secondDonor = new Donor();
        secondDonor.setFirstName("Петр");
        secondDonor.setLastName("Петров");
        secondDonor.setBloodType("O-");
        secondDonor.setAge(40);
        secondDonor.setStatus(DonorStatus.ACTIVE);
        donorRepository.save(secondDonor);
        
        List<Donor> donors = donorRepository.findAll();
        
        assertThat(donors).hasSize(2);
    }

    @Test
    @DisplayName("Удаление донора")
    void deleteById_ShouldRemoveDonor() {
        Donor saved = donorRepository.save(testDonor);
        Long id = saved.getId();
        
        donorRepository.deleteById(id);
        
        Optional<Donor> found = donorRepository.findById(id);
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Подсчет доноров")
    void count_ShouldReturnCorrectNumber() {
        donorRepository.save(testDonor);
        
        long count = donorRepository.count();
        
        assertThat(count).isEqualTo(1);
    }
}
