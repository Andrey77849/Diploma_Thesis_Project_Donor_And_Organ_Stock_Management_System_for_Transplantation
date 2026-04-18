package com.mans.organ_donation_system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.model.enums.DonorStatus;
import com.mans.organ_donation_system.repository.DonorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты для DonorController
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DonorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DonorRepository donorRepository;

    private Donor testDonor;

    @BeforeEach
    void setUp() {
        donorRepository.deleteAll();
        
        testDonor = new Donor();
        testDonor.setFirstName("Иван");
        testDonor.setLastName("Иванов");
        testDonor.setBloodType("A+");
        testDonor.setAge(35);
        testDonor.setStatus(DonorStatus.ACTIVE);
    }

    @Test
    @DisplayName("GET /api/v1/donors - должен вернуть список доноров (авторизованный пользователь)")
    @WithMockUser(roles = "DOCTOR")
    void getAllDonors_WithAuth_ReturnsOk() throws Exception {
        // Given
        donorRepository.save(testDonor);

        // When & Then
        mockMvc.perform(get("/api/v1/donors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Иван")))
                .andExpect(jsonPath("$[0].bloodType", is("A+")));
    }

    @Test
    @DisplayName("GET /api/v1/donors - должен вернуть 401 без авторизации")
    void getAllDonors_WithoutAuth_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/donors"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/v1/donors - должен создать донора (DOCTOR)")
    @WithMockUser(roles = "DOCTOR")
    void createDonor_WithDoctorRole_ReturnsCreated() throws Exception {
        mockMvc.perform(post("/api/v1/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDonor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Иван")))
                .andExpect(jsonPath("$.lastName", is("Иванов")));
    }

    @Test
    @DisplayName("POST /api/v1/donors - должен вернуть 400 при невалидных данных")
    @WithMockUser(roles = "DOCTOR")
    void createDonor_WithInvalidData_ReturnsBadRequest() throws Exception {
        testDonor.setFirstName(""); // Invalid - пустое имя
        testDonor.setAge(10); // Invalid - меньше 18

        mockMvc.perform(post("/api/v1/donors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testDonor)))
                .andExpect(status().isBadRequest());
    }
}
