-- V8: Seed 10+ demo customers
INSERT INTO customers (full_name, phone, card_number, discount_percent, bonus_points, total_purchases, is_active, created_at, updated_at)
VALUES
('Alijonov Jamshid', '+998901234567', 'CARD001', 5.00, 250, 1250000.00, true, NOW(), NOW()),
('Karimova Malika', '+998907654321', 'CARD002', 3.00, 150, 750000.00, true, NOW(), NOW()),
('Raximov Bobur', '+998931112233', 'CARD003', 7.00, 400, 2000000.00, true, NOW(), NOW()),
('Yusupova Dilnoza', '+998941234567', 'CARD004', 0.00, 50, 250000.00, true, NOW(), NOW()),
('Toshmatov Sanjar', '+998951234567', 'CARD005', 10.00, 800, 4000000.00, true, NOW(), NOW()),
('Mirzayeva Gulnora', '+998961234567', 'CARD006', 5.00, 200, 1000000.00, true, NOW(), NOW()),
('Xoliqov Jasur', '+998971234567', 'CARD007', 0.00, 30, 150000.00, true, NOW(), NOW()),
('Nazarova Shahnoza', '+998981234567', 'CARD008', 3.00, 120, 600000.00, true, NOW(), NOW()),
('Ergashev Ulugbek', '+998991234567', 'CARD009', 8.00, 600, 3000000.00, true, NOW(), NOW()),
('Qodirov Mansur', '+998901111111', 'CARD010', 0.00, 80, 400000.00, true, NOW(), NOW()),
('Saidova Barno', '+998902222222', 'CARD011', 5.00, 300, 1500000.00, true, NOW(), NOW()),
('Hamidov Akbar', '+998903333333', 'CARD012', 2.00, 100, 500000.00, true, NOW(), NOW())
ON CONFLICT DO NOTHING;
