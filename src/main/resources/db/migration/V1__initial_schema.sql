-- ============================================================
-- V1__initial_schema.sql
-- Первоначальная схема базы данных для Organ Donation System
-- ============================================================

-- Таблица пользователей
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    hospital_name VARCHAR(255)
);

-- Таблица доноров
CREATE TABLE IF NOT EXISTS donors (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    blood_type VARCHAR(3) NOT NULL,
    age INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE'
);

-- Таблица больниц
CREATE TABLE IF NOT EXISTS hospitals (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    address VARCHAR(500),
    phone VARCHAR(50),
    email VARCHAR(255),
    transplant_license BOOLEAN DEFAULT FALSE
);

-- Таблица органов
CREATE TABLE IF NOT EXISTS organs (
    id BIGSERIAL PRIMARY KEY,
    donor_id BIGINT NOT NULL REFERENCES donors(id),
    organ_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE',
    viability_hours INTEGER NOT NULL DEFAULT 24,
    registered_at TIMESTAMP
);

-- Таблица реципиентов
CREATE TABLE IF NOT EXISTS recipients (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    needed_organ VARCHAR(50) NOT NULL,
    blood_type VARCHAR(3) NOT NULL,
    urgency_level VARCHAR(50) NOT NULL DEFAULT 'LOW',
    status VARCHAR(50) NOT NULL DEFAULT 'WAITING',
    registration_date DATE
);

-- Таблица трансплантаций
CREATE TABLE IF NOT EXISTS transplants (
    id BIGSERIAL PRIMARY KEY,
    organ_id BIGINT NOT NULL REFERENCES organs(id),
    recipient_id BIGINT NOT NULL REFERENCES recipients(id),
    hospital_id BIGINT REFERENCES hospitals(id),
    transplant_date DATE,
    outcome VARCHAR(50) DEFAULT 'PENDING',
    hospital_name VARCHAR(255)
);

-- Таблица логов аудита
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255),
    action VARCHAR(255) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- ИНДЕКСЫ для оптимизации запросов
-- ============================================================

-- Индексы для доноров
CREATE INDEX IF NOT EXISTS idx_donor_blood ON donors(blood_type);
CREATE INDEX IF NOT EXISTS idx_donor_status ON donors(status);
CREATE INDEX IF NOT EXISTS idx_donor_name ON donors(last_name, first_name);

-- Индексы для органов
CREATE INDEX IF NOT EXISTS idx_organ_status ON organs(status);
CREATE INDEX IF NOT EXISTS idx_organ_type ON organs(organ_type);
CREATE INDEX IF NOT EXISTS idx_organ_donor ON organs(donor_id);
CREATE INDEX IF NOT EXISTS idx_organ_registered ON organs(registered_at);

-- Индексы для реципиентов
CREATE INDEX IF NOT EXISTS idx_recipient_blood ON recipients(blood_type);
CREATE INDEX IF NOT EXISTS idx_recipient_organ ON recipients(needed_organ);
CREATE INDEX IF NOT EXISTS idx_recipient_urgency ON recipients(urgency_level);
CREATE INDEX IF NOT EXISTS idx_recipient_status ON recipients(status);
CREATE INDEX IF NOT EXISTS idx_recipient_registration ON recipients(registration_date);

-- Индексы для трансплантаций
CREATE INDEX IF NOT EXISTS idx_transplant_outcome ON transplants(outcome);
CREATE INDEX IF NOT EXISTS idx_transplant_date ON transplants(transplant_date);
CREATE INDEX IF NOT EXISTS idx_transplant_recipient ON transplants(recipient_id);
CREATE INDEX IF NOT EXISTS idx_transplant_organ ON transplants(organ_id);

-- Индексы для больниц
CREATE INDEX IF NOT EXISTS idx_hospital_name ON hospitals(name);
CREATE INDEX IF NOT EXISTS idx_hospital_city ON hospitals(city);

-- Индексы для логов аудита
CREATE INDEX IF NOT EXISTS idx_audit_username ON audit_logs(username);
CREATE INDEX IF NOT EXISTS idx_audit_timestamp ON audit_logs(timestamp);
CREATE INDEX IF NOT EXISTS idx_audit_action ON audit_logs(action);
