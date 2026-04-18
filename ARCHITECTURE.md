# Архитектура системы донорства органов (Organ Donation System)

## Технологический стек

### Backend
- **Java 17+** - Основной язык программирования
- **Spring Boot 3.x** - Фреймворк для создания приложения
- **Spring Data JPA** - Работа с базой данных через ORM
- **Spring Security** - Аутентификация и авторизация (RBAC, CSRF, Lockout)
- **Hibernate** - ORM для работы с PostgreSQL
- **PostgreSQL** - Реляционная база данных
- **Flyway** - Миграции базы данных
- **Bucket4j** - Rate Limiting для REST API
- **SpringDoc OpenAPI** - Документация API (Swagger UI)
- **spring-dotenv** - Загрузка переменных из `.env`
- **Maven** - Управление зависимостями и сборка проекта

### Frontend
- **Thymeleaf** - Шаблонизатор для серверного рендеринга
- **Bootstrap 5** - CSS фреймворк для UI
- **Bootstrap Icons** - Иконки
- **JavaScript** - Клиентская логика

### Инструменты разработки
- **Lombok** - Автогенерация геттеров/сеттеров
- **Jakarta Validation** - Валидация данных
- **Jackson** - JSON сериализация/десериализация
- **H2** - In-memory база для тестов
- **JUnit 5 / Mockito** - Тестирование

---

## Архитектура приложения

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENT LAYER                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐         │
│  │   Browser    │  │   Postman    │  │  Swagger UI  │         │
│  │  (Thymeleaf) │  │   (REST API) │  │  (OpenAPI)   │         │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘         │
└─────────┼──────────────────┼──────────────────┼─────────────────┘
          │                  │                  │
          │ HTTP/HTTPS        │                  │
          │                  │                  │
┌─────────▼──────────────────▼──────────────────▼─────────────────┐
│                    PRESENTATION LAYER                            │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              ViewController (MVC)                         │  │
│  │  • Dashboard (/), Login (/login)                         │  │
│  │  • Donors CRUD (/donors, /donor/add, /donor/edit/{id})   │  │
│  │  • Recipients CRUD (/recipients, /recipient/add, ...)    │  │
│  │  • Organs CRUD (/organs, /organ/edit/{id})               │  │
│  │  • Transplants (/transplants, /transplant/edit/{id})     │  │
│  │  • Auto Match (/perform-match)                           │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         REST Controllers (API v1)                         │  │
│  │  • DonorController (/api/v1/donors)                      │  │
│  │  • RecipientController (/api/v1/recipients)              │  │
│  │  • OrganController (/api/v1/organs)                      │  │
│  │  • TransplantController (/api/v1/transplants)             │  │
│  │  • UserController (/api/v1/users) - ADMIN only           │  │
│  │  • AuditLogController (/api/v1/audit-logs) - ADMIN only  │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                        SECURITY LAYER                            │
│  Spring Security (RBAC) | CSRF | Rate Limiting | Account Lockout │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────▼───────────────────────────────────┐
│                      BUSINESS LOGIC LAYER                       │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    Services                               │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  DonorService                                       │  │  │
│  │  │  • registerDonor(), getAllDonors(Pageable)          │  │  │
│  │  │  • softDeleteDonor(), deleteDonor()                 │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  RecipientService                                   │  │  │
│  │  │  • addRecipient(), findCompatibleMatches()          │  │  │
│  │  │  • softDeleteRecipient(), updateStatus()            │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  OrganService                                      │  │  │
│  │  │  • addOrganToDonor(), updateOrgan()                │  │  │
│  │  │  • getAllOrgans(Pageable)                          │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  TransplantService (CORE LOGIC)                    │  │  │
│  │  │  • matchOrganToRecipient()                         │  │  │
│  │  │  • completeTransplant(), cancelTransplant()        │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  UserService                                       │  │  │
│  │  │  • createUser() + PasswordValidator                │  │  │
│  │  │  • lockout handling (failed attempts)              │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  AuditLogService                                    │  │  │
│  │  │  • logAction(), findByUsername()                   │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  CustomUserDetailsService                          │  │  │
│  │  │  • loadUserByUsername() + lock check               │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │
┌─────────────────────────────▼───────────────────────────────────┐
│                       DATA ACCESS LAYER                          │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    Repositories (Spring Data JPA)         │  │
│  │  • UserRepository                                         │  │
│  │  • DonorRepository                                        │  │
│  │  • OrganRepository                                        │  │
│  │  • RecipientRepository                                    │  │
│  │  • TransplantRepository                                   │  │
│  │  • AuditLogRepository                                     │  │
│  │  • HospitalRepository                                     │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │
┌─────────────────────────────▼───────────────────────────────────┐
│                        DATABASE LAYER                            │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │         PostgreSQL Database + Flyway Migrations          │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                    CROSS-CUTTING CONCERNS                       │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  SecurityConfig                                          │  │
│  │  • RBAC + CSRF + Form Login + Basic Auth                │  │
│  │  • Account Lockout (User model + UserDetails)           │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  RateLimitingFilter (Bucket4j)                          │  │
│  │  • /api/**: 100 requests/min per IP                     │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  OpenApiConfig (Swagger)                                │  │
│  │  • /swagger-ui.html, /v3/api-docs                       │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  GlobalExceptionHandler                                 │  │
│  │  • Validation → 400, NotFound → 404                     │  │
│  │  • Conflict → 409, Locked → 423, Gone → 410             │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  PasswordValidator                                      │  │
│  │  • 8+ chars, upper/lower/digit/symbol                   │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  DataSeeder (CommandLineRunner)                         │  │
│  │  • Создание начальных пользователей (admin, doctor)     │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  SecurityUtils                                           │  │
│  │  • getCurrentUsername(), hasRole(), isAuthenticated()    │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### Архитектурная схема (Mermaid)

```mermaid
flowchart TB
  subgraph Client["Client Layer"]
    Browser["Browser (Thymeleaf)"]
    Postman["REST Client (Postman)"]
    Swagger["Swagger UI (OpenAPI)"]
  end

  subgraph Web["Presentation Layer"]
    MVC["ViewController (MVC)"]
    REST["REST Controllers /api/v1/*"]
  end

  subgraph Security["Security Layer"]
    Sec["Spring Security (RBAC)"]
    CSRF["CSRF Protection"]
    Rate["Rate Limiting (Bucket4j)"]
    Lockout["Account Lockout"]
  end

  subgraph Service["Business Logic Layer"]
    DS["DonorService"]
    RS["RecipientService"]
    OS["OrganService"]
    TS["TransplantService"]
    US["UserService"]
    ALS["AuditLogService"]
  end

  subgraph Data["Data Access Layer"]
    Repos["JPA Repositories"]
  end

  subgraph DB["Database Layer"]
    DBMain["PostgreSQL"]
    Flyway["Flyway Migrations"]
  end

  Browser --> MVC
  Postman --> REST
  Swagger --> REST

  MVC --> Sec
  REST --> Sec
  Sec --> CSRF
  Sec --> Rate
  Sec --> Lockout

  MVC --> DS
  MVC --> RS
  MVC --> OS
  MVC --> TS
  MVC --> ALS
  REST --> DS
  REST --> RS
  REST --> OS
  REST --> TS
  REST --> US
  REST --> ALS

  DS --> Repos
  RS --> Repos
  OS --> Repos
  TS --> Repos
  US --> Repos
  ALS --> Repos

  Repos --> DBMain
  Flyway --> DBMain
```

### Дополнительные диаграммы (Mermaid)

**Class Diagram** (см. `architecture-classes.mmd`)

```mermaid
classDiagram
  direction TB

  class Donor {
    +Long id
    +String firstName
    +String lastName
    +String bloodType
    +int age
    +DonorStatus status
    +boolean deleted
    +LocalDateTime deletedAt
  }

  class Organ {
    +Long id
    +OrganType organType
    +OrganStatus status
    +int viabilityHours
    +LocalDateTime registeredAt
  }

  class Recipient {
    +Long id
    +String fullName
    +OrganType neededOrgan
    +String bloodType
    +UrgencyLevel urgencyLevel
    +RecipientStatus status
    +LocalDate registrationDate
    +boolean deleted
    +LocalDateTime deletedAt
  }

  class Transplant {
    +Long id
    +LocalDate transplantDate
    +TransplantOutcome outcome
    +String hospitalName
  }

  class Hospital {
    +Long id
    +String name
    +String city
    +String address
    +String phone
    +String email
    +boolean transplantLicense
  }

  class User {
    +Long id
    +String username
    +String passwordHash
    +String role
    +String hospitalName
    +int failedLoginAttempts
    +boolean accountLocked
    +LocalDateTime lockTime
    +LocalDateTime lastLogin
  }

  class AuditLog {
    +Long id
    +String action
    +String details
    +String username
    +LocalDateTime timestamp
  }

  class OrganStatus {
    <<enumeration>>
    AVAILABLE
    RESERVED
    TRANSPLANTED
    EXPIRED
  }

  class DonorStatus {
    <<enumeration>>
    ACTIVE
    PROCESSED
    INACTIVE
  }

  class RecipientStatus {
    <<enumeration>>
    WAITING
    MATCHED
    TRANSPLANTED
    REMOVED
    DECEASED
  }

  class UrgencyLevel {
    <<enumeration>>
    CRITICAL
    HIGH
    LOW
  }

  class TransplantOutcome {
    <<enumeration>>
    PENDING
    COMPLETED
    SUCCESS
    FAILED
    CANCELLED
  }

  class OrganType {
    <<enumeration>>
    HEART
    LUNG
    LIVER
    KIDNEY
    PANCREAS
    INTESTINE
    CORNEA
  }

  class BloodType {
    <<enumeration>>
    O_NEGATIVE
    O_POSITIVE
    A_NEGATIVE
    A_POSITIVE
    B_NEGATIVE
    B_POSITIVE
    AB_NEGATIVE
    AB_POSITIVE
  }

  Donor "1" --> "*" Organ : donates
  Organ "1" --> "0..1" Transplant : usedIn
  Recipient "1" --> "*" Transplant : history
  Hospital "1" --> "*" Transplant : performs

  Donor --> DonorStatus
  Organ --> OrganStatus
  Organ --> OrganType
  Recipient --> RecipientStatus
  Recipient --> UrgencyLevel
  Recipient --> OrganType
  Transplant --> TransplantOutcome

  AuditLog ..> User : performedBy(username)
```

**DB Architecture** (см. `architecture-db.mmd`)

```mermaid
flowchart TB
  subgraph App["Application Layer"]
    JPA["Spring Data JPA / Hibernate"]
    Flyway["Flyway Migrations"]
  end

  subgraph DB["Database Layer"]
    PG["PostgreSQL"]
    Schema["Schema: users, donors, organs, recipients, transplants, hospitals, audit_logs"]
  end

  subgraph Test["Test Environment"]
    H2["H2 In-memory DB"]
  end

  JPA --> PG
  Flyway --> PG
  PG --> Schema
  JPA -. test .-> H2
```

**DB Tables & Connections** (см. `architecture-db-tables.mmd`)

```mermaid
erDiagram
  USERS {
    BIGINT id PK
    VARCHAR username
    VARCHAR password_hash
    VARCHAR role
    VARCHAR hospital_name
    INT failed_login_attempts
    BOOLEAN account_locked
    DATETIME lock_time
    DATETIME last_login
  }

  DONORS {
    BIGINT id PK
    VARCHAR first_name
    VARCHAR last_name
    VARCHAR blood_type
    INT age
    VARCHAR status
    BOOLEAN deleted
    DATETIME deleted_at
  }

  ORGANS {
    BIGINT id PK
    BIGINT donor_id FK
    VARCHAR organ_type
    VARCHAR status
    INT viability_hours
    DATETIME registered_at
  }

  RECIPIENTS {
    BIGINT id PK
    VARCHAR full_name
    VARCHAR needed_organ
    VARCHAR blood_type
    VARCHAR urgency_level
    VARCHAR status
    DATE registration_date
    BOOLEAN deleted
    DATETIME deleted_at
  }

  TRANSPLANTS {
    BIGINT id PK
    BIGINT organ_id FK
    BIGINT recipient_id FK
    BIGINT hospital_id FK
    DATE transplant_date
    VARCHAR outcome
    VARCHAR hospital_name
  }

  HOSPITALS {
    BIGINT id PK
    VARCHAR name
    VARCHAR city
    VARCHAR address
    VARCHAR phone
    VARCHAR email
    BOOLEAN transplant_license
  }

  AUDIT_LOGS {
    BIGINT id PK
    VARCHAR username
    VARCHAR action
    TEXT details
    DATETIME timestamp
  }

  DONORS ||--o{ ORGANS : donates
  ORGANS ||--o| TRANSPLANTS : used_in
  RECIPIENTS ||--o{ TRANSPLANTS : receives
  HOSPITALS ||--o{ TRANSPLANTS : performs
```

---

## Структура пакетов

```
com.mans.organ_donation_system
├── OrganDonationSystemApplication.java (Main class)
│
├── config/
│   ├── SecurityConfig.java          # Конфигурация безопасности
│   └── DataSeeder.java              # Начальные данные
│
├── controller/
│   ├── ViewController.java          # MVC контроллер (Thymeleaf)
│   ├── DonorController.java         # REST API для доноров
│   ├── RecipientController.java     # REST API для реципиентов
│   ├── OrganController.java        # REST API для органов
│   ├── TransplantController.java    # REST API для трансплантаций
│   ├── UserController.java          # REST API для пользователей (ADMIN)
│   └── AuditLogController.java      # REST API для логов (ADMIN)
│
├── model/ (или entity/)
│   ├── User.java                    # Пользователь системы
│   ├── Donor.java                   # Донор
│   ├── Organ.java                   # Орган
│   ├── Recipient.java               # Реципиент
│   ├── Transplant.java              # Трансплантация
│   ├── AuditLog.java                # Лог аудита
│   ├── Hospital.java                # NEW: Больница (нормализация БД)
│   └── enums/                       # Перечисления (Type-safe статусы)
│       ├── OrganStatus.java         # AVAILABLE, RESERVED, TRANSPLANTED, EXPIRED
│       ├── DonorStatus.java         # ACTIVE, PROCESSED, INACTIVE
│       ├── TransplantOutcome.java   # PENDING, COMPLETED, SUCCESS, FAILED, CANCELLED
│       ├── UrgencyLevel.java        # CRITICAL, HIGH, LOW (с priority для сортировки)
│       ├── RecipientStatus.java     # NEW: WAITING, MATCHED, TRANSPLANTED, REMOVED
│       ├── OrganType.java           # NEW: HEART, KIDNEY... (с viabilityHours)
│       └── BloodType.java           # NEW: Матрица совместимости групп крови
│
├── repository/
│   ├── UserRepository.java
│   ├── DonorRepository.java
│   ├── OrganRepository.java
│   ├── RecipientRepository.java
│   ├── TransplantRepository.java
│   ├── HospitalRepository.java      # NEW
│   └── AuditLogRepository.java
│
├── service/
│   ├── DonorService.java
│   ├── RecipientService.java
│   ├── OrganService.java
│   ├── TransplantService.java       # Ключевая бизнес-логика
│   ├── UserService.java
│   ├── AuditLogService.java
│   └── CustomUserDetailsService.java # Интеграция с Spring Security
│
├── dto/
│   └── MatchRequest.java            # DTO для запроса матчинга
│
├── exception/
│   ├── GlobalExceptionHandler.java   # Централизованная обработка ошибок
│   └── ResourceNotFoundException.java
│
└── util/
    └── SecurityUtils.java           # Утилиты для работы с Security
```

---

## Схема базы данных (ER-диаграмма)

```
┌─────────────┐
│    users    │
├─────────────┤
│ id (PK)     │
│ username    │──┐
│ passwordHash│  │
│ role        │  │
│ hospitalName│  │
└─────────────┘  │
                 │
┌─────────────┐  │
│   donors    │  │
├─────────────┤  │
│ id (PK)     │  │
│ firstName   │  │
│ lastName    │  │
│ bloodType   │  │
│ age         │  │
│ status      │  │
└──────┬──────┘  │
       │         │
       │ 1:N     │
       │         │
┌──────▼──────┐  │
│   organs    │  │
├─────────────┤  │
│ id (PK)     │  │
│ donor_id(FK)├──┘
│ organType   │
│ status      │
│ viabilityHours│
│ registered_at│
└──────┬──────┘
       │
      │ 1:N
       │
┌──────▼──────────┐
│  transplants    │
├─────────────────┤
│ id (PK)         │
│ organ_id (FK)   ├──┐
│ recipient_id(FK)├──┼──┐
│ transplantDate  │  │  │
│ outcome         │  │  │
│ hospitalName    │  │  │
└─────────────────┘  │  │
                     │  │
┌─────────────┐      │  │
│ recipients  │      │  │
├─────────────┤      │  │
│ id (PK)     │      │  │
│ fullName    │      │  │
│ neededOrgan │      │  │
│ bloodType   │      │  │
│ urgencyLevel│      │  │
│ registrationDate│  │  │
└─────────────┘      │  │
                     │  │
┌─────────────┐      │  │
│ audit_logs  │      │  │
├─────────────┤      │  │
│ id (PK)     │      │  │
│ username    │──────┘  │
│ action      │         │
│ details      │         │
│ timestamp    │         │
└─────────────┘         │
                        │
                        │
            (Связи через foreign keys)
```

**Кардинальности:**
- `Donor` 1:N `Organ`
- `Organ` 1:1 `Transplant`
- `Recipient` 1:N `Transplant` (история пересадок)

---

## Алгоритм матчинга (Matching Algorithm)

```
┌─────────────────────────────────────────────────────────────┐
│         matchOrganToRecipient(organId, hospitalName)        │
└─────────────────────────────────────────────────────────────┘
                          │
                          ▼
        ┌─────────────────────────────────┐
        │  1. Найти орган по ID           │
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  2. Проверить статус органа    │
        │     (должен быть "Available")  │
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  3. Проверить жизнеспособность │
        │     (registered_at + viabilityHours)│
        │     Если истек → статус "Expired"│
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  4. Найти подходящих реципиентов│
        │     • По типу органа            │
        │     • По группе крови           │
        │     • Статус не "Transplanted"  │
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  5. Сортировка кандидатов:     │
        │     • По urgencyLevel:         │
        │       Critical > High > Low    │
        │     • По дате регистрации      │
        │       (раньше = выше приоритет)│
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  6. Выбрать лучшего кандидата  │
        │     (первый в отсортированном  │
        │      списке)                    │
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  7. Создать запись Transplant   │
        │     • Связать орган и реципиента│
        │     • Установить outcome="Pending"│
        │     • Установить hospitalName   │
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  8. Обновить статус органа      │
        │     → "Reserved"                │
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  9. Логирование действия        │
        │     (AuditLogService)           │
        └──────────────┬──────────────────┘
                       │
                       ▼
        ┌─────────────────────────────────┐
        │  10. Вернуть созданную           │
        │      трансплантацию             │
        └─────────────────────────────────┘
```

---

## Потоки данных (Data Flow)

### 1. Создание донора
```
User → ViewController → DonorService → DonorRepository → PostgreSQL
                                    ↓
                              AuditLogService → AuditLogRepository
```

### 2. Автоматический матчинг органа
```
User (клик "MATCH") → ViewController → TransplantService
                                          ↓
                                    OrganRepository (проверка)
                                    RecipientRepository (поиск)
                                    TransplantRepository (создание)
                                          ↓
                                    AuditLogService (логирование)
```

### 3. Аутентификация
```
User → Login Form → SecurityConfig → CustomUserDetailsService
                                          ↓
                                    UserRepository → PostgreSQL
                                          ↓
                                    Spring Security Context
```

---

## Безопасность (Security)

### Роли (Roles)
- **ROLE_ADMIN** - Полный доступ ко всем функциям
- **ROLE_DOCTOR** - Доступ к операциям с донорами, органами, реципиентами, трансплантациями

### Правила доступа
```
/api/v1/audit-logs/**  → ADMIN only
/api/v1/users/**       → ADMIN only
/api/v1/**             → DOCTOR, ADMIN
/web pages          → DOCTOR, ADMIN (после аутентификации)
/login              → Public
```

### Аутентификация
- **HTTP Basic Auth** - для REST API (Postman)
- **Form Login** - для веб-интерфейса
- **Password Encoding** - BCrypt
- **Account Lockout** - 5 попыток, 30 минут блокировки
- **Password Policy** - `PasswordValidator` (сложные пароли)

---

## Особенности реализации

### 1. Валидация данных
- Jakarta Validation (@NotBlank, @Min, @Max, @Positive)
- Проверка на уровне модели и контроллера

### 2. Аудит-логирование
- Все операции логируются (кто, когда, что)
- Доступ только для ADMIN
- Автоматическое логирование через сервисы

### 3. Обработка ошибок
- Централизованный GlobalExceptionHandler
- Понятные сообщения об ошибках для пользователя
- HTTP статус коды (400, 404, 409, 500)

### 4. Медицинская логика
- Автоматическое определение времени жизнеспособности органа
- Приоритизация реципиентов по уровню срочности
- Проверка совместимости групп крови

### 5. Type-Safe Enums (Типобезопасные перечисления)

Для предотвращения ошибок из-за опечаток в строках статусов, используются Java Enums:

```java
// OrganStatus.java - Статусы органа
public enum OrganStatus {
    AVAILABLE("Available"),      // Доступен для трансплантации
    RESERVED("Reserved"),        // Зарезервирован
    TRANSPLANTED("Transplanted"), // Трансплантирован
    EXPIRED("Expired");          // Истек срок годности
}

// UrgencyLevel.java - Уровни срочности с приоритетом
public enum UrgencyLevel {
    CRITICAL("Critical", 3),  // Высший приоритет
    HIGH("High", 2),
    LOW("Low", 1);
    
    private final int priority; // Для сортировки в алгоритме матчинга
}
```

**Преимущества:**
- ✅ Compile-time проверка типов (нет опечаток)
- ✅ IDE автодополнение
- ✅ Рефакторинг безопасен
- ✅ Хранится в БД как STRING (@Enumerated(EnumType.STRING))
- ✅ DisplayName для отображения в UI

### 6. Матрица совместимости групп крови

```java
// BloodType.java - Совместимость для трансплантации
public enum BloodType {
    O_NEGATIVE("O-", Arrays.asList("O-")),           // Универсальный донор
    AB_POSITIVE("AB+", Arrays.asList("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+")); // Универсальный реципиент
    
    public boolean isCompatibleWith(String donorBloodType) {
        return compatibleDonorTypes.contains(donorBloodType);
    }
}
```

### 7. Индексы базы данных

Для оптимизации запросов добавлены индексы на часто используемые поля:

```java
@Table(name = "organs", indexes = {
    @Index(name = "idx_organ_status", columnList = "status"),
    @Index(name = "idx_organ_type", columnList = "organType"),
    @Index(name = "idx_organ_donor", columnList = "donor_id")
})

@Table(name = "recipients", indexes = {
    @Index(name = "idx_recipient_blood", columnList = "bloodType"),
    @Index(name = "idx_recipient_organ", columnList = "neededOrgan"),
    @Index(name = "idx_recipient_urgency", columnList = "urgencyLevel"),
    @Index(name = "idx_recipient_deleted", columnList = "deleted")
})

@Table(name = "donors", indexes = {
    @Index(name = "idx_donor_blood", columnList = "bloodType"),
    @Index(name = "idx_donor_status", columnList = "status"),
    @Index(name = "idx_donor_deleted", columnList = "deleted")
})

@Table(name = "users", indexes = {
    @Index(name = "idx_user_username", columnList = "username"),
    @Index(name = "idx_user_locked", columnList = "accountLocked")
})
```

### 8. Транзакционность

Все сервисы используют Spring `@Transactional`:
- `@Transactional` - для методов записи (default)
- `@Transactional(readOnly = true)` - для методов чтения (оптимизация)

### 9. CSRF Protection

```java
// SecurityConfig.java
.csrf(csrf -> csrf
    .ignoringRequestMatchers("/api/**") // Отключено только для REST API
)
```
- ✅ Веб-формы защищены от CSRF-атак
- ✅ REST API работает без CSRF токенов (для Postman)

### 10. Rate Limiting (Bucket4j)

- Ограничение: **100 запросов/мин** на IP для `/api/**`
- Реализовано в `RateLimitingFilter`

### 11. Account Lockout & Password Policy

- Блокировка аккаунта после **5** неудачных попыток входа
- Время блокировки: **30 минут**
- Пароли валидируются `PasswordValidator`:
  - минимум 8 символов
  - заглавные/строчные буквы
  - цифры
  - спецсимволы

### 12. API Versioning

- Все REST endpoints используют `/api/v1/*`
- Swagger UI подключен для версии v1

### 13. OpenAPI / Swagger

- UI: `http://localhost:8080/swagger-ui.html`
- JSON: `http://localhost:8080/v3/api-docs`

### 14. Unit Tests

```
src/test/java/
├── controller/
│   ├── DonorControllerTest.java        # REST API tests
│   └── RecipientControllerTest.java    # REST API tests
├── repository/
│   ├── DonorRepositoryTest.java        # JPA repository tests
│   └── RecipientRepositoryTest.java    # JPA repository tests
├── service/
│   ├── DonorServiceTest.java           # Service unit tests
│   └── TransplantServiceTest.java      # Matching logic tests
├── validation/
│   └── PasswordValidatorTest.java      # Password policy tests
└── model/enums/
    └── BloodTypeTest.java              # Blood compatibility tests
```

**Test configuration:**
- H2 In-memory DB
- `application-test.properties`
- Flyway disabled for tests

**Использование в коде:**
```java
// Сервис
organ.setStatus(OrganStatus.AVAILABLE);
if (organ.getStatus() == OrganStatus.RESERVED) { ... }

// Сортировка по приоритету
recipients.sorted(Comparator.comparing(r -> -r.getUrgencyLevel().getPriority()))
```

---

## Развертывание (Deployment)

### Требования
- Java 17+
- PostgreSQL 12+
- Maven 3.6+

### Конфигурация
- `application.properties` - настройки БД, Flyway и Hibernate
- `ddl-auto=none` - DDL отключен, схемой управляет Flyway
- Миграции: `src/main/resources/db/migration`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Порт по умолчанию: 8080

### Запуск
```bash
./mvnw spring-boot:run
```

---

## Масштабируемость

### Текущая архитектура поддерживает:
- ✅ Горизонтальное масштабирование (stateless приложение)
- ✅ Кэширование через Spring Cache (можно добавить)
- ✅ Асинхронная обработка (можно добавить @Async)
- ✅ Микросервисная архитектура (можно разделить на сервисы)

### Будущие улучшения:
- Redis для кэширования
- Message Queue (RabbitMQ/Kafka) для асинхронных операций
- API Gateway для микросервисов
- Docker контейнеризация
- Kubernetes для оркестрации

---

## Безопасность конфигурации (Configuration Security)

### Проблема: Hardcoded Credentials
Хранение паролей в `application.properties` в открытом виде - **security anti-pattern**.

```properties
# ❌ BAD PRACTICE - Never do this in production!
spring.datasource.password=12345
```

### Решение: Environment Variables
Использование переменных окружения для чувствительных данных:

```properties
# ✅ BEST PRACTICE - Use environment variables with defaults
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/organ_db}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:12345}
```

### Реализация: Spring Dotenv

В проекте используется библиотека `spring-dotenv` для автоматической загрузки переменных из `.env` файла:

```xml
<!-- pom.xml -->
<dependency>
    <groupId>me.paulschwarz</groupId>
    <artifactId>spring-dotenv</artifactId>
    <version>4.0.0</version>
</dependency>
```

### Как это работает:

```
┌─────────────┐     ┌─────────────────────────┐     ┌─────────────────────────┐
│   .env      │ ──▶ │   spring-dotenv         │ ──▶ │ application.properties  │
│             │     │   (loads automatically) │     │                         │
│ DB_URL=...  │     │                         │     │ ${DB_URL}               │
│ DB_USERNAME │     │                         │     │ ${DB_USERNAME}          │
│ DB_PASSWORD │     │                         │     │ ${DB_PASSWORD}          │
└─────────────┘     └─────────────────────────┘     └─────────────────────────┘
```

**Порядок загрузки:**
1. Spring Dotenv читает `.env` файл из корня проекта
2. Переменные становятся доступны как environment variables
3. `application.properties` использует их через `${VAR_NAME:default}`
4. Если переменная не найдена - используется значение по умолчанию

### Файл `.env` (в корне проекта):

```env
# Database Configuration
DB_URL=jdbc:postgresql://localhost:5432/organ_db
DB_USERNAME=postgres
DB_PASSWORD=12345
```

### Запуск с переменными окружения:

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD="secure_production_password"
./mvnw spring-boot:run
```

**Linux/Mac:**
```bash
export DB_PASSWORD="secure_production_password"
./mvnw spring-boot:run
```

### Альтернативные решения для Production:

| Решение | Описание | Сложность |
|---------|----------|-----------|
| **Spring Dotenv** ✅ | Загрузка из .env файла (используется в проекте) | Низкая |
| Environment Variables | Системные переменные окружения | Низкая |
| Spring Cloud Config | Централизованная конфигурация | Средняя |
| HashiCorp Vault | Управление секретами | Высокая |
| AWS Secrets Manager | Облачное хранилище секретов | Средняя |
| Kubernetes Secrets | Секреты в K8s | Средняя |

### Для диплома (Development):
- ✅ Использовать `spring-dotenv` для загрузки из `.env` файла
- ✅ Использовать переменные окружения с дефолтами
- ✅ Документировать best practices
- ✅ Не коммитить реальные пароли в git
- ✅ Добавить `.env` в `.gitignore`

### Структура файлов:

```
organ_donation_system/
├── .env                          ← Секреты (НЕ коммитить!)
├── .env.example                  ← Пример для других разработчиков
├── pom.xml                       ← spring-dotenv dependency
└── src/main/resources/
    └── application.properties    ← ${DB_PASSWORD:default}
```

### Дополнительные рекомендации:
1. **Никогда** не храните production пароли в коде
2. Используйте разные пароли для dev/staging/production
3. Регулярно ротируйте пароли
4. Ограничивайте доступ к конфигурации

---

## Production-Ready Improvements

### 1. API Versioning

Все REST API endpoints теперь используют версионирование:

```
/api/v1/donors
/api/v1/recipients
/api/v1/organs
/api/v1/transplants
/api/v1/users
/api/v1/audit-logs
```

**Преимущества:**
- Позволяет развивать API без ломания совместимости
- Клиенты могут мигрировать на новые версии постепенно
- Стандартная практика для production API

### 2. Flyway Database Migrations

Вместо `ddl-auto=update` используется Flyway для управления схемой БД:

```properties
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.flyway.locations=classpath:db/migration
```

**Миграции:**
- `V1__initial_schema.sql` - Первоначальная схема с индексами
- `V2__add_soft_delete_and_lockout.sql` - Soft-delete + Account lockout

**Преимущества:**
- Версионирование схемы БД
- Воспроизводимость на разных окружениях
- Откат изменений при необходимости
- История всех изменений БД

### 3. Rate Limiting

Реализована защита REST API от злоупотреблений:

```java
@Component
public class RateLimitingFilter implements Filter {
    // 100 запросов в минуту на IP для /api/**
    private static final int REQUESTS_PER_MINUTE = 100;
}
```

**Технология:** Bucket4j (Token Bucket Algorithm)

**Преимущества:**
- Защита от DDoS атак
- Предотвращение злоупотреблений API
- Справедливое распределение ресурсов

### 4. Pagination Support

Все сервисы поддерживают пагинацию:

```java
public Page<Donor> getAllDonors(Pageable pageable) {
    return donorRepository.findAll(pageable);
}
```

**Преимущества:**
- Масштабируемость при большом объеме данных
- Снижение нагрузки на БД
- Быстрый отклик UI

### 5. Structured Logging

Все сервисы используют SLF4J Logger вместо System.out:

```java
private static final Logger log = LoggerFactory.getLogger(DonorService.class);
log.info("Регистрация донора: {} {}", donor.getFirstName(), donor.getLastName());
```

**Уровни логирования (application.properties):**
```properties
logging.level.com.mans.organ_donation_system=INFO
logging.level.org.springframework.security=WARN
logging.level.org.hibernate.SQL=DEBUG
```

### 6. Custom Login Page

SecurityConfig настроен на кастомную страницу входа:

```java
.formLogin(form -> form
    .loginPage("/login")
    .loginProcessingUrl("/login")
    .defaultSuccessUrl("/", true)
    .failureUrl("/login?error=true")
    .permitAll()
)
```

### 7. Account Lockout & Password Policy

- Блокировка аккаунта после 5 неудачных попыток входа
- Разблокировка через 30 минут
- Политика паролей через `PasswordValidator`

### 8. Soft Delete

- `Donor` и `Recipient` имеют поля `deleted` и `deletedAt`
- Данные не теряются, доступны для аудита

### 9. OpenAPI / Swagger Documentation

- UI: `http://localhost:8080/swagger-ui.html`
- JSON: `http://localhost:8080/v3/api-docs`

### 10. Custom Exceptions

- Доменные исключения для всех сущностей
- Централизованная обработка через `GlobalExceptionHandler`

### 11. H2 Test Profile

- In-memory база для тестов (`application-test.properties`)
- Flyway отключен, используется `ddl-auto=create-drop`

### 12. Code Style: Explicit Imports

Все wildcard imports заменены на explicit:

```java
// До:
import jakarta.persistence.*;

// После:
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
// ...
```

---

## Testing Coverage

### Unit Tests

| Класс | Описание |
|-------|----------|
| `TransplantServiceTest` | Тестирование алгоритма матчинга |
| `DonorServiceTest` | Тестирование сервиса доноров |
| `PasswordValidatorTest` | Тесты политики паролей |
| `BloodTypeTest` | Тестирование совместимости групп крови |

### Integration Tests

| Класс | Описание |
|-------|----------|
| `DonorControllerTest` | API тесты для доноров |
| `RecipientControllerTest` | API тесты для реципиентов |

### Repository Tests

| Класс | Описание |
|-------|----------|
| `DonorRepositoryTest` | JPA тесты репозитория доноров |
| `RecipientRepositoryTest` | JPA тесты репозитория реципиентов |

**Test configuration:**
- H2 In-memory DB (`application-test.properties`)
- Flyway отключен, используется `ddl-auto=create-drop`

**Запуск тестов:**
```bash
./mvnw test
```

---

## Dependency Overview

| Dependency | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.5.9 | Core Framework |
| Flyway | (managed) | DB Migrations |
| Bucket4j | 8.10.1 | Rate Limiting |
| SpringDoc OpenAPI | 2.3.0 | Swagger UI |
| H2 | (test) | Test Database |
| Spring Security Test | (test) | Security Tests |
| spring-dotenv | 4.0.0 | Environment Config |
| PostgreSQL | (runtime) | Database Driver |
| Lombok | (optional) | Code Generation |

---

## Summary of Production Improvements

| Feature | Status | Notes |
|---------|--------|-------|
| ✅ Pagination | Implemented | All services support Pageable |
| ✅ Flyway Migrations | Implemented | V1 + V2 migrations |
| ✅ API Versioning | Implemented | /api/v1/* |
| ✅ Rate Limiting | Implemented | 100 req/min per IP |
| ✅ Structured Logging | Implemented | SLF4J Logger |
| ✅ Custom Login | Implemented | Thymeleaf template wired |
| ✅ Account Lockout | Implemented | 5 attempts, 30 min |
| ✅ Password Policy | Implemented | PasswordValidator |
| ✅ Soft Delete | Implemented | Donor, Recipient |
| ✅ OpenAPI/Swagger | Implemented | /swagger-ui.html |
| ✅ Custom Exceptions | Implemented | Domain exceptions |
| ✅ Explicit Imports | Implemented | Code style improvement |
| ✅ Integration Tests | Added | MockMvc tests |
| ✅ Repository Tests | Added | JPA tests |
| ✅ H2 Test DB | Added | application-test.properties |
