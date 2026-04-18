package com.mans.organ_donation_system.controller;

import com.mans.organ_donation_system.model.Organ;
import com.mans.organ_donation_system.service.AuditLogService;
import com.mans.organ_donation_system.service.OrganService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organs")
public class OrganController {

    private final OrganService organService;
    private final AuditLogService auditLogService;

    public OrganController(OrganService organService, AuditLogService auditLogService) {
        this.organService = organService;
        this.auditLogService = auditLogService;
    }

    // 1. Добавить орган конкретному донору
    // URL: POST http://localhost:8080/api/organs/donor/{donorId}
    // Пример: /api/organs/donor/1 (где 1 - это ID существующего донора)
    @PostMapping("/donor/{donorId}")
    public ResponseEntity<Organ> addOrganToDonor(
            @PathVariable Long donorId,
            @Valid @RequestBody Organ organ) {
        
        Organ savedOrgan = organService.addOrganToDonor(donorId, organ);
        
        // Логирование действия
        auditLogService.logOrganAdded(savedOrgan.getId(), savedOrgan.getOrganType().getName(), 
                donorId, getCurrentUsername());
        
        return ResponseEntity.ok(savedOrgan);
    }

    /**
     * Получить имя текущего пользователя из SecurityContext
     */
    private String getCurrentUsername() {
        return com.mans.organ_donation_system.util.SecurityUtils.getCurrentUsername();
    }

    // 2. Получить список только ДОСТУПНЫХ органов
    // URL: GET http://localhost:8080/api/organs/available
    @GetMapping("/available")
    public List<Organ> getAvailableOrgans() {
        return organService.getAvailableOrgans();
    }
}
