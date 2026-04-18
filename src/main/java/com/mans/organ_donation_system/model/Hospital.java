package com.mans.organ_donation_system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

/**
 * Сущность для хранения информации о больницах
 * Улучшает нормализацию БД - вместо строки hospitalName
 */
@Entity
@Table(name = "hospitals", indexes = {
    @Index(name = "idx_hospital_name", columnList = "name"),
    @Index(name = "idx_hospital_city", columnList = "city")
})
@Data
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название больницы обязательно")
    @Column(nullable = false)
    private String name;

    @Column
    private String city;

    @Column
    private String address;

    @Column
    private String phone;

    @Column
    private String email;

    @Column(name = "transplant_license")
    private boolean transplantLicense = false; // Лицензия на трансплантацию

    @OneToMany(mappedBy = "hospital", fetch = FetchType.LAZY)
    private List<Transplant> transplants;

    public Hospital() {}

    public Hospital(String name, String city) {
        this.name = name;
        this.city = city;
        this.transplantLicense = true;
    }
}
