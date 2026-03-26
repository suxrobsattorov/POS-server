-- ========================================
-- POS KASSA - Seed Data V2
-- ========================================

-- Default admin user (password: admin123)
INSERT INTO users (username, password_hash, full_name, role, is_active)
VALUES ('admin', '$2b$10$aACHjs8kQAoqarhZy8AtdOSmW1q3993Ohl6ujdCJtIVNeQmUoP6Bu', 'System Admin', 'SUPER_ADMIN', true)
ON CONFLICT (username) DO NOTHING;

-- Default cashier (password: cashier123)
INSERT INTO users (username, password_hash, full_name, role, is_active)
VALUES ('cashier', '$2b$10$TiAzVG70is/yG1pcNiBVAuBxycq1NB3OgFSiHt3MSRKgwaumZjZYK', 'Default Cashier', 'CASHIER', true)
ON CONFLICT (username) DO NOTHING;

-- Default payment methods
INSERT INTO payment_methods (name, type, icon, is_active, sort_order) VALUES
('Naqd', 'CASH', '💵', true, 1),
('Plastik karta', 'CARD', '💳', true, 2),
('Click', 'CLICK', '📱', true, 3),
('Payme', 'PAYME', '📲', true, 4),
('Uzcard', 'UZCARD', '💳', true, 5),
('Humo', 'HUMO', '🏦', true, 6),
('QR to''lov', 'QR', '📷', true, 7)
ON CONFLICT DO NOTHING;

-- Default categories
INSERT INTO categories (name, color, is_active, sort_order) VALUES
('Oziq-ovqat', '#4CAF50', true, 1),
('Ichimliklar', '#2196F3', true, 2),
('Sanoat mollari', '#FF9800', true, 3),
('Kimyo', '#9C27B0', true, 4),
('Boshqa', '#607D8B', true, 5)
ON CONFLICT DO NOTHING;

-- Default settings
INSERT INTO settings (setting_key, setting_value, group_name, description) VALUES
('store.name', 'POS Kassa Do''koni', 'store', 'Do''kon nomi'),
('store.address', '123 Ko''cha, Shahar, O''zbekiston', 'store', 'Do''kon manzili'),
('store.phone', '+998 90 123 45 67', 'store', 'Telefon raqami'),
('store.currency', 'UZS', 'store', 'Valyuta'),
('store.tax_number', '', 'store', 'INN raqami'),
('receipt.header', 'Xush kelibsiz!', 'receipt', 'Chek yuqori matni'),
('receipt.footer', 'Xarid uchun rahmat! Qayta keling!', 'receipt', 'Chek pastki matni'),
('receipt.show_logo', 'false', 'receipt', 'Logoni ko''rsatish'),
('tax.rate', '0', 'tax', 'Soliq foizi (%)'),
('tax.included', 'false', 'tax', 'Narxga soliq kiritilganmi'),
('printer.default_width', '80', 'printer', 'Printer kenglik mm'),
('sync.interval', '300', 'sync', 'Sync interval (sekund)'),
('session.timeout', '480', 'session', 'Sessiya timeout (daqiqa)')
ON CONFLICT (setting_key) DO NOTHING;

-- Sample products
INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active)
SELECT 'Coca-Cola 0.5L', '8690504001364', c.id, 'piece', 5000, 7000, 100, 10, true
FROM categories c WHERE c.name = 'Ichimliklar' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active)
SELECT 'Non oq', '4780024010010', c.id, 'piece', 3500, 5000, 50, 5, true
FROM categories c WHERE c.name = 'Oziq-ovqat' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active)
SELECT 'Sut 1L', '4600896001399', c.id, 'piece', 8000, 12000, 30, 5, true
FROM categories c WHERE c.name = 'Oziq-ovqat' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active)
SELECT 'Yog'' 1kg', '4630049000012', c.id, 'kg', 18000, 25000, 20, 3, true
FROM categories c WHERE c.name = 'Oziq-ovqat' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active)
SELECT 'Shampun 250ml', '8690504073832', c.id, 'piece', 12000, 18000, 25, 5, true
FROM categories c WHERE c.name = 'Kimyo' LIMIT 1
ON CONFLICT DO NOTHING;
