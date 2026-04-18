package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.model.enums.OrganType;
import com.mans.organ_donation_system.model.enums.UrgencyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    // Найти реципиентов по нужному органу и группе крови
    List<Recipient> findByNeededOrganAndBloodType(OrganType neededOrgan, String bloodType);
    
    // Найти по уровню срочности (используем enum)
    List<Recipient> findByUrgencyLevel(UrgencyLevel urgencyLevel);
    
    // Найти реципиентов по совместимым группам крови
    List<Recipient> findByNeededOrganAndBloodTypeIn(OrganType neededOrgan, List<String> bloodTypes);
}
