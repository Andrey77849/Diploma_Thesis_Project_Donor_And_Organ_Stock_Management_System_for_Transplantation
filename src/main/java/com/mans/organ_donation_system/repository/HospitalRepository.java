package com.mans.organ_donation_system.repository;

import com.mans.organ_donation_system.model.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    
    Optional<Hospital> findByName(String name);
    
    List<Hospital> findByCity(String city);
    
    List<Hospital> findByTransplantLicenseTrue();
    
    boolean existsByName(String name);
}
