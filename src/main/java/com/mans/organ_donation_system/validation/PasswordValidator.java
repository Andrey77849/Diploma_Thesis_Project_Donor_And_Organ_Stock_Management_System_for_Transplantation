package com.mans.organ_donation_system.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Валидатор паролей с проверкой сложности
 * 
 * Требования:
 * - Минимум 8 символов
 * - Минимум 1 заглавная буква
 * - Минимум 1 строчная буква
 * - Минимум 1 цифра
 * - Минимум 1 специальный символ
 */
public class PasswordValidator {

    private static final int MIN_LENGTH = 8;
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    /**
     * Проверяет пароль и возвращает список ошибок
     * @param password пароль для проверки
     * @return список ошибок (пустой если пароль валидный)
     */
    public static List<String> validate(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.isEmpty()) {
            errors.add("Пароль не может быть пустым");
            return errors;
        }

        if (password.length() < MIN_LENGTH) {
            errors.add(String.format("Пароль должен содержать минимум %d символов", MIN_LENGTH));
        }

        if (!UPPERCASE_PATTERN.matcher(password).find()) {
            errors.add("Пароль должен содержать минимум 1 заглавную букву");
        }

        if (!LOWERCASE_PATTERN.matcher(password).find()) {
            errors.add("Пароль должен содержать минимум 1 строчную букву");
        }

        if (!DIGIT_PATTERN.matcher(password).find()) {
            errors.add("Пароль должен содержать минимум 1 цифру");
        }

        if (!SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            errors.add("Пароль должен содержать минимум 1 специальный символ (!@#$%^&*...)");
        }

        return errors;
    }

    /**
     * Проверяет, является ли пароль валидным
     * @param password пароль для проверки
     * @return true если пароль соответствует всем требованиям
     */
    public static boolean isValid(String password) {
        return validate(password).isEmpty();
    }

    /**
     * Возвращает строку с требованиями к паролю для отображения пользователю
     */
    public static String getRequirements() {
        return String.format(
            "Требования к паролю: минимум %d символов, " +
            "1 заглавная буква, 1 строчная буква, " +
            "1 цифра, 1 специальный символ",
            MIN_LENGTH
        );
    }
}
