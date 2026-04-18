package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.exception.RecipientNotFoundException;
import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.model.enums.BloodType;
import com.mans.organ_donation_system.model.enums.OrganType;
import com.mans.organ_donation_system.model.enums.RecipientStatus;
import com.mans.organ_donation_system.repository.RecipientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RecipientService {

    private static final Logger log = LoggerFactory.getLogger(RecipientService.class);

    private final RecipientRepository recipientRepository;

    public RecipientService(RecipientRepository recipientRepository) {
        this.recipientRepository = recipientRepository;
    }

    // 1. Зарегистрировать пациента в лист ожидания
    public Recipient addRecipient(Recipient recipient) {
        if (recipient.getStatus() == null) {
            recipient.setStatus(RecipientStatus.WAITING);
        }
        log.info("Регистрация реципиента: {}", recipient.getFullName());
        return recipientRepository.save(recipient);
    }

    // 2. Получить весь список ожидания (без пагинации для совместимости)
    @Transactional(readOnly = true)
    public List<Recipient> getAllRecipients() {
        return recipientRepository.findAll();
    }

    // 2.1. Получить весь список ожидания с пагинацией
    @Transactional(readOnly = true)
    public Page<Recipient> getAllRecipients(Pageable pageable) {
        log.debug("Получение реципиентов, страница: {}", pageable.getPageNumber());
        return recipientRepository.findAll(pageable);
    }

    // 3. Найти реципиента по ID
    @Transactional(readOnly = true)
    public Recipient getRecipientById(Long id) {
        return recipientRepository.findById(id)
                .orElseThrow(() -> new RecipientNotFoundException(id));
    }

    // 4. Найти подходящих пациентов для конкретного органа (точное совпадение)
    @Transactional(readOnly = true)
    public List<Recipient> findMatches(OrganType organType, String bloodType) {
        return recipientRepository.findByNeededOrganAndBloodType(organType, bloodType);
    }
    
    // 4.1. Найти подходящих пациентов с учетом совместимости групп крови
    @Transactional(readOnly = true)
    public List<Recipient> findCompatibleMatches(OrganType organType, String donorBloodType) {
        List<String> compatibleRecipientTypes = BloodType.getCompatibleRecipientsFor(donorBloodType);
        return recipientRepository.findByNeededOrganAndBloodTypeIn(organType, compatibleRecipientTypes);
    }
    
    // 5. Удалить из списка (например, после успешной операции или смерти)
    public void removeRecipient(Long id) {
        recipientRepository.deleteById(id);
    }
    
    // 6. Обновить статус реципиента
    public Recipient updateStatus(Long id, RecipientStatus newStatus) {
        Recipient recipient = getRecipientById(id);
        recipient.setStatus(newStatus);
        return recipientRepository.save(recipient);
    }

    // 7. Soft-delete реципиента
    public void softDeleteRecipient(Long id) {
        Recipient recipient = getRecipientById(id);
        recipient.setDeleted(true);
        recipient.setDeletedAt(java.time.LocalDateTime.now());
        recipientRepository.save(recipient);
        log.info("Soft-delete реципиента с ID: {}", id);
    }

    // 8. Подсчет всех реципиентов
    @Transactional(readOnly = true)
    public long countAllRecipients() {
        return recipientRepository.count();
    }
}
