package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.model.Organ;
import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.model.Transplant;
import com.mans.organ_donation_system.model.enums.DonorStatus;
import com.mans.organ_donation_system.model.enums.OrganStatus;
import com.mans.organ_donation_system.model.enums.OrganType;
import com.mans.organ_donation_system.model.enums.TransplantOutcome;
import com.mans.organ_donation_system.model.enums.UrgencyLevel;
import com.mans.organ_donation_system.repository.HospitalRepository;
import com.mans.organ_donation_system.repository.OrganRepository;
import com.mans.organ_donation_system.repository.RecipientRepository;
import com.mans.organ_donation_system.repository.TransplantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для TransplantService
 * Тестируют основную бизнес-логику матчинга органов и реципиентов
 */
@ExtendWith(MockitoExtension.class)
class TransplantServiceTest {

    @Mock
    private TransplantRepository transplantRepository;

    @Mock
    private OrganRepository organRepository;

    @Mock
    private RecipientRepository recipientRepository;

    @Mock
    private HospitalRepository hospitalRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private TransplantService transplantService;

    private Donor testDonor;
    private Organ testOrgan;
    private Recipient criticalRecipient;
    private Recipient lowRecipient;

    @BeforeEach
    void setUp() {
        // Создаем тестового донора
        testDonor = new Donor();
        testDonor.setId(1L);
        testDonor.setFirstName("Иван");
        testDonor.setLastName("Иванов");
        testDonor.setBloodType("A+");
        testDonor.setAge(35);
        testDonor.setStatus(DonorStatus.ACTIVE);

        // Создаем тестовый орган
        testOrgan = new Organ();
        testOrgan.setId(1L);
        testOrgan.setOrganType(OrganType.KIDNEY);
        testOrgan.setStatus(OrganStatus.AVAILABLE);
        testOrgan.setViabilityHours(24);
        testOrgan.setRegisteredAt(LocalDateTime.now());
        testOrgan.setDonor(testDonor);

        // Создаем реципиента с критическим уровнем срочности
        criticalRecipient = new Recipient();
        criticalRecipient.setId(1L);
        criticalRecipient.setFullName("Петр Петров");
        criticalRecipient.setNeededOrgan(OrganType.KIDNEY);
        criticalRecipient.setBloodType("A+");
        criticalRecipient.setUrgencyLevel(UrgencyLevel.CRITICAL);
        criticalRecipient.setRegistrationDate(LocalDate.now().minusDays(10));

        // Создаем реципиента с низким уровнем срочности
        lowRecipient = new Recipient();
        lowRecipient.setId(2L);
        lowRecipient.setFullName("Сидор Сидоров");
        lowRecipient.setNeededOrgan(OrganType.KIDNEY);
        lowRecipient.setBloodType("A+");
        lowRecipient.setUrgencyLevel(UrgencyLevel.LOW);
        lowRecipient.setRegistrationDate(LocalDate.now().minusDays(30)); // Зарегистрирован раньше
    }

    @Test
    @DisplayName("Матчинг выбирает реципиента с наивысшим приоритетом (Critical)")
    void matchOrganToRecipient_SelectsCriticalPriorityFirst() {
        // Given
        when(organRepository.findById(1L)).thenReturn(Optional.of(testOrgan));
        when(recipientRepository.findByNeededOrganAndBloodTypeIn(eq(OrganType.KIDNEY), anyList()))
                .thenReturn(Arrays.asList(lowRecipient, criticalRecipient));
        when(transplantRepository.save(any(Transplant.class))).thenAnswer(i -> i.getArgument(0));
        when(organRepository.save(any(Organ.class))).thenAnswer(i -> i.getArgument(0));
        when(hospitalRepository.findByName("Test Hospital")).thenReturn(Optional.empty());
        when(hospitalRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // When
        Transplant result = transplantService.matchOrganToRecipient(1L, "Test Hospital");

        // Then
        assertNotNull(result);
        assertEquals(criticalRecipient, result.getRecipient(), 
            "Должен быть выбран реципиент с Critical уровнем срочности");
        assertEquals(testOrgan, result.getOrgan());
        assertEquals(TransplantOutcome.PENDING, result.getOutcome());
        assertEquals("Test Hospital", result.getHospitalName());
        
        // Проверяем, что орган был зарезервирован
        verify(organRepository).save(argThat(organ -> 
            organ.getStatus() == OrganStatus.RESERVED));
    }

    @Test
    @DisplayName("Матчинг выбрасывает исключение, если орган уже зарезервирован")
    void matchOrganToRecipient_ThrowsIfOrganNotAvailable() {
        // Given
        testOrgan.setStatus(OrganStatus.RESERVED);
        when(organRepository.findById(1L)).thenReturn(Optional.of(testOrgan));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            transplantService.matchOrganToRecipient(1L, "Test Hospital")
        );
        
        assertTrue(exception.getMessage().contains("зарезервирован"));
    }

    @Test
    @DisplayName("Матчинг выбрасывает исключение, если нет подходящих реципиентов")
    void matchOrganToRecipient_ThrowsIfNoMatchingRecipients() {
        // Given
        when(organRepository.findById(1L)).thenReturn(Optional.of(testOrgan));
        when(recipientRepository.findByNeededOrganAndBloodTypeIn(eq(OrganType.KIDNEY), anyList()))
                .thenReturn(List.of()); // Пустой список

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            transplantService.matchOrganToRecipient(1L, "Test Hospital")
        );
        
        assertTrue(exception.getMessage().contains("Не найдено подходящих реципиентов"));
    }

    @Test
    @DisplayName("Матчинг помечает орган как истекший, если время жизнеспособности прошло")
    void matchOrganToRecipient_MarksOrganExpiredIfViabilityPassed() {
        // Given
        testOrgan.setRegisteredAt(LocalDateTime.now().minusHours(48)); // Зарегистрирован 48 часов назад
        testOrgan.setViabilityHours(24); // Жизнеспособность 24 часа
        when(organRepository.findById(1L)).thenReturn(Optional.of(testOrgan));
        when(organRepository.save(any(Organ.class))).thenAnswer(i -> i.getArgument(0));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
            transplantService.matchOrganToRecipient(1L, "Test Hospital")
        );
        
        assertTrue(exception.getMessage().contains("Срок годности истек"));
        
        // Проверяем, что орган был помечен как истекший
        verify(organRepository).save(argThat(organ -> 
            organ.getStatus() == OrganStatus.EXPIRED));
    }

    @Test
    @DisplayName("Завершение трансплантации устанавливает статус COMPLETED")
    void completeTransplant_SetsStatusCompleted() {
        // Given
        Transplant transplant = new Transplant();
        transplant.setId(1L);
        transplant.setOrgan(testOrgan);
        transplant.setRecipient(criticalRecipient);
        transplant.setOutcome(TransplantOutcome.PENDING);
        
        when(transplantRepository.findById(1L)).thenReturn(Optional.of(transplant));
        when(transplantRepository.save(any(Transplant.class))).thenAnswer(i -> i.getArgument(0));

        // When
        transplantService.completeTransplant(1L);

        // Then
        verify(transplantRepository).save(argThat(t -> 
            t.getOutcome() == TransplantOutcome.COMPLETED));
    }

    @Test
    @DisplayName("Отмена трансплантации возвращает орган в статус AVAILABLE")
    void cancelTransplant_ReturnsOrganToAvailable() {
        // Given
        Transplant transplant = new Transplant();
        transplant.setId(1L);
        transplant.setOrgan(testOrgan);
        transplant.setRecipient(criticalRecipient);
        transplant.setOutcome(TransplantOutcome.PENDING);
        testOrgan.setStatus(OrganStatus.RESERVED);
        
        when(transplantRepository.findById(1L)).thenReturn(Optional.of(transplant));
        when(transplantRepository.save(any(Transplant.class))).thenAnswer(i -> i.getArgument(0));
        when(organRepository.save(any(Organ.class))).thenAnswer(i -> i.getArgument(0));

        // When
        transplantService.cancelTransplant(1L);

        // Then
        verify(organRepository).save(argThat(organ -> 
            organ.getStatus() == OrganStatus.AVAILABLE));
        verify(transplantRepository).save(argThat(t -> 
            t.getOutcome() == TransplantOutcome.CANCELLED));
    }

    @Test
    @DisplayName("Нельзя отменить уже завершенную трансплантацию")
    void cancelTransplant_ThrowsIfAlreadyCompleted() {
        // Given
        Transplant transplant = new Transplant();
        transplant.setId(1L);
        transplant.setOutcome(TransplantOutcome.COMPLETED);
        
        when(transplantRepository.findById(1L)).thenReturn(Optional.of(transplant));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
            transplantService.cancelTransplant(1L)
        );
        
        assertTrue(exception.getMessage().contains("Нельзя отменить"));
    }
}
