package com.mans.organ_donation_system.service;

import com.mans.organ_donation_system.exception.DonorNotFoundException;
import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.repository.DonorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service // Говорит Spring'у, что здесь лежит бизнес-логика
@Transactional // По умолчанию все методы транзакционные
public class DonorService {

    private static final Logger log = LoggerFactory.getLogger(DonorService.class);

    private final DonorRepository donorRepository;

    // Внедряем репозиторий через конструктор (Best Practice)
    public DonorService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    // 1. Регистрация нового донора
    public Donor registerDonor(Donor donor) {
        log.info("Регистрация донора: {} {}", donor.getFirstName(), donor.getLastName());
        return donorRepository.save(donor);
    }

    // 2. Получить список всех доноров (для админа) - без пагинации (для совместимости)
    @Transactional(readOnly = true)
    public List<Donor> getAllDonors() {
        return donorRepository.findAll();
    }

    // 2.1. Получить список всех доноров с пагинацией
    @Transactional(readOnly = true)
    public Page<Donor> getAllDonors(Pageable pageable) {
        log.debug("Получение доноров, страница: {}", pageable.getPageNumber());
        return donorRepository.findAll(pageable);
    }

    // 3. Найти донора по ID
    @Transactional(readOnly = true)
    public Donor getDonorById(Long id) {
        return donorRepository.findById(id)
                .orElseThrow(() -> new DonorNotFoundException(id));
    }

    // 4. Удалить донора (если ошибочно внесли) - Hard delete
    public void deleteDonor(Long id) {
        log.info("Удаление донора с ID: {}", id);
        donorRepository.deleteById(id);
    }

    // 4.1. Soft-delete донора (помечает как удаленного, но сохраняет в БД для аудита)
    public void softDeleteDonor(Long id) {
        Donor donor = getDonorById(id);
        donor.setDeleted(true);
        donor.setDeletedAt(java.time.LocalDateTime.now());
        donorRepository.save(donor);
        log.info("Soft-delete донора с ID: {}", id);
    }

    // 5. Подсчет всех доноров
    @Transactional(readOnly = true)
    public long countAllDonors() {
        return donorRepository.count();
    }
}
