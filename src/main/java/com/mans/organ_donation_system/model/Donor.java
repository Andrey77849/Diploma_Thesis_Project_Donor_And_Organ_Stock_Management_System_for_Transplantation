package com.mans.organ_donation_system.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mans.organ_donation_system.model.enums.DonorStatus;
import jakarta.persistence.CascadeType;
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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "donors", indexes = {
    @Index(name = "idx_donor_blood", columnList = "bloodType"),
    @Index(name = "idx_donor_status", columnList = "status"),
    @Index(name = "idx_donor_name", columnList = "lastName, firstName"),
    @Index(name = "idx_donor_deleted", columnList = "deleted")
})
@Data
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Soft-delete support
    @Column(nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @NotBlank(message = "Имя обязательно для заполнения")
    @Column(nullable = false)
    private String firstName;

    @NotBlank(message = "Фамилия обязательна для заполнения")
    @Column(nullable = false)
    private String lastName;

    @NotBlank(message = "Группа крови обязательна для заполнения")
    @Column(nullable = false, length = 3)
    private String bloodType; // A+, B-, O+

    @Min(value = 18, message = "Возраст должен быть не менее 18 лет")
    @Max(value = 100, message = "Возраст должен быть не более 100 лет")
    private int age;

    @NotNull(message = "Статус обязателен для заполнения")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DonorStatus status = DonorStatus.ACTIVE;

    @JsonIgnore
    @OneToMany(mappedBy = "donor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Organ> organs;
}
