-- ========================================
-- V4: Add PIN codes to default users + unique constraint
-- ========================================

-- Admin PIN: 1234 (bcrypt hashed)
UPDATE users SET pin_code = '$2b$10$SIDMPv0qsmGdJGU3nqqQp.tGpGt9n9X4yu8X49u7mIw2JTDfcer/a'
WHERE username = 'admin' AND pin_code IS NULL;

-- Cashier PIN: 5678 (bcrypt hashed)
UPDATE users SET pin_code = '$2b$10$.nQaxZS/3inEas.kMtY.I.xjeXs6M7OlxEZZq0/wCOVoMitPBC5cK'
WHERE username = 'cashier' AND pin_code IS NULL;

-- Add unique constraint on pin_code (allows NULLs)
CREATE UNIQUE INDEX IF NOT EXISTS idx_users_pin_code ON users(pin_code) WHERE pin_code IS NOT NULL;
