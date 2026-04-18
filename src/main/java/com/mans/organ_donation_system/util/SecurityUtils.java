package com.mans.organ_donation_system.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Утилитный класс для работы с Spring Security
 * Помогает получить информацию о текущем аутентифицированном пользователе
 */
public class SecurityUtils {

    /**
     * Получить имя текущего аутентифицированного пользователя
     * 
     * @return Имя пользователя или "SYSTEM" если пользователь не аутентифицирован
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() 
                && !authentication.getName().equals("anonymousUser")) {
            return authentication.getName();
        }
        
        return "SYSTEM";
    }

    /**
     * Проверить, аутентифицирован ли пользователь
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null 
                && authentication.isAuthenticated() 
                && !authentication.getName().equals("anonymousUser");
    }

    /**
     * Получить роли текущего пользователя
     */
    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
