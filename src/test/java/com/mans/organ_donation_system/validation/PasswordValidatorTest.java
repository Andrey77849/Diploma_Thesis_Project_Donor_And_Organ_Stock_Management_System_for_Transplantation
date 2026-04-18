package com.mans.organ_donation_system.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тесты для PasswordValidator
 */
class PasswordValidatorTest {

    @Test
    @DisplayName("Валидный пароль проходит все проверки")
    void validate_WithStrongPassword_ShouldReturnNoErrors() {
        String strongPassword = "SecurePass123!";
        
        List<String> errors = PasswordValidator.validate(strongPassword);
        
        assertThat(errors).isEmpty();
        assertThat(PasswordValidator.isValid(strongPassword)).isTrue();
    }

    @Test
    @DisplayName("Короткий пароль возвращает ошибку")
    void validate_WithShortPassword_ShouldReturnLengthError() {
        String shortPassword = "Ab1!";
        
        List<String> errors = PasswordValidator.validate(shortPassword);
        
        assertThat(errors).anyMatch(e -> e.contains("минимум"));
    }

    @Test
    @DisplayName("Пароль без заглавных букв возвращает ошибку")
    void validate_WithoutUppercase_ShouldReturnError() {
        String noUppercase = "password123!";
        
        List<String> errors = PasswordValidator.validate(noUppercase);
        
        assertThat(errors).anyMatch(e -> e.contains("заглавную"));
    }

    @Test
    @DisplayName("Пароль без строчных букв возвращает ошибку")
    void validate_WithoutLowercase_ShouldReturnError() {
        String noLowercase = "PASSWORD123!";
        
        List<String> errors = PasswordValidator.validate(noLowercase);
        
        assertThat(errors).anyMatch(e -> e.contains("строчную"));
    }

    @Test
    @DisplayName("Пароль без цифр возвращает ошибку")
    void validate_WithoutDigits_ShouldReturnError() {
        String noDigits = "Password!!!";
        
        List<String> errors = PasswordValidator.validate(noDigits);
        
        assertThat(errors).anyMatch(e -> e.contains("цифру"));
    }

    @Test
    @DisplayName("Пароль без специальных символов возвращает ошибку")
    void validate_WithoutSpecialChars_ShouldReturnError() {
        String noSpecial = "Password123";
        
        List<String> errors = PasswordValidator.validate(noSpecial);
        
        assertThat(errors).anyMatch(e -> e.contains("специальный"));
    }

    @Test
    @DisplayName("Пустой пароль возвращает ошибку")
    void validate_WithEmptyPassword_ShouldReturnError() {
        List<String> errors = PasswordValidator.validate("");
        
        assertThat(errors).anyMatch(e -> e.contains("пустым"));
    }

    @Test
    @DisplayName("Null пароль возвращает ошибку")
    void validate_WithNullPassword_ShouldReturnError() {
        List<String> errors = PasswordValidator.validate(null);
        
        assertThat(errors).isNotEmpty();
    }

    @ParameterizedTest
    @DisplayName("Различные валидные пароли")
    @ValueSource(strings = {
        "MyP@ssw0rd",
        "Str0ng!Pass",
        "C0mplex#Key",
        "Test1234$!"
    })
    void validate_WithVariousValidPasswords_ShouldPass(String password) {
        assertThat(PasswordValidator.isValid(password)).isTrue();
    }
}
