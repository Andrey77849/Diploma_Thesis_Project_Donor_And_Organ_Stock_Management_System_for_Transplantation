package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.Transplant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransplantRepository extends JpaRepository<Transplant, Long> {
    // Найти все операции конкретного реципиента
    List<Transplant> findByRecipientId(Long recipientId);
}
