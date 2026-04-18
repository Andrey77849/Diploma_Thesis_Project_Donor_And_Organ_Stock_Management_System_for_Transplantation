package com.mans.organ_donation_system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_username", columnList = "username"),
    @Index(name = "idx_user_locked", columnList = "accountLocked")
})
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String passwordHash; 

    @Column(nullable = false)
    private String role; // "ROLE_ADMIN", "ROLE_DOCTOR"

    @Column(name = "hospital_name")
    private String hospitalName;

    // Account lockout fields
    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts = 0;

    @Column(name = "account_locked", nullable = false)
    private boolean accountLocked = false;

    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    // Константы для политики блокировки
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final long LOCK_DURATION_MINUTES = 30;

    /**
     * Проверяет, истекла ли блокировка аккаунта
     */
    public boolean isLockExpired() {
        if (lockTime == null) {
            return true;
        }
        return LocalDateTime.now().isAfter(lockTime.plusMinutes(LOCK_DURATION_MINUTES));
    }

    /**
     * Увеличивает счетчик неудачных попыток входа
     */
    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
            this.accountLocked = true;
            this.lockTime = LocalDateTime.now();
        }
    }

    /**
     * Сбрасывает счетчик при успешном входе
     */
    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
        this.accountLocked = false;
        this.lockTime = null;
        this.lastLogin = LocalDateTime.now();
    }
}
