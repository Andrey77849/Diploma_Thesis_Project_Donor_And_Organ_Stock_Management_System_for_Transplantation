package com.mans.organ_donation_system.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Конфигурация OpenAPI (Swagger) документации
 * 
 * Доступ к документации:
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Organ Donation System API")
                        .version("1.0.0")
                        .description("""
                                API для системы учета донорских органов и трансплантаций.
                                
                                ## Основные возможности:
                                - Управление донорами
                                - Управление реципиентами (листом ожидания)
                                - Учет органов
                                - Автоматический матчинг органов с реципиентами
                                - Управление трансплантациями
                                - Аудит всех операций
                                
                                ## Аутентификация:
                                Используйте Basic Auth с учетными данными пользователя.
                                """)
                        .contact(new Contact()
                                .name("MANS Diploma Project")
                                .email("support@organ-donation.local"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Development Server")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Используйте admin/admin123 или doctor/doc123")));
    }
}
