package com.mans.organ_donation_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Конфигурация безопасности с RBAC (Role-Based Access Control)
 * 
 * ROLE_ADMIN: Доступ к логам аудита и управлению пользователями
 * ROLE_DOCTOR: Доступ к операциям (доноры, органы, трансплантации)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Включает поддержку @PreAuthorize
public class SecurityConfig {

    /**
     * Bean для кодирования паролей (BCrypt)
     * Используется для хэширования паролей при создании пользователей
     * Обязательно для безопасности БД - пароли не хранятся в открытом виде
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Настройка прав доступа и аутентификации
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF: включен для веб-форм, отключен только для REST API
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**") // Отключаем только для REST API (Postman)
            )
            .authorizeHttpRequests(auth -> auth
                // Публичные страницы (логин и Swagger доступны всем)
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/swagger-resources/**").permitAll()
                
                // Только АДМИН видит логи и может управлять пользователями
                .requestMatchers("/api/v1/audit-logs/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/users/**").hasRole("ADMIN")
                
                // Врачи и Админы могут работать с пациентами, донорами, органами и трансплантациями
                .requestMatchers("/api/v1/transplants/**").hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers("/api/v1/donors/**").hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers("/api/v1/recipients/**").hasAnyRole("DOCTOR", "ADMIN")
                .requestMatchers("/api/v1/organs/**").hasAnyRole("DOCTOR", "ADMIN")
                
                // Веб-страницы требуют аутентификации (любая роль)
                .requestMatchers("/", "/organs-view", "/perform-match").hasAnyRole("DOCTOR", "ADMIN")

                // Все остальные запросы требуют аутентификации
                .anyRequest().authenticated()
            )
            // Включаем Basic Auth (удобно для Postman)
            .httpBasic(Customizer.withDefaults())
            // Настройка формы входа с кастомной страницей
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            // Настройка выхода
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }

    /**
     * Связываем AuthenticationManager с нашим UserDetailsService
     * Это позволяет Spring Security использовать нашу базу данных для аутентификации
     */
    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(passwordEncoder);
        authenticationProvider.setUserDetailsService(userDetailsService);

        return new ProviderManager(authenticationProvider);
    }
}
