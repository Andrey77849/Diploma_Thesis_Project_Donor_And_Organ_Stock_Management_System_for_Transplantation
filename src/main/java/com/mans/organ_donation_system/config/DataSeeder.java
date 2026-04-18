package com.mans.organ_donation_system.config;

import com.mans.organ_donation_system.model.User;
import com.mans.organ_donation_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Data Seeder - начальная загрузка данных при запуске приложения
 * 
 * Критически важно! После включения безопасности база данных будет пустой,
 * и без начальных пользователей невозможно будет войти в систему.
 * 
 * Этот класс автоматически создает администратора и доктора при первом запуске.
 */
@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Создаем Админа, если его нет
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPasswordHash(passwordEncoder.encode("admin123")); // Хэшируем пароль!
                admin.setRole("ROLE_ADMIN");
                admin.setHospitalName("Central Database HQ");
                userRepository.save(admin);
                log.info("ADMIN user created: admin / admin123");
            } else {
                log.debug("ADMIN user already exists");
            }

            // Создаем Доктора, если его нет
            if (userRepository.findByUsername("doctor").isEmpty()) {
                User doctor = new User();
                doctor.setUsername("doctor");
                doctor.setPasswordHash(passwordEncoder.encode("doc123"));
                doctor.setRole("ROLE_DOCTOR");
                doctor.setHospitalName("City Hospital #1");
                userRepository.save(doctor);
                log.info("DOCTOR user created: doctor / doc123");
            } else {
                log.debug("DOCTOR user already exists");
            }
            
            log.info("Data seeding completed. System is ready for authentication.");
        };
    }
}
