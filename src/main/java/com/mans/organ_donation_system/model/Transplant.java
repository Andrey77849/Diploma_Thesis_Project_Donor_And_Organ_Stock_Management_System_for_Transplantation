package com.mans.organ_donation_system.model;

import com.mans.organ_donation_system.model.enums.TransplantOutcome;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "transplants", indexes = {
    @Index(name = "idx_transplant_outcome", columnList = "outcome"),
    @Index(name = "idx_transplant_date", columnList = "transplantDate"),
    @Index(name = "idx_transplant_recipient", columnList = "recipient_id"),
    @Index(name = "idx_transplant_organ", columnList = "organ_id")
})
@Data
public class Transplant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Связь с органом (Один орган - одна операция)
    @OneToOne
    @JoinColumn(name = "organ_id", nullable = false)
    private Organ organ;

    // Связь с реципиентом (один реципиент может иметь историю трансплантаций)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;

    private LocalDate transplantDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransplantOutcome outcome = TransplantOutcome.PENDING;
    
    // Связь с больницей (опционально - для обратной совместимости)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;
    
    // Deprecated: используйте hospital вместо этого поля
    @Column(name = "hospital_name")
    private String hospitalName;

    public Transplant() {
        this.transplantDate = LocalDate.now();
        this.outcome = TransplantOutcome.PENDING;
    }
    
    /**
     * Получить название больницы (из связанной сущности или из строки)
     */
    public String getHospitalDisplayName() {
        if (hospital != null) {
            return hospital.getName();
        }
        return hospitalName != null ? hospitalName : "Unknown Hospital";
    }
}
