-- ============================================================
-- V2__add_soft_delete_and_lockout.sql
-- Добавление soft-delete и блокировки аккаунтов
-- ============================================================

-- Soft-delete для доноров
ALTER TABLE donors ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE donors ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
CREATE INDEX IF NOT EXISTS idx_donor_deleted ON donors(deleted);

-- Soft-delete для реципиентов
ALTER TABLE recipients ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE recipients ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
CREATE INDEX IF NOT EXISTS idx_recipient_deleted ON recipients(deleted);

-- Account lockout для пользователей
ALTER TABLE users ADD COLUMN IF NOT EXISTS failed_login_attempts INTEGER NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS account_locked BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS lock_time TIMESTAMP;
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_login TIMESTAMP;
CREATE INDEX IF NOT EXISTS idx_user_locked ON users(account_locked);

-- ============================================================
-- UNIQUE CONSTRAINTS для предотвращения дублирования данных
-- ============================================================

-- Уникальность комбинации орган-трансплантация (один орган = одна трансплантация)
-- ALTER TABLE transplants ADD CONSTRAINT IF NOT EXISTS uk_transplant_organ UNIQUE (organ_id);

-- Уникальность имени больницы (PostgreSQL doesn't support IF NOT EXISTS here)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_hospital_name'
    ) THEN
        ALTER TABLE hospitals ADD CONSTRAINT uk_hospital_name UNIQUE (name);
    END IF;
END $$;

-- Уникальность email больницы (если указан)
-- ALTER TABLE hospitals ADD CONSTRAINT IF NOT EXISTS uk_hospital_email UNIQUE (email);
