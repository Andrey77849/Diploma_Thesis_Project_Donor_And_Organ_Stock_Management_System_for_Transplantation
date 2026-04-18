package com.mans.organ_donation_system.controller;

import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.service.AuditLogService;
import com.mans.organ_donation_system.service.DonorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController // Говорит Spring'у, что этот класс обрабатывает HTTP-запросы
@RequestMapping("/api/v1/donors") // Базовый URL: все запросы будут начинаться с /api/v1/donors
public class DonorController {

    private final DonorService donorService;
    private final AuditLogService auditLogService;

    public DonorController(DonorService donorService, AuditLogService auditLogService) {
        this.donorService = donorService;
        this.auditLogService = auditLogService;
    }

    // 1. Добавить нового донора
    // Метод: POST
    // URL: http://localhost:8080/api/donors
    @PostMapping
    public ResponseEntity<Donor> createDonor(@RequestBody Donor donor) {
        Donor savedDonor = donorService.registerDonor(donor);
        
        // Логирование действия
        String donorName = savedDonor.getFirstName() + " " + savedDonor.getLastName();
        auditLogService.logDonorCreated(savedDonor.getId(), donorName, getCurrentUsername());
        
        return ResponseEntity.ok(savedDonor);
    }

    // 2. Получить список всех доноров
    // Метод: GET
    // URL: http://localhost:8080/api/donors
    @GetMapping
    public List<Donor> getAllDonors() {
        return donorService.getAllDonors();
    }

    // 3. Получить донора по ID
    // Метод: GET
    // URL: http://localhost:8080/api/donors/1
    @GetMapping("/{id}")
    public ResponseEntity<Donor> getDonorById(@PathVariable Long id) {
        Donor donor = donorService.getDonorById(id);
        return ResponseEntity.ok(donor);
    }

    // 4. Удалить донора
    // Метод: DELETE
    // URL: http://localhost:8080/api/donors/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonor(@PathVariable Long id) {
        // Логирование перед удалением
        auditLogService.logDonorDeleted(id, getCurrentUsername());
        
        donorService.deleteDonor(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Получить имя текущего пользователя из SecurityContext
     */
    private String getCurrentUsername() {
        return com.mans.organ_donation_system.util.SecurityUtils.getCurrentUsername();
    }
}
