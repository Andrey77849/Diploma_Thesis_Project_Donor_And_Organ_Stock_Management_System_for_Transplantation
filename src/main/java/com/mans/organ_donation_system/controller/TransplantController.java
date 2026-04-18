package com.mans.organ_donation_system.controller;

import com.mans.organ_donation_system.dto.MatchRequest;
import com.mans.organ_donation_system.model.Transplant;
import com.mans.organ_donation_system.service.AuditLogService;
import com.mans.organ_donation_system.service.TransplantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transplants")
public class TransplantController {

    private final TransplantService transplantService;
    private final AuditLogService auditLogService;

    public TransplantController(TransplantService transplantService, AuditLogService auditLogService) {
        this.transplantService = transplantService;
        this.auditLogService = auditLogService;
    }

    /**
     * Главный эндпоинт: автоматически подобрать реципиента для органа
     * URL: POST http://localhost:8080/api/transplants/match
     * Body: { "organId": 2, "hospitalName": "City Hospital" }
     */
    @PostMapping("/match")
    public ResponseEntity<Transplant> matchOrganToRecipient(@Valid @RequestBody MatchRequest request) {
        Transplant transplant = transplantService.matchOrganToRecipient(
                request.getOrganId(), 
                request.getHospitalName());
        
        // Логирование действия матчинга
        auditLogService.logOrganMatched(transplant.getId(), 
                transplant.getOrgan().getId(), 
                transplant.getOrgan().getOrganType().getName(),
                transplant.getRecipient().getId(),
                transplant.getRecipient().getFullName(),
                getCurrentUsername());
        
        return ResponseEntity.ok(transplant);
    }

    /**
     * Альтернативный эндпоинт: подбор реципиента через PathVariable
     * URL: POST http://localhost:8080/api/transplants/match/{organId}
     * Можно передать hospitalName через query parameter: ?hospitalName=City Hospital
     */
    @PostMapping("/match/{organId}")
    public ResponseEntity<Transplant> matchOrganByPath(@PathVariable Long organId,
                                             @RequestParam(required = false, defaultValue = "Unknown Hospital") String hospitalName) {
        Transplant transplant = transplantService.matchOrganToRecipient(organId, hospitalName);
        
        // Логирование действия матчинга
        auditLogService.logOrganMatched(transplant.getId(), 
                transplant.getOrgan().getId(), 
                transplant.getOrgan().getOrganType().getName(),
                transplant.getRecipient().getId(),
                transplant.getRecipient().getFullName(),
                getCurrentUsername());
        
        return ResponseEntity.ok(transplant);
    }

    /**
     * Получить имя текущего пользователя из SecurityContext
     */
    private String getCurrentUsername() {
        return com.mans.organ_donation_system.util.SecurityUtils.getCurrentUsername();
    }

    /**
     * Получить все трансплантации
     * URL: GET http://localhost:8080/api/transplants
     */
    @GetMapping
    public List<Transplant> getAllTransplants() {
        return transplantService.getAllTransplants();
    }

    /**
     * Получить трансплантации конкретного реципиента
     * URL: GET http://localhost:8080/api/transplants/recipient/{recipientId}
     */
    @GetMapping("/recipient/{recipientId}")
    public List<Transplant> getTransplantsByRecipient(@PathVariable Long recipientId) {
        return transplantService.getTransplantsByRecipient(recipientId);
    }
}
