package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DonorRepository extends JpaRepository<Donor, Long> {
    // Найти всех доноров с определенной группой крови
    List<Donor> findByBloodType(String bloodType);
}
