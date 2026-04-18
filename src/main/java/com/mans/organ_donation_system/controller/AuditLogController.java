package com.mans.organ_donation_system.controller;

import com.mans.organ_donation_system.model.AuditLog;
import com.mans.organ_donation_system.service.AuditLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Контроллер для просмотра логов аудита
 * Важно для медицинских систем - позволяет отслеживать все действия
 */
@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    /**
     * Получить все логи аудита (отсортированы по дате, новые первыми)
     * URL: GET http://localhost:8080/api/audit-logs
     */
    @GetMapping
    public List<AuditLog> getAllLogs() {
        return auditLogService.getAllLogs();
    }

    /**
     * Получить логи конкретного пользователя
     * URL: GET http://localhost:8080/api/audit-logs/user/{username}
     */
    @GetMapping("/user/{username}")
    public List<AuditLog> getLogsByUser(@PathVariable String username) {
        return auditLogService.getLogsByUser(username);
    }
}
