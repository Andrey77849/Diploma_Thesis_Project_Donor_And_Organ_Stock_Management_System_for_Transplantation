package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.exception.UserNotFoundException;
import com.mans.organ_donation_system.exception.WeakPasswordException;
import com.mans.organ_donation_system.model.User;
import com.mans.organ_donation_system.repository.UserRepository;
import com.mans.organ_donation_system.validation.PasswordValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для управления пользователями
 * Обеспечивает создание пользователей с хэшированием паролей
 * и управление блокировкой аккаунтов
 */
@Service
@Transactional
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Создать нового пользователя с хэшированием пароля
     * 
     * @param username Имя пользователя
     * @param plainPassword Пароль в открытом виде (будет захеширован)
     * @param role Роль (ROLE_ADMIN или ROLE_DOCTOR)
     * @param hospitalName Название больницы (опционально)
     * @return Созданный пользователь
     * @throws WeakPasswordException если пароль не соответствует требованиям
     */
    public User createUser(String username, String plainPassword, String role, String hospitalName) {
        // Проверка, не существует ли уже пользователь с таким именем
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Пользователь с именем '" + username + "' уже существует");
        }

        // Валидация пароля
        List<String> passwordErrors = PasswordValidator.validate(plainPassword);
        if (!passwordErrors.isEmpty()) {
            throw new WeakPasswordException(passwordErrors);
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(plainPassword)); // Хэшируем пароль
        user.setRole(role.startsWith("ROLE_") ? role : "ROLE_" + role); // Убеждаемся, что есть префикс
        user.setHospitalName(hospitalName);

        log.info("Создан новый пользователь: {} с ролью {}", username, user.getRole());
        return userRepository.save(user);
    }

    /**
     * Создать пользователя без проверки сложности пароля (для тестов и DataSeeder)
     */
    public User createUserWithoutValidation(String username, String plainPassword, String role, String hospitalName) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Пользователь с именем '" + username + "' уже существует");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(plainPassword));
        user.setRole(role.startsWith("ROLE_") ? role : "ROLE_" + role);
        user.setHospitalName(hospitalName);

        return userRepository.save(user);
    }

    /**
     * Получить всех пользователей
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Найти пользователя по имени
     */
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    /**
     * Обработка неудачной попытки входа
     */
    public void handleFailedLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.incrementFailedAttempts();
            userRepository.save(user);
            
            if (user.isAccountLocked()) {
                log.warn("Аккаунт {} заблокирован после {} неудачных попыток входа", 
                        username, User.MAX_FAILED_ATTEMPTS);
            }
        });
    }

    /**
     * Обработка успешного входа
     */
    public void handleSuccessfulLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.resetFailedAttempts();
            userRepository.save(user);
            log.info("Успешный вход пользователя: {}", username);
        });
    }

    /**
     * Разблокировать аккаунт вручную (для админа)
     */
    public void unlockAccount(String username) {
        User user = findByUsername(username);
        user.resetFailedAttempts();
        userRepository.save(user);
        log.info("Аккаунт {} разблокирован администратором", username);
    }

    /**
     * Проверить, заблокирован ли аккаунт
     */
    @Transactional(readOnly = true)
    public boolean isAccountLocked(String username) {
        return userRepository.findByUsername(username)
                .map(user -> user.isAccountLocked() && !user.isLockExpired())
                .orElse(false);
    }
}
