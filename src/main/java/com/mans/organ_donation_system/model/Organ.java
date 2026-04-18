package com.mans.organ_donation_system.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mans.organ_donation_system.model.enums.OrganStatus;
import com.mans.organ_donation_system.model.enums.OrganType;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "organs", indexes = {
    @Index(name = "idx_organ_status", columnList = "status"),
    @Index(name = "idx_organ_type", columnList = "organType"),
    @Index(name = "idx_organ_donor", columnList = "donor_id"),
    @Index(name = "idx_organ_registered", columnList = "registered_at")
})
@Data
public class Organ {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Тип органа обязателен для заполнения")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrganType organType; // HEART, KIDNEY...

    @NotNull(message = "Статус обязателен")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrganStatus status = OrganStatus.AVAILABLE;

    @Positive(message = "Время жизнеспособности должно быть положительным числом")
    private int viabilityHours;

    @JsonIgnore
    @OneToOne(mappedBy = "organ", fetch = FetchType.LAZY)
    private Transplant transplant;

    @Column(name = "registered_at")
    private LocalDateTime registeredAt;

    @ManyToOne
    @JoinColumn(name = "donor_id", nullable = false)
    private Donor donor;
}
