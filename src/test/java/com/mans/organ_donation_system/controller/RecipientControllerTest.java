package com.mans.organ_donation_system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.model.enums.OrganType;
import com.mans.organ_donation_system.model.enums.UrgencyLevel;
import com.mans.organ_donation_system.repository.RecipientRepository;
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
 * Интеграционные тесты для RecipientController
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RecipientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RecipientRepository recipientRepository;

    private Recipient testRecipient;

    @BeforeEach
    void setUp() {
        recipientRepository.deleteAll();
        
        testRecipient = new Recipient();
        testRecipient.setFullName("Петр Петров");
        testRecipient.setNeededOrgan(OrganType.KIDNEY);
        testRecipient.setBloodType("O+");
        testRecipient.setUrgencyLevel(UrgencyLevel.HIGH);
    }

    @Test
    @DisplayName("GET /api/v1/recipients - должен вернуть список реципиентов")
    @WithMockUser(roles = "DOCTOR")
    void getAllRecipients_ReturnsOk() throws Exception {
        // Given
        recipientRepository.save(testRecipient);

        // When & Then
        mockMvc.perform(get("/api/v1/recipients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fullName", is("Петр Петров")))
                .andExpect(jsonPath("$[0].bloodType", is("O+")));
    }

    @Test
    @DisplayName("POST /api/v1/recipients - должен создать реципиента")
    @WithMockUser(roles = "ADMIN")
    void createRecipient_WithAdminRole_ReturnsCreated() throws Exception {
        mockMvc.perform(post("/api/v1/recipients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testRecipient)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("Петр Петров")))
                .andExpect(jsonPath("$.urgencyLevel", is("HIGH")));
    }

    @Test
    @DisplayName("GET /api/v1/recipients - ADMIN тоже имеет доступ")
    @WithMockUser(roles = "ADMIN")
    void getAllRecipients_WithAdminRole_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/recipients"))
                .andExpect(status().isOk());
    }
}
