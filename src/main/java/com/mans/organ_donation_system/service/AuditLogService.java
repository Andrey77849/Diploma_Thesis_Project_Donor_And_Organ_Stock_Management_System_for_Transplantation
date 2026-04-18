package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.model.AuditLog;
import com.mans.organ_donation_system.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для логирования действий пользователей
 * Важно для медицинских систем - фиксирует "Кто, когда и что изменил"
 */
@Service
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Создать запись в логе аудита
     * 
     * @param action Действие (например, "CREATE_DONOR", "MATCH_ORGAN")
     * @param details Детали действия (JSON или описание)
     * @param username Имя пользователя (пока заглушка, позже из SecurityContext)
     */
    @Transactional
    public void logAction(String action, String details, String username) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setDetails(details);
        log.setUsername(username != null ? username : "SYSTEM");
        log.setTimestamp(LocalDateTime.now());
        
        auditLogRepository.save(log);
    }

    /**
     * Логирование создания донора
     */
    public void logDonorCreated(Long donorId, String donorName, String username) {
        logAction("CREATE_DONOR", 
                String.format("Создан донор ID: %d, Имя: %s", donorId, donorName),
                username);
    }

    /**
     * Логирование обновления донора
     */
    public void logDonorUpdated(Long donorId, String donorName, String username) {
        logAction("UPDATE_DONOR", 
                String.format("Обновлен донор ID: %d, Имя: %s", donorId, donorName),
                username);
    }

    /**
     * Логирование удаления донора
     */
    public void logDonorDeleted(Long donorId, String username) {
        logAction("DELETE_DONOR", 
                String.format("Удален донор ID: %d", donorId),
                username);
    }

    /**
     * Логирование добавления органа
     */
    public void logOrganAdded(Long organId, String organType, Long donorId, String username) {
        logAction("ADD_ORGAN", 
                String.format("Добавлен орган ID: %d, Тип: %s, Донор ID: %d", organId, organType, donorId),
                username);
    }

    /**
     * Логирование регистрации реципиента
     */
    public void logRecipientRegistered(Long recipientId, String recipientName, String neededOrgan, String username) {
        logAction("REGISTER_RECIPIENT", 
                String.format("Зарегистрирован реципиент ID: %d, Имя: %s, Нужен орган: %s", 
                        recipientId, recipientName, neededOrgan),
                username);
    }

    /**
     * Логирование подбора органа реципиенту (матчинг)
     */
    public void logOrganMatched(Long transplantId, Long organId, String organType, 
                               Long recipientId, String recipientName, String username) {
        logAction("MATCH_ORGAN", 
                String.format("Орган подобран: Трансплантация ID: %d, Орган ID: %d (%s), Реципиент ID: %d (%s)", 
                        transplantId, organId, organType, recipientId, recipientName),
                username);
    }

    /**
     * Логирование создания трансплантации вручную
     */
    public void logTransplantCreated(Long transplantId, Long organId, Long recipientId, String username) {
        logAction("CREATE_TRANSPLANT", 
                String.format("Создана трансплантация ID: %d, Орган ID: %d, Реципиент ID: %d", 
                        transplantId, organId, recipientId),
                username);
    }

    /**
     * Логирование завершения трансплантации
     */
    public void logTransplantCompleted(Long transplantId, String username) {
        logAction("COMPLETE_TRANSPLANT", 
                String.format("Завершена трансплантация ID: %d", transplantId),
                username);
    }

    /**
     * Логирование отмены трансплантации
     */
    public void logTransplantCancelled(Long transplantId, String username) {
        logAction("CANCEL_TRANSPLANT", 
                String.format("Отменена трансплантация ID: %d", transplantId),
                username);
    }

    /**
     * Получить все логи (для админки)
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    /**
     * Получить логи конкретного пользователя
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByUser(String username) {
        return auditLogRepository.findByUsernameOrderByTimestampDesc(username);
    }
}
