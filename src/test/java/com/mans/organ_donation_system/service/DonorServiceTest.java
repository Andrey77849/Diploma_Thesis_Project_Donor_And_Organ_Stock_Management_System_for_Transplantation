package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.exception.DonorNotFoundException;
import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.model.enums.DonorStatus;
import com.mans.organ_donation_system.repository.DonorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit тесты для DonorService
 */
@ExtendWith(MockitoExtension.class)
class DonorServiceTest {

    @Mock
    private DonorRepository donorRepository;

    @InjectMocks
    private DonorService donorService;

    private Donor testDonor;

    @BeforeEach
    void setUp() {
        testDonor = new Donor();
        testDonor.setId(1L);
        testDonor.setFirstName("Иван");
        testDonor.setLastName("Иванов");
        testDonor.setBloodType("A+");
        testDonor.setAge(35);
        testDonor.setStatus(DonorStatus.ACTIVE);
    }

    @Test
    @DisplayName("Регистрация нового донора")
    void registerDonor_ShouldSaveAndReturnDonor() {
        when(donorRepository.save(any(Donor.class))).thenReturn(testDonor);

        Donor result = donorService.registerDonor(testDonor);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("Иван");
        verify(donorRepository, times(1)).save(testDonor);
    }

    @Test
    @DisplayName("Получение всех доноров")
    void getAllDonors_ShouldReturnList() {
        when(donorRepository.findAll()).thenReturn(Arrays.asList(testDonor));

        List<Donor> results = donorService.getAllDonors();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getLastName()).isEqualTo("Иванов");
    }

    @Test
    @DisplayName("Получение донора по ID - успешно")
    void getDonorById_WhenExists_ShouldReturnDonor() {
        when(donorRepository.findById(1L)).thenReturn(Optional.of(testDonor));

        Donor result = donorService.getDonorById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Получение донора по ID - не найден")
    void getDonorById_WhenNotExists_ShouldThrowException() {
        when(donorRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> donorService.getDonorById(999L))
                .isInstanceOf(DonorNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("Удаление донора")
    void deleteDonor_ShouldCallRepository() {
        donorService.deleteDonor(1L);

        verify(donorRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Подсчет всех доноров")
    void countAllDonors_ShouldReturnCount() {
        when(donorRepository.count()).thenReturn(5L);

        long count = donorService.countAllDonors();

        assertThat(count).isEqualTo(5L);
    }
}
