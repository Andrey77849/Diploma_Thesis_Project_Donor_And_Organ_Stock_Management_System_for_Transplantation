package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.Organ;
import com.mans.organ_donation_system.model.enums.OrganStatus;
import com.mans.organ_donation_system.model.enums.OrganType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrganRepository extends JpaRepository<Organ, Long> {

    // Найти все органы конкретного типа (например, "Heart"), которые доступны
    List<Organ> findByOrganTypeAndStatus(OrganType organType, OrganStatus status);

    // Найти все доступные органы
    List<Organ> findByStatus(OrganStatus status);

    /**
     * Найти органы, которые еще пригодны для трансплантации
     * (статус "AVAILABLE" и не истек срок годности)
     * Использует нативный SQL для вычисления разницы времени в часах
     */
    @Query(value = "SELECT * FROM organs WHERE status = 'AVAILABLE' AND " +
            "EXTRACT(EPOCH FROM (NOW() - registered_at)) / 3600 < viability_hours",
            nativeQuery = true)
    List<Organ> findActuallyViableOrgans();
}
