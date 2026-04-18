package com.mans.organ_donation_system.controller;

import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.service.AuditLogService;
import com.mans.organ_donation_system.service.RecipientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recipients")
public class RecipientController {

    private final RecipientService recipientService;
    private final AuditLogService auditLogService;

    public RecipientController(RecipientService recipientService, AuditLogService auditLogService) {
        this.recipientService = recipientService;
        this.auditLogService = auditLogService;
    }

    // 1. Добавить пациента (Регистрация в очереди)
    // URL: POST http://localhost:8080/api/recipients
    @PostMapping
    public ResponseEntity<Recipient> registerRecipient(@RequestBody Recipient recipient) {
        Recipient savedRecipient = recipientService.addRecipient(recipient);
        
        // Логирование действия
        auditLogService.logRecipientRegistered(savedRecipient.getId(), 
                savedRecipient.getFullName(), savedRecipient.getNeededOrgan().getName(), getCurrentUsername());
        
        return ResponseEntity.ok(savedRecipient);
    }

    /**
     * Получить имя текущего пользователя из SecurityContext
     */
    private String getCurrentUsername() {
        return com.mans.organ_donation_system.util.SecurityUtils.getCurrentUsername();
    }

    // 2. Посмотреть весь лист ожидания
    // URL: GET http://localhost:8080/api/recipients
    @GetMapping
    public List<Recipient> getAllRecipients() {
        return recipientService.getAllRecipients();
    }
}
