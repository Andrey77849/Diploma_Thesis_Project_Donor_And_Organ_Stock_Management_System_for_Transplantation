package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Сервис для загрузки пользователей из базы данных
 * Интегрирует нашу модель User с Spring Security
 * Включает проверку блокировки аккаунта
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Ищем пользователя в PostgreSQL базе
        com.mans.organ_donation_system.model.User myUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с именем '" + username + "' не найден"));

        // 2. Проверяем, не заблокирован ли аккаунт
        boolean isLocked = myUser.isAccountLocked() && !myUser.isLockExpired();
        
        if (isLocked) {
            log.warn("Попытка входа в заблокированный аккаунт: {}", username);
        }

        // 3. Превращаем его в объект, понятный Spring Security
        // accountLocked и accountExpired используются Spring Security для проверки
        return User.builder()
                .username(myUser.getUsername())
                .password(myUser.getPasswordHash()) // Spring Security сам сверит хэш при аутентификации
                .roles(myUser.getRole().replace("ROLE_", "")) // Spring ожидает роль без префикса "ROLE_"
                .accountLocked(isLocked) // Блокировка аккаунта
                .accountExpired(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}
