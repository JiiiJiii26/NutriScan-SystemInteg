-- ===========================================================
-- NutriScan Database Schema - Increment 1, 2, & 3
-- Tables: users, password_reset_tokens, calorie_targets, meal_entries
-- ===========================================================

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    provider VARCHAR(20) NOT NULL DEFAULT 'LOCAL',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Index on email for fast lookups
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- 2. Password Reset Tokens Table (Increment 2)
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(255) UNIQUE NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Index on token for quick lookups
CREATE INDEX IF NOT EXISTS idx_password_reset_tokens_token ON password_reset_tokens(token);

-- 3. Calorie Targets Table (Increment 3)
CREATE TABLE IF NOT EXISTS calorie_targets (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    daily_calories INT NOT NULL CHECK (daily_calories >= 500 AND daily_calories <= 10000),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 4. Meal Entries Table (Increment 3)
CREATE TABLE IF NOT EXISTS meal_entries (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    entry_date DATE NOT NULL,
    meal_type VARCHAR(20) NOT NULL CHECK (meal_type IN ('BREAKFAST', 'LUNCH', 'DINNER', 'SNACK')),
    product_name VARCHAR(255) NOT NULL,
    barcode VARCHAR(100),
    servings DOUBLE PRECISION NOT NULL DEFAULT 1.0 CHECK (servings > 0),
    calories_per_serving INT NOT NULL CHECK (calories_per_serving >= 0),
    total_calories INT NOT NULL CHECK (total_calories >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Index on user and entry_date for fast meal lookups
CREATE INDEX IF NOT EXISTS idx_meal_entries_user_date ON meal_entries(user_id, entry_date);
