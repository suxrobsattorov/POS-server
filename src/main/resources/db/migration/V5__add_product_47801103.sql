-- POS Kassa — V5: Add product with barcode 47801103
-- Barcode: 47801103 (EAN-8)

INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active)
VALUES (
    'Mahsulot 47801103',
    '47801103',
    1,            -- Oziq-ovqat kategoriyasi
    'piece',
    8000.00,
    10000.00,
    100.000,
    5.000,
    true
);
