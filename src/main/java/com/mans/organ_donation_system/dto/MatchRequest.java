package com.mans.organ_donation_system.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO (Data Transfer Object) для запроса на подбор реципиента для органа
 * Используется вместо Map<String, Object> для типизации данных
 */
public class MatchRequest {

    @NotNull(message = "ID органа обязателен для заполнения")
    @Positive(message = "ID органа должен быть положительным числом")
    private Long organId;

    private String hospitalName;

    // Конструкторы
    public MatchRequest() {
    }

    public MatchRequest(Long organId, String hospitalName) {
        this.organId = organId;
        this.hospitalName = hospitalName;
    }

    // Геттеры и сеттеры
    public Long getOrganId() {
        return organId;
    }

    public void setOrganId(Long organId) {
        this.organId = organId;
    }

    public String getHospitalName() {
        return hospitalName != null ? hospitalName : "Unknown Hospital";
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }
}
