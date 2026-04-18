package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    // Найти последние действия, сортируя по дате (для админки)
    List<AuditLog> findAllByOrderByTimestampDesc();
    
    // Найти логи конкретного пользователя, сортируя по дате
    List<AuditLog> findByUsernameOrderByTimestampDesc(String username);
    
    // Найти логи по типу действия
    List<AuditLog> findByActionOrderByTimestampDesc(String action);
}
