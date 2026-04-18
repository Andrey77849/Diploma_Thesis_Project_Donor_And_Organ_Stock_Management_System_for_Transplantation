package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.exception.DonorNotFoundException;
import com.mans.organ_donation_system.exception.OrganNotFoundException;
import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.model.Organ;
import com.mans.organ_donation_system.model.enums.OrganStatus;
import com.mans.organ_donation_system.model.enums.OrganType;
import com.mans.organ_donation_system.repository.DonorRepository;
import com.mans.organ_donation_system.repository.OrganRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class OrganService {

    private static final Logger log = LoggerFactory.getLogger(OrganService.class);

    private final OrganRepository organRepository;
    private final DonorRepository donorRepository;

    public OrganService(OrganRepository organRepository, DonorRepository donorRepository) {
        this.organRepository = organRepository;
        this.donorRepository = donorRepository;
    }

    // Логика: Добавляем орган конкретному донору
    public Organ addOrganToDonor(Long donorId, Organ organ) {
        // 1. Сначала ищем донора
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new DonorNotFoundException(donorId));

        // 2. Привязываем орган к донору
        organ.setDonor(donor);

        // 3. Устанавливаем статус и время регистрации
        organ.setStatus(OrganStatus.AVAILABLE); // По умолчанию доступен
        organ.setRegisteredAt(LocalDateTime.now()); // Текущее время

        // 4. Установка времени жизнеспособности органа
        // Если не указано или <= 0, устанавливаем дефолт в зависимости от типа органа
        if (organ.getViabilityHours() <= 0) {
            int defaultHours = getDefaultViabilityHours(organ.getOrganType());
            organ.setViabilityHours(defaultHours);
        }
        
        // Проверка на разумный максимум (безопасность данных)
        if (organ.getViabilityHours() > 72) {
            throw new IllegalArgumentException(
                "Время жизнеспособности органа не может превышать 72 часа. Указано: " + 
                organ.getViabilityHours() + " часов");
        }

        return organRepository.save(organ);
    }

    // Получить только доступные органы
    @Transactional(readOnly = true)
    public List<Organ> getAvailableOrgans() {
        return organRepository.findByStatus(OrganStatus.AVAILABLE);
    }

    /**
     * Получить все органы (без пагинации для совместимости)
     */
    @Transactional(readOnly = true)
    public List<Organ> getAllOrgans() {
        return organRepository.findAll();
    }

    /**
     * Получить все органы с пагинацией
     */
    @Transactional(readOnly = true)
    public Page<Organ> getAllOrgans(Pageable pageable) {
        log.debug("Получение органов, страница: {}", pageable.getPageNumber());
        return organRepository.findAll(pageable);
    }

    /**
     * Получить орган по ID
     */
    @Transactional(readOnly = true)
    public Organ getOrganById(Long id) {
        return organRepository.findById(id)
                .orElseThrow(() -> new OrganNotFoundException(id));
    }

    /**
     * Обновить орган
     */
    public Organ updateOrgan(Organ organ) {
        Organ existingOrgan = getOrganById(organ.getId());
        
        // Обновляем поля
        existingOrgan.setOrganType(organ.getOrganType());
        existingOrgan.setStatus(organ.getStatus());
        existingOrgan.setViabilityHours(organ.getViabilityHours());
        
        // Проверка на разумный максимум
        if (existingOrgan.getViabilityHours() > 72) {
            throw new IllegalArgumentException(
                "Время жизнеспособности органа не может превышать 72 часа. Указано: " + 
                existingOrgan.getViabilityHours() + " часов");
        }
        
        return organRepository.save(existingOrgan);
    }

    /**
     * Удалить орган
     */
    public void deleteOrgan(Long id) {
        Organ organ = getOrganById(id);
        
        // Проверяем, не используется ли орган в трансплантации
        if (organ.getTransplant() != null) {
            throw new IllegalStateException(
                "Нельзя удалить орган, который уже используется в трансплантации. " +
                "Сначала отмените трансплантацию.");
        }
        
        organRepository.deleteById(id);
    }

    /**
     * Получить дефолтное время жизнеспособности для типа органа
     * Основано на медицинских стандартах трансплантологии
     */
    private int getDefaultViabilityHours(OrganType organType) {
        if (organType == null) {
            return 24; // Общий дефолт
        }
        return organType.getDefaultViabilityHours();
    }

    /**
     * Подсчет органов по статусу
     */
    @Transactional(readOnly = true)
    public long countByStatus(OrganStatus status) {
        return organRepository.findByStatus(status).size();
    }

    /**
     * Получить органы по статусу
     */
    @Transactional(readOnly = true)
    public List<Organ> getOrgansByStatus(OrganStatus status) {
        return organRepository.findByStatus(status);
    }
}
