ALTER TABLE users ADD COLUMN IF NOT EXISTS pin_code_plain VARCHAR(4);
UPDATE users SET pin_code_plain = '1234' WHERE username = 'admin' AND pin_code_plain IS NULL;
UPDATE users SET pin_code_plain = '5678' WHERE username = 'cashier' AND pin_code_plain IS NULL;
