package com.mans.organ_donation_system.controller;

import com.mans.organ_donation_system.model.User;
import com.mans.organ_donation_system.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Контроллер для управления пользователями
 * Доступен только для ROLE_ADMIN
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Создать нового пользователя
     * URL: POST http://localhost:8080/api/users
     * Body: { "username": "doctor1", "password": "password123", "role": "ROLE_DOCTOR", "hospitalName": "City Hospital" }
     * Доступ: ROLE_ADMIN
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.createUser(
                request.getUsername(),
                request.getPassword(),
                request.getRole(),
                request.getHospitalName()
        );
        return ResponseEntity.ok(user);
    }

    /**
     * Получить всех пользователей
     * URL: GET http://localhost:8080/api/users
     * Доступ: ROLE_ADMIN
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    /**
     * DTO для создания пользователя
     */
    public static class CreateUserRequest {
        @NotBlank(message = "Имя пользователя обязательно")
        private String username;

        @NotBlank(message = "Пароль обязателен")
        private String password;

        @NotBlank(message = "Роль обязательна")
        private String role; // ROLE_ADMIN или ROLE_DOCTOR

        private String hospitalName;

        // Геттеры и сеттеры
        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getHospitalName() {
            return hospitalName;
        }

        public void setHospitalName(String hospitalName) {
            this.hospitalName = hospitalName;
        }
    }
}
