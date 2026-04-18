package com.mans.organ_donation_system.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mans.organ_donation_system.model.enums.OrganType;
import com.mans.organ_donation_system.model.enums.RecipientStatus;
import com.mans.organ_donation_system.model.enums.UrgencyLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "recipients", indexes = {
    @Index(name = "idx_recipient_blood", columnList = "bloodType"),
    @Index(name = "idx_recipient_organ", columnList = "neededOrgan"),
    @Index(name = "idx_recipient_urgency", columnList = "urgencyLevel"),
    @Index(name = "idx_recipient_status", columnList = "status"),
    @Index(name = "idx_recipient_registration", columnList = "registrationDate"),
    @Index(name = "idx_recipient_deleted", columnList = "deleted")
})
@Data // Lombok сгенерирует геттеры и сеттеры
public class Recipient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Soft-delete support
    @Column(nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @NotBlank(message = "ФИО обязательно для заполнения")
    @Column(nullable = false)
    private String fullName;

    @NotNull(message = "Тип нужного органа обязателен для заполнения")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrganType neededOrgan; // HEART, KIDNEY...

    @NotBlank(message = "Группа крови обязательна для заполнения")
    @Column(nullable = false)
    private String bloodType; // Например: "A+", "O-"

    @NotNull(message = "Уровень срочности обязателен для заполнения")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UrgencyLevel urgencyLevel = UrgencyLevel.LOW;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecipientStatus status = RecipientStatus.WAITING;

    private LocalDate registrationDate; // Дата постановки в очередь

    @JsonIgnore
    @OneToMany(mappedBy = "recipient", fetch = FetchType.LAZY)
    private List<Transplant> transplants;

    // Конструктор по умолчанию нужен для JPA
    public Recipient() {
        this.registrationDate = LocalDate.now();
        this.urgencyLevel = UrgencyLevel.LOW;
        this.status = RecipientStatus.WAITING;
    }
}
