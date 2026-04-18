package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.exception.NoMatchingRecipientException;
import com.mans.organ_donation_system.exception.OrganExpiredException;
import com.mans.organ_donation_system.exception.OrganNotAvailableException;
import com.mans.organ_donation_system.exception.OrganNotFoundException;
import com.mans.organ_donation_system.exception.RecipientNotFoundException;
import com.mans.organ_donation_system.exception.TransplantNotFoundException;
import com.mans.organ_donation_system.model.Hospital;
import com.mans.organ_donation_system.model.Organ;
import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.model.Transplant;
import com.mans.organ_donation_system.model.enums.BloodType;
import com.mans.organ_donation_system.model.enums.OrganStatus;
import com.mans.organ_donation_system.model.enums.RecipientStatus;
import com.mans.organ_donation_system.model.enums.TransplantOutcome;
import com.mans.organ_donation_system.repository.HospitalRepository;
import com.mans.organ_donation_system.repository.OrganRepository;
import com.mans.organ_donation_system.repository.RecipientRepository;
import com.mans.organ_donation_system.repository.TransplantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class TransplantService {

    private static final Logger log = LoggerFactory.getLogger(TransplantService.class);

    private final TransplantRepository transplantRepository;
    private final OrganRepository organRepository;
    private final RecipientRepository recipientRepository;
    private final HospitalRepository hospitalRepository;
    private final AuditLogService auditLogService;

    public TransplantService(TransplantRepository transplantRepository,
                             OrganRepository organRepository,
                             RecipientRepository recipientRepository,
                             HospitalRepository hospitalRepository,
                             AuditLogService auditLogService) {
        this.transplantRepository = transplantRepository;
        this.organRepository = organRepository;
        this.recipientRepository = recipientRepository;
        this.hospitalRepository = hospitalRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * Главный метод: автоматически находит подходящего реципиента для органа
     * и создает запись о трансплантации
     * 
     * @param organId ID органа, который нужно привязать
     * @param hospitalName Название больницы, где будет проведена операция
     * @return Созданная запись о трансплантации
     * @throws RuntimeException если орган не найден или нет подходящих реципиентов
     */
    @Transactional
    public Transplant matchOrganToRecipient(Long organId, String hospitalName) {
        // 1. Найти орган по ID
        Organ organ = organRepository.findById(organId)
                .orElseThrow(() -> new OrganNotFoundException(organId));

        // 2. Проверить, что орган доступен
        if (organ.getStatus() != OrganStatus.AVAILABLE) {
            throw new OrganNotAvailableException(organId, organ.getStatus());
        }

        // 2.1. Проверить, не истекло ли время жизнеспособности органа
        if (organ.getRegisteredAt() != null && organ.getViabilityHours() > 0) {
            LocalDateTime expiryTime = organ.getRegisteredAt().plusHours(organ.getViabilityHours());
            if (LocalDateTime.now().isAfter(expiryTime)) {
                organ.setStatus(OrganStatus.EXPIRED);
                organRepository.save(organ);
                throw new OrganExpiredException(organId);
            }
        }

        // 3. Получить группу крови донора из органа
        String donorBloodType = organ.getDonor().getBloodType();

        // 4. Найти всех подходящих реципиентов (по типу органа и совместимости групп крови)
        List<String> compatibleRecipientTypes = BloodType.getCompatibleRecipientsFor(donorBloodType);
        List<Recipient> candidates = recipientRepository.findByNeededOrganAndBloodTypeIn(
                organ.getOrganType(),
                compatibleRecipientTypes
        );

        if (candidates.isEmpty()) {
            throw new NoMatchingRecipientException(organ.getOrganType(), donorBloodType);
        }

        // 5. Выбрать наиболее подходящего реципиента по приоритету срочности
        // Приоритет: Critical > High > Low (используем priority из enum), затем по дате регистрации
        Recipient selectedRecipient = candidates.stream()
                .sorted(Comparator
                        .comparing((Recipient r) -> -r.getUrgencyLevel().getPriority()) // Выше priority = выше приоритет
                        .thenComparing(Recipient::getRegistrationDate)) // Раньше зарегистрирован = выше приоритет
                .findFirst()
                .orElseThrow(() -> new NoMatchingRecipientException(organ.getOrganType(), donorBloodType));

        // 6. Создать запись о трансплантации
        Transplant transplant = new Transplant();
        transplant.setOrgan(organ);
        transplant.setRecipient(selectedRecipient);
        assignHospital(transplant, hospitalName);
        transplant.setOutcome(TransplantOutcome.PENDING); // Операция еще не проведена

        // 7. Обновить статус органа (больше не доступен)
        organ.setStatus(OrganStatus.RESERVED);
        organRepository.save(organ);

        // 7.1. Обновить статус реципиента (подобран)
        selectedRecipient.setStatus(RecipientStatus.MATCHED);
        recipientRepository.save(selectedRecipient);

        // 8. Сохранить запись о трансплантации
        return transplantRepository.save(transplant);
    }

    /**
     * Создать трансплантацию вручную (с указанием конкретного реципиента)
     * 
     * @param organId ID органа
     * @param recipientId ID реципиента
     * @param scheduledDate Запланированная дата операции
     * @param hospitalName Название больницы
     * @return Созданная запись о трансплантации
     */
    @Transactional
    public Transplant createTransplant(Long organId, Long recipientId, LocalDate scheduledDate, String hospitalName) {
        Organ organ = organRepository.findById(organId)
                .orElseThrow(() -> new OrganNotFoundException(organId));

        Recipient recipient = recipientRepository.findById(recipientId)
                .orElseThrow(() -> new RecipientNotFoundException(recipientId));

        if (organ.getStatus() != OrganStatus.AVAILABLE) {
            throw new OrganNotAvailableException(organId, organ.getStatus());
        }

        Transplant transplant = new Transplant();
        transplant.setOrgan(organ);
        transplant.setRecipient(recipient);
        transplant.setTransplantDate(scheduledDate != null ? scheduledDate : LocalDate.now());
        assignHospital(transplant, hospitalName);
        transplant.setOutcome(TransplantOutcome.PENDING);

        organ.setStatus(OrganStatus.RESERVED);
        organRepository.save(organ);

        recipient.setStatus(RecipientStatus.MATCHED);
        recipientRepository.save(recipient);

        return transplantRepository.save(transplant);
    }

    /**
     * Автоматический подбор реципиента без указания больницы
     * Использует дефолтное имя больницы
     * 
     * @param organId ID органа
     * @return Созданная запись о трансплантации
     */
    @Transactional
    public Transplant createAutoMatch(Long organId) {
        return matchOrganToRecipient(organId, "Unknown Hospital");
    }

    /**
     * Получить трансплантацию по ID
     */
    @Transactional(readOnly = true)
    public Transplant getTransplantById(Long id) {
        return transplantRepository.findById(id)
                .orElseThrow(() -> new TransplantNotFoundException(id));
    }

    /**
     * Получить все проведенные трансплантации (без пагинации для совместимости)
     */
    @Transactional(readOnly = true)
    public List<Transplant> getAllTransplants() {
        return transplantRepository.findAll();
    }

    /**
     * Получить все проведенные трансплантации с пагинацией
     */
    @Transactional(readOnly = true)
    public Page<Transplant> getAllTransplants(Pageable pageable) {
        log.debug("Получение трансплантаций, страница: {}", pageable.getPageNumber());
        return transplantRepository.findAll(pageable);
    }

    /**
     * Получить трансплантации конкретного реципиента
     */
    @Transactional(readOnly = true)
    public List<Transplant> getTransplantsByRecipient(Long recipientId) {
        return transplantRepository.findByRecipientId(recipientId);
    }
    
    /**
     * Обновить трансплантацию (например, изменить outcome)
     */
    @Transactional
    public Transplant updateTransplant(Transplant transplant) {
        Transplant existing = getTransplantById(transplant.getId());
        existing.setOutcome(transplant.getOutcome());
        updateRecipientStatusForOutcome(existing);
        return transplantRepository.save(existing);
    }

    /**
     * Завершить трансплантацию (отметить как успешную)
     */
    @Transactional
    public void completeTransplant(Long transplantId) {
        Transplant transplant = getTransplantById(transplantId);

        if (transplant.getOutcome() != TransplantOutcome.PENDING) {
            throw new IllegalStateException("Можно завершить только трансплантации со статусом Pending. Текущий статус: " + transplant.getOutcome());
        }

        transplant.setOutcome(TransplantOutcome.COMPLETED);
        updateRecipientStatusForOutcome(transplant);
        transplantRepository.save(transplant);
        
        // Логирование действия (username получаем из SecurityContext)
        String username = com.mans.organ_donation_system.util.SecurityUtils.getCurrentUsername();
        auditLogService.logTransplantCompleted(transplantId, username);
    }

    /**
     * Отменить трансплантацию (вернуть орган в доступные)
     */
    @Transactional
    public void cancelTransplant(Long transplantId) {
        Transplant transplant = getTransplantById(transplantId);

        if (transplant.getOutcome() == TransplantOutcome.COMPLETED) {
            throw new IllegalStateException("Нельзя отменить уже завершенную трансплантацию");
        }

        transplant.setOutcome(TransplantOutcome.CANCELLED);
        updateRecipientStatusForOutcome(transplant);
        
        Organ organ = transplant.getOrgan();
        organ.setStatus(OrganStatus.AVAILABLE);
        organRepository.save(organ);

        transplantRepository.save(transplant);
        
        // Логирование действия (username получаем из SecurityContext)
        String username = com.mans.organ_donation_system.util.SecurityUtils.getCurrentUsername();
        auditLogService.logTransplantCancelled(transplantId, username);
    }

    private void assignHospital(Transplant transplant, String hospitalName) {
        if (hospitalName == null || hospitalName.isBlank() || "Unknown Hospital".equalsIgnoreCase(hospitalName)) {
            transplant.setHospital(null);
            transplant.setHospitalName("Unknown Hospital");
            return;
        }

        Hospital hospital = hospitalRepository.findByName(hospitalName)
                .orElseGet(() -> hospitalRepository.save(new Hospital(hospitalName, null)));

        transplant.setHospital(hospital);
        transplant.setHospitalName(hospitalName);
    }

    private void updateRecipientStatusForOutcome(Transplant transplant) {
        Recipient recipient = transplant.getRecipient();
        if (recipient == null) {
            return;
        }

        switch (transplant.getOutcome()) {
            case PENDING -> recipient.setStatus(RecipientStatus.MATCHED);
            case COMPLETED, SUCCESS -> recipient.setStatus(RecipientStatus.TRANSPLANTED);
            case CANCELLED, FAILED -> recipient.setStatus(RecipientStatus.WAITING);
        }

        recipientRepository.save(recipient);
    }
}