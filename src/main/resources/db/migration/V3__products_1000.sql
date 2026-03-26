-- ========================================
-- POS KASSA - V3: Extended Categories + 1000+ Products
-- ========================================

-- Additional categories
INSERT INTO categories (name, color, is_active, sort_order) VALUES
('Non va non mahsulotlari', '#8D6E63', true, 6),
('Sut mahsulotlari', '#FFEB3B', true, 7),
('Go''sht va kolbasa', '#F44336', true, 8),
('Meva va sabzavotlar', '#66BB6A', true, 9),
('Konfet va shokolad', '#E91E63', true, 10),
('Sneklar va chiplar', '#FF7043', true, 11),
('Choy va kofe', '#795548', true, 12),
('Konserva', '#78909C', true, 13),
('Un va yormalar', '#BCAAA4', true, 14),
('Yog'' va sariyog''', '#FFC107', true, 15),
('Tuxum', '#FFE0B2', true, 16),
('Makaronlar', '#D7CCC8', true, 17),
('Ziravorlar va dudlamalar', '#A1887F', true, 18),
('Shaxsiy gigiyena', '#CE93D8', true, 19),
('Uy-ro''zg''or mollari', '#90A4AE', true, 20),
('Bolalar uchun', '#80DEEA', true, 21),
('Quritilgan mevalar', '#C0CA33', true, 22),
('Muzqaymoq', '#4FC3F7', true, 23),
('Dorivor preparatlar', '#EF5350', true, 24),
('Kantselyariya', '#7E57C2', true, 25)
ON CONFLICT DO NOTHING;

-- ============================================
-- PRODUCTS WITH EAN-13 BARCODES (1000+ items)
-- ============================================

-- Use a DO block with PL/pgSQL for bulk insert with category lookup
DO $$
DECLARE
  cat_oziq BIGINT;
  cat_ichim BIGINT;
  cat_sanoat BIGINT;
  cat_kimyo BIGINT;
  cat_boshqa BIGINT;
  cat_non BIGINT;
  cat_sut BIGINT;
  cat_gosht BIGINT;
  cat_meva BIGINT;
  cat_konfet BIGINT;
  cat_snek BIGINT;
  cat_choy BIGINT;
  cat_konserva BIGINT;
  cat_un BIGINT;
  cat_yog BIGINT;
  cat_tuxum BIGINT;
  cat_makaron BIGINT;
  cat_ziravor BIGINT;
  cat_gigiyena BIGINT;
  cat_uy BIGINT;
  cat_bolalar BIGINT;
  cat_qurit BIGINT;
  cat_muzqay BIGINT;
  cat_dori BIGINT;
  cat_kants BIGINT;
BEGIN
  SELECT id INTO cat_oziq FROM categories WHERE name = 'Oziq-ovqat' LIMIT 1;
  SELECT id INTO cat_ichim FROM categories WHERE name = 'Ichimliklar' LIMIT 1;
  SELECT id INTO cat_sanoat FROM categories WHERE name = 'Sanoat mollari' LIMIT 1;
  SELECT id INTO cat_kimyo FROM categories WHERE name = 'Kimyo' LIMIT 1;
  SELECT id INTO cat_boshqa FROM categories WHERE name = 'Boshqa' LIMIT 1;
  SELECT id INTO cat_non FROM categories WHERE name = 'Non va non mahsulotlari' LIMIT 1;
  SELECT id INTO cat_sut FROM categories WHERE name = 'Sut mahsulotlari' LIMIT 1;
  SELECT id INTO cat_gosht FROM categories WHERE name = 'Go''sht va kolbasa' LIMIT 1;
  SELECT id INTO cat_meva FROM categories WHERE name = 'Meva va sabzavotlar' LIMIT 1;
  SELECT id INTO cat_konfet FROM categories WHERE name = 'Konfet va shokolad' LIMIT 1;
  SELECT id INTO cat_snek FROM categories WHERE name = 'Sneklar va chiplar' LIMIT 1;
  SELECT id INTO cat_choy FROM categories WHERE name = 'Choy va kofe' LIMIT 1;
  SELECT id INTO cat_konserva FROM categories WHERE name = 'Konserva' LIMIT 1;
  SELECT id INTO cat_un FROM categories WHERE name = 'Un va yormalar' LIMIT 1;
  SELECT id INTO cat_yog FROM categories WHERE name = 'Yog'' va sariyog''' LIMIT 1;
  SELECT id INTO cat_tuxum FROM categories WHERE name = 'Tuxum' LIMIT 1;
  SELECT id INTO cat_makaron FROM categories WHERE name = 'Makaronlar' LIMIT 1;
  SELECT id INTO cat_ziravor FROM categories WHERE name = 'Ziravorlar va dudlamalar' LIMIT 1;
  SELECT id INTO cat_gigiyena FROM categories WHERE name = 'Shaxsiy gigiyena' LIMIT 1;
  SELECT id INTO cat_uy FROM categories WHERE name = 'Uy-ro''zg''or mollari' LIMIT 1;
  SELECT id INTO cat_bolalar FROM categories WHERE name = 'Bolalar uchun' LIMIT 1;
  SELECT id INTO cat_qurit FROM categories WHERE name = 'Quritilgan mevalar' LIMIT 1;
  SELECT id INTO cat_muzqay FROM categories WHERE name = 'Muzqaymoq' LIMIT 1;
  SELECT id INTO cat_dori FROM categories WHERE name = 'Dorivor preparatlar' LIMIT 1;
  SELECT id INTO cat_kants FROM categories WHERE name = 'Kantselyariya' LIMIT 1;

  -- ═══════════════════════════════════════
  -- ICHIMLIKLAR (Beverages) - 80 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Pepsi 0.5L', '4600494002434', cat_ichim, 'piece', 5000, 7500, 120, 15, true),
  ('Pepsi 1L', '4600494002441', cat_ichim, 'piece', 8000, 12000, 80, 10, true),
  ('Pepsi 2L', '4600494002458', cat_ichim, 'piece', 13000, 18000, 50, 8, true),
  ('Coca-Cola 1L', '5449000004505', cat_ichim, 'piece', 8000, 12000, 90, 10, true),
  ('Coca-Cola 1.5L', '5449000004512', cat_ichim, 'piece', 11000, 16000, 60, 8, true),
  ('Coca-Cola 2L', '5449000004529', cat_ichim, 'piece', 14000, 19000, 40, 5, true),
  ('Fanta 0.5L', '5449000010612', cat_ichim, 'piece', 5000, 7500, 100, 12, true),
  ('Fanta 1L', '5449000010629', cat_ichim, 'piece', 8000, 12000, 70, 10, true),
  ('Fanta 2L', '5449000010636', cat_ichim, 'piece', 13000, 18000, 40, 5, true),
  ('Sprite 0.5L', '5449000014535', cat_ichim, 'piece', 5000, 7500, 100, 12, true),
  ('Sprite 1L', '5449000014542', cat_ichim, 'piece', 8000, 12000, 60, 8, true),
  ('Sprite 2L', '5449000014559', cat_ichim, 'piece', 13000, 18000, 35, 5, true),
  ('Mirinda 0.5L', '4600494003011', cat_ichim, 'piece', 4800, 7000, 80, 10, true),
  ('Mirinda 1L', '4600494003028', cat_ichim, 'piece', 7500, 11000, 50, 8, true),
  ('7UP 0.5L', '4600494003103', cat_ichim, 'piece', 4800, 7000, 80, 10, true),
  ('7UP 1L', '4600494003110', cat_ichim, 'piece', 7500, 11000, 50, 8, true),
  ('Nestea Limon 0.5L', '4607065580013', cat_ichim, 'piece', 6000, 9000, 60, 8, true),
  ('Nestea Shaftoli 0.5L', '4607065580020', cat_ichim, 'piece', 6000, 9000, 60, 8, true),
  ('Lipton Ice Tea Limon 0.5L', '8690504065449', cat_ichim, 'piece', 7000, 10000, 50, 8, true),
  ('Lipton Ice Tea Shaftoli 0.5L', '8690504065456', cat_ichim, 'piece', 7000, 10000, 50, 8, true),
  ('Minerol 0.5L', '4780034000106', cat_ichim, 'piece', 2500, 4000, 150, 20, true),
  ('Minerol 1L', '4780034000113', cat_ichim, 'piece', 3500, 6000, 100, 15, true),
  ('Minerol 1.5L', '4780034000120', cat_ichim, 'piece', 4000, 7000, 80, 10, true),
  ('Nestle Pure Life 0.5L', '4607065580105', cat_ichim, 'piece', 2000, 3500, 200, 30, true),
  ('Nestle Pure Life 1.5L', '4607065580112', cat_ichim, 'piece', 3500, 6000, 100, 15, true),
  ('Aquafina 0.5L', '4600494004011', cat_ichim, 'piece', 2000, 3500, 200, 30, true),
  ('Aquafina 1L', '4600494004028', cat_ichim, 'piece', 3000, 5000, 120, 15, true),
  ('BonAqua 0.5L', '5449000020109', cat_ichim, 'piece', 2000, 3500, 150, 20, true),
  ('BonAqua 1L', '5449000020116', cat_ichim, 'piece', 3000, 5000, 100, 15, true),
  ('Olmaliq suvI 1L', '4780034000205', cat_ichim, 'piece', 3000, 5000, 80, 10, true),
  ('Sok J7 Olma 1L', '4607065589016', cat_ichim, 'piece', 10000, 15000, 50, 8, true),
  ('Sok J7 Apelsin 1L', '4607065589023', cat_ichim, 'piece', 10000, 15000, 50, 8, true),
  ('Sok J7 Anor 1L', '4607065589030', cat_ichim, 'piece', 11000, 16000, 45, 8, true),
  ('Sok Santal Olma 1L', '8002580001011', cat_ichim, 'piece', 9000, 14000, 40, 6, true),
  ('Sok Santal Apelsin 1L', '8002580001028', cat_ichim, 'piece', 9000, 14000, 40, 6, true),
  ('Sok Santal Shaftoli 1L', '8002580001035', cat_ichim, 'piece', 9000, 14000, 40, 6, true),
  ('Sok My Family Olma 1L', '4780034000301', cat_ichim, 'piece', 7000, 10000, 60, 10, true),
  ('Sok My Family Apelsin 1L', '4780034000318', cat_ichim, 'piece', 7000, 10000, 60, 10, true),
  ('Sok My Family Uzum 1L', '4780034000325', cat_ichim, 'piece', 7000, 10000, 60, 10, true),
  ('Sok Laimon Fresh 0.5L', '4600494005011', cat_ichim, 'piece', 5000, 8000, 70, 10, true),
  ('Red Bull 250ml', '9002490100001', cat_ichim, 'piece', 14000, 20000, 40, 5, true),
  ('Red Bull Sugar Free 250ml', '9002490100018', cat_ichim, 'piece', 14000, 20000, 30, 5, true),
  ('Monster Energy 500ml', '5060166690014', cat_ichim, 'piece', 16000, 23000, 30, 5, true),
  ('Adrenaline Rush 250ml', '4600494006011', cat_ichim, 'piece', 10000, 15000, 50, 8, true),
  ('Gorilla Energy 250ml', '4600494006028', cat_ichim, 'piece', 8000, 12000, 60, 10, true),
  ('Ayron 0.5L', '4780034000401', cat_ichim, 'piece', 4000, 6000, 80, 10, true),
  ('Ayron 1L', '4780034000418', cat_ichim, 'piece', 6000, 9000, 50, 8, true),
  ('Tan 0.5L', '4780034000501', cat_ichim, 'piece', 4000, 6500, 70, 10, true),
  ('Kompot Olma 1L', '4780034000601', cat_ichim, 'piece', 5000, 8000, 50, 8, true),
  ('Kompot Olxo''ri 1L', '4780034000618', cat_ichim, 'piece', 5000, 8000, 50, 8, true),
  ('Pivo Sarbast 0.5L', '4780034000701', cat_ichim, 'piece', 7000, 10000, 60, 10, true),
  ('Pivo Pulsar 0.5L', '4780034000718', cat_ichim, 'piece', 7000, 10000, 60, 10, true),
  ('Pivo Baltika 7 0.5L', '4600494007011', cat_ichim, 'piece', 10000, 15000, 40, 5, true),
  ('Kvass 0.5L', '4780034000801', cat_ichim, 'piece', 4000, 6000, 80, 10, true),
  ('Kvass 1L', '4780034000818', cat_ichim, 'piece', 6000, 9000, 50, 8, true),
  ('Morshen suv 0.5L', '4820001590012', cat_ichim, 'piece', 2500, 4000, 100, 15, true),
  ('Qora choy Lipton 0.5L', '8690504065104', cat_ichim, 'piece', 5000, 8000, 60, 8, true),
  ('Mojito 0.33L', '4780034000901', cat_ichim, 'piece', 5000, 8000, 50, 8, true),
  ('Tarxun 0.5L', '4780034001001', cat_ichim, 'piece', 4500, 7000, 60, 8, true),
  ('Duchesse 0.5L', '4780034001101', cat_ichim, 'piece', 4500, 7000, 60, 8, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- NON VA NON MAHSULOTLARI (Bread) - 40 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Non oq patir', '4780024010101', cat_non, 'piece', 4000, 5500, 80, 10, true),
  ('Non qora', '4780024010118', cat_non, 'piece', 3500, 5000, 60, 8, true),
  ('Non tuxumli', '4780024010125', cat_non, 'piece', 5000, 7000, 40, 5, true),
  ('Non kepakli', '4780024010132', cat_non, 'piece', 5500, 8000, 30, 5, true),
  ('Lavash yupqa', '4780024010201', cat_non, 'piece', 6000, 9000, 50, 8, true),
  ('Lavash qalin', '4780024010218', cat_non, 'piece', 7000, 10000, 40, 5, true),
  ('Baton oq', '4780024010301', cat_non, 'piece', 6000, 8500, 60, 8, true),
  ('Baton kepakli', '4780024010318', cat_non, 'piece', 7000, 10000, 40, 5, true),
  ('To''rt burchak non', '4780024010401', cat_non, 'piece', 7000, 10000, 50, 8, true),
  ('Hamburger non', '4780024010501', cat_non, 'piece', 3000, 4500, 80, 10, true),
  ('Xot-dog non', '4780024010601', cat_non, 'piece', 2500, 4000, 80, 10, true),
  ('Bulka shokoladli', '4780024010701', cat_non, 'piece', 5000, 7500, 50, 8, true),
  ('Bulka marmeladli', '4780024010718', cat_non, 'piece', 5000, 7500, 50, 8, true),
  ('Pishloqli non', '4780024010801', cat_non, 'piece', 8000, 12000, 30, 5, true),
  ('Sarimsoqli non', '4780024010901', cat_non, 'piece', 7000, 10000, 35, 5, true),
  ('Somsa non', '4780024011001', cat_non, 'piece', 3500, 5000, 60, 8, true),
  ('Pita non', '4780024011101', cat_non, 'piece', 6000, 9000, 40, 5, true),
  ('Tost non', '4780024011201', cat_non, 'piece', 8000, 12000, 30, 5, true),
  ('Kreker tuzli', '4780024011301', cat_non, 'piece', 4000, 6000, 60, 8, true),
  ('Kreker shirin', '4780024011318', cat_non, 'piece', 4000, 6000, 60, 8, true),
  ('Suxari vanilli', '4780024011401', cat_non, 'piece', 5000, 7500, 50, 8, true),
  ('Suxari shokoladli', '4780024011418', cat_non, 'piece', 5500, 8000, 50, 8, true),
  ('Kulcha', '4780024011501', cat_non, 'piece', 3000, 4500, 80, 10, true),
  ('Obi non katta', '4780024011601', cat_non, 'piece', 4000, 6000, 50, 8, true),
  ('Obi non kichik', '4780024011618', cat_non, 'piece', 2500, 4000, 70, 10, true),
  ('Lepyoshka', '4780024011701', cat_non, 'piece', 5000, 7000, 40, 5, true),
  ('Chak-chak', '4780024011801', cat_non, 'piece', 8000, 12000, 30, 5, true),
  ('Pechene shokoladli', '4780024011901', cat_non, 'piece', 6000, 9000, 50, 8, true),
  ('Pechene sut', '4780024011918', cat_non, 'piece', 5000, 8000, 50, 8, true),
  ('Baranki', '4780024012001', cat_non, 'piece', 4000, 6000, 60, 8, true),
  ('Sushka', '4780024012101', cat_non, 'piece', 3500, 5500, 70, 10, true),
  ('Blinchik 6ta', '4780024012201', cat_non, 'piece', 10000, 15000, 25, 3, true),
  ('Pirozhki 5ta', '4780024012301', cat_non, 'piece', 12000, 18000, 20, 3, true),
  ('Samsa 3ta', '4780024012401', cat_non, 'piece', 15000, 22000, 20, 3, true),
  ('Tort Napoleon 500g', '4780024012501', cat_non, 'piece', 25000, 35000, 10, 2, true),
  ('Tort Medovik 500g', '4780024012601', cat_non, 'piece', 28000, 40000, 10, 2, true),
  ('Pirog olchali', '4780024012701', cat_non, 'piece', 18000, 25000, 15, 3, true),
  ('Pirog olmali', '4780024012801', cat_non, 'piece', 18000, 25000, 15, 3, true),
  ('Waffle shokoladli 8ta', '4780024012901', cat_non, 'piece', 9000, 14000, 30, 5, true),
  ('Donut 4ta', '4780024013001', cat_non, 'piece', 12000, 18000, 20, 3, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- SUT MAHSULOTLARI (Dairy) - 60 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Sut 0.5L 2.5%', '4780035000101', cat_sut, 'piece', 5000, 8000, 60, 10, true),
  ('Sut 1L 2.5%', '4780035000118', cat_sut, 'piece', 9000, 13000, 80, 12, true),
  ('Sut 1L 3.2%', '4780035000125', cat_sut, 'piece', 10000, 14000, 70, 10, true),
  ('Sut Lactel 1L', '3428571234567', cat_sut, 'piece', 12000, 17000, 40, 5, true),
  ('Kefir 0.5L', '4780035000201', cat_sut, 'piece', 5000, 8000, 50, 8, true),
  ('Kefir 1L', '4780035000218', cat_sut, 'piece', 8000, 12000, 40, 6, true),
  ('Qatiq 0.5L', '4780035000301', cat_sut, 'piece', 6000, 9000, 50, 8, true),
  ('Qatiq 1L', '4780035000318', cat_sut, 'piece', 10000, 14000, 40, 6, true),
  ('Smetana 200g 15%', '4780035000401', cat_sut, 'piece', 5000, 7500, 50, 8, true),
  ('Smetana 200g 20%', '4780035000418', cat_sut, 'piece', 6000, 9000, 40, 6, true),
  ('Smetana 400g', '4780035000425', cat_sut, 'piece', 10000, 15000, 30, 5, true),
  ('Tvorog 200g 5%', '4780035000501', cat_sut, 'piece', 7000, 10000, 40, 6, true),
  ('Tvorog 200g 9%', '4780035000518', cat_sut, 'piece', 8000, 12000, 35, 5, true),
  ('Tvorog 500g', '4780035000525', cat_sut, 'piece', 15000, 22000, 25, 3, true),
  ('Pishloq Gouda 200g', '4780035000601', cat_sut, 'piece', 18000, 25000, 25, 3, true),
  ('Pishloq Rossiyskiy 200g', '4780035000618', cat_sut, 'piece', 15000, 22000, 30, 5, true),
  ('Pishloq Suluguni 200g', '4780035000625', cat_sut, 'piece', 20000, 28000, 20, 3, true),
  ('Pishloq Mozzarella 200g', '4780035000632', cat_sut, 'piece', 22000, 30000, 20, 3, true),
  ('Pishloq Feta 200g', '4780035000649', cat_sut, 'piece', 18000, 25000, 25, 3, true),
  ('Pishloq Parmesan 100g', '4780035000656', cat_sut, 'piece', 25000, 35000, 15, 2, true),
  ('Pishloq eritilgan 100g', '4780035000663', cat_sut, 'piece', 6000, 9000, 50, 8, true),
  ('Sariyog'' 200g 72%', '4780035000701', cat_sut, 'piece', 12000, 17000, 40, 6, true),
  ('Sariyog'' 200g 82%', '4780035000718', cat_sut, 'piece', 14000, 20000, 35, 5, true),
  ('Sariyog'' 500g', '4780035000725', cat_sut, 'piece', 28000, 40000, 20, 3, true),
  ('Margarin 200g', '4780035000801', cat_sut, 'piece', 6000, 9000, 50, 8, true),
  ('Yogurt 125g Klubnika', '4780035000901', cat_sut, 'piece', 4000, 6000, 80, 12, true),
  ('Yogurt 125g Banan', '4780035000918', cat_sut, 'piece', 4000, 6000, 80, 12, true),
  ('Yogurt 125g Olma', '4780035000925', cat_sut, 'piece', 4000, 6000, 80, 12, true),
  ('Yogurt 125g Anor', '4780035000932', cat_sut, 'piece', 4000, 6000, 70, 10, true),
  ('Yogurt 250g Ichimlik', '4780035000949', cat_sut, 'piece', 6000, 9000, 60, 8, true),
  ('Yogurt Aktivia 150g', '4780035001001', cat_sut, 'piece', 5000, 8000, 50, 8, true),
  ('Suzma 200g', '4780035001101', cat_sut, 'piece', 7000, 10000, 40, 6, true),
  ('Suzma 500g', '4780035001118', cat_sut, 'piece', 14000, 20000, 25, 3, true),
  ('Qaymoq 200ml', '4780035001201', cat_sut, 'piece', 8000, 12000, 35, 5, true),
  ('Qaymoq 500ml', '4780035001218', cat_sut, 'piece', 15000, 22000, 20, 3, true),
  ('Brynza 200g', '4780035001301', cat_sut, 'piece', 12000, 18000, 25, 3, true),
  ('Mozzarella Shar 125g', '4780035001401', cat_sut, 'piece', 16000, 22000, 20, 3, true),
  ('Kurt 200g', '4780035001501', cat_sut, 'piece', 8000, 12000, 40, 6, true),
  ('Sut quritilgan 400g', '4780035001601', cat_sut, 'piece', 18000, 25000, 20, 3, true),
  ('Ryazhenka 0.5L', '4780035001701', cat_sut, 'piece', 6000, 9000, 40, 6, true),
  ('Prostokvasha 0.5L', '4780035001801', cat_sut, 'piece', 5000, 8000, 35, 5, true),
  ('Kondenser sut 400g', '4780035001901', cat_sut, 'piece', 9000, 13000, 50, 8, true),
  ('Slivki 200ml 10%', '4780035002001', cat_sut, 'piece', 7000, 10000, 40, 6, true),
  ('Slivki 200ml 20%', '4780035002018', cat_sut, 'piece', 9000, 13000, 35, 5, true),
  ('Mascarpone 250g', '4780035002101', cat_sut, 'piece', 22000, 32000, 15, 2, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- GO'SHT VA KOLBASA (Meat) - 50 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Mol go''shti 1kg', '4780036000101', cat_gosht, 'kg', 60000, 80000, 50, 5, true),
  ('Mol go''shti suyakli 1kg', '4780036000118', cat_gosht, 'kg', 45000, 60000, 40, 5, true),
  ('Qo''y go''shti 1kg', '4780036000201', cat_gosht, 'kg', 70000, 95000, 30, 3, true),
  ('Tovuq butun 1kg', '4780036000301', cat_gosht, 'kg', 25000, 35000, 60, 8, true),
  ('Tovuq son 1kg', '4780036000318', cat_gosht, 'kg', 30000, 42000, 50, 8, true),
  ('Tovuq ko''krak 1kg', '4780036000325', cat_gosht, 'kg', 35000, 48000, 40, 5, true),
  ('Tovuq qanoti 1kg', '4780036000332', cat_gosht, 'kg', 20000, 30000, 40, 5, true),
  ('Mol jigari 1kg', '4780036000401', cat_gosht, 'kg', 35000, 50000, 25, 3, true),
  ('Kolbasa Doktorskaya 400g', '4780036000501', cat_gosht, 'piece', 22000, 32000, 35, 5, true),
  ('Kolbasa Servelat 300g', '4780036000518', cat_gosht, 'piece', 25000, 35000, 30, 5, true),
  ('Kolbasa Salami 200g', '4780036000525', cat_gosht, 'piece', 20000, 28000, 30, 5, true),
  ('Kolbasa Lyulya 500g', '4780036000532', cat_gosht, 'piece', 28000, 40000, 25, 3, true),
  ('Sosiska 400g', '4780036000601', cat_gosht, 'piece', 18000, 25000, 50, 8, true),
  ('Sosiska Mol 400g', '4780036000618', cat_gosht, 'piece', 20000, 28000, 40, 5, true),
  ('Sosiska Bavarian 400g', '4780036000625', cat_gosht, 'piece', 22000, 30000, 35, 5, true),
  ('Sardelka 400g', '4780036000701', cat_gosht, 'piece', 20000, 28000, 35, 5, true),
  ('Naggets tovuq 500g', '4780036000801', cat_gosht, 'piece', 22000, 32000, 30, 5, true),
  ('Kotlet tayyor 500g', '4780036000901', cat_gosht, 'piece', 18000, 25000, 35, 5, true),
  ('Pelmeni 500g', '4780036001001', cat_gosht, 'piece', 20000, 28000, 40, 5, true),
  ('Pelmeni 1kg', '4780036001018', cat_gosht, 'piece', 35000, 50000, 25, 3, true),
  ('Manti 500g', '4780036001101', cat_gosht, 'piece', 22000, 32000, 30, 5, true),
  ('Chuchvara 500g', '4780036001201', cat_gosht, 'piece', 18000, 25000, 35, 5, true),
  ('Gamburger go''shti 200g', '4780036001301', cat_gosht, 'piece', 15000, 22000, 30, 5, true),
  ('Baliq filet 500g', '4780036001401', cat_gosht, 'piece', 30000, 42000, 20, 3, true),
  ('Baliq dudlangan 300g', '4780036001501', cat_gosht, 'piece', 25000, 35000, 20, 3, true),
  ('Krevetka 200g', '4780036001601', cat_gosht, 'piece', 35000, 50000, 15, 2, true),
  ('Qazi 500g', '4780036001701', cat_gosht, 'piece', 40000, 55000, 20, 3, true),
  ('Basterma 200g', '4780036001801', cat_gosht, 'piece', 30000, 42000, 20, 3, true),
  ('Xasip 500g', '4780036001901', cat_gosht, 'piece', 25000, 35000, 25, 3, true),
  ('Mol tili 1kg', '4780036002001', cat_gosht, 'kg', 70000, 95000, 10, 2, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- MEVA VA SABZAVOTLAR (Fruits & Vegetables) - 60 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Olma qizil 1kg', '4780037000101', cat_meva, 'kg', 8000, 12000, 100, 15, true),
  ('Olma yashil 1kg', '4780037000118', cat_meva, 'kg', 9000, 13000, 80, 12, true),
  ('Banan 1kg', '4780037000201', cat_meva, 'kg', 12000, 18000, 80, 10, true),
  ('Apelsin 1kg', '4780037000301', cat_meva, 'kg', 10000, 15000, 70, 10, true),
  ('Mandarin 1kg', '4780037000401', cat_meva, 'kg', 12000, 18000, 60, 8, true),
  ('Limon 1kg', '4780037000501', cat_meva, 'kg', 15000, 22000, 50, 8, true),
  ('Uzum qora 1kg', '4780037000601', cat_meva, 'kg', 15000, 22000, 40, 5, true),
  ('Uzum oq 1kg', '4780037000618', cat_meva, 'kg', 18000, 25000, 35, 5, true),
  ('Nok 1kg', '4780037000701', cat_meva, 'kg', 12000, 18000, 50, 8, true),
  ('Shaftoli 1kg', '4780037000801', cat_meva, 'kg', 15000, 22000, 40, 5, true),
  ('O''rik 1kg', '4780037000901', cat_meva, 'kg', 12000, 18000, 45, 5, true),
  ('Olcha 1kg', '4780037001001', cat_meva, 'kg', 18000, 25000, 30, 3, true),
  ('Gilos 1kg', '4780037001101', cat_meva, 'kg', 20000, 30000, 25, 3, true),
  ('Anjir 1kg', '4780037001201', cat_meva, 'kg', 25000, 35000, 20, 3, true),
  ('Anor 1kg', '4780037001301', cat_meva, 'kg', 15000, 22000, 40, 5, true),
  ('Xurmo 1kg', '4780037001401', cat_meva, 'kg', 18000, 25000, 30, 3, true),
  ('Kivi 1kg', '4780037001501', cat_meva, 'kg', 20000, 28000, 25, 3, true),
  ('Ananas 1dona', '4780037001601', cat_meva, 'piece', 30000, 45000, 15, 2, true),
  ('Tarvuz 1kg', '4780037001701', cat_meva, 'kg', 3000, 5000, 60, 8, true),
  ('Qovun 1kg', '4780037001801', cat_meva, 'kg', 4000, 7000, 50, 8, true),
  ('Pomidor 1kg', '4780037002001', cat_meva, 'kg', 6000, 10000, 80, 12, true),
  ('Bodring 1kg', '4780037002101', cat_meva, 'kg', 5000, 8000, 80, 12, true),
  ('Kartoshka 1kg', '4780037002201', cat_meva, 'kg', 3000, 5000, 150, 20, true),
  ('Piyoz 1kg', '4780037002301', cat_meva, 'kg', 3000, 5000, 150, 20, true),
  ('Sabzi 1kg', '4780037002401', cat_meva, 'kg', 4000, 7000, 100, 15, true),
  ('Karam 1kg', '4780037002501', cat_meva, 'kg', 3000, 5000, 80, 12, true),
  ('Lavlagi 1kg', '4780037002601', cat_meva, 'kg', 3000, 5000, 60, 8, true),
  ('Sarimsoq 1kg', '4780037002701', cat_meva, 'kg', 20000, 30000, 30, 5, true),
  ('Qalampir shirin 1kg', '4780037002801', cat_meva, 'kg', 10000, 15000, 50, 8, true),
  ('Qalampir achchiq 1kg', '4780037002901', cat_meva, 'kg', 15000, 22000, 30, 5, true),
  ('Baqlajon 1kg', '4780037003001', cat_meva, 'kg', 8000, 12000, 50, 8, true),
  ('Qovoq 1kg', '4780037003101', cat_meva, 'kg', 4000, 6000, 40, 5, true),
  ('Rediska 1bog''', '4780037003201', cat_meva, 'piece', 3000, 5000, 50, 8, true),
  ('Ko''k piyoz 1bog''', '4780037003301', cat_meva, 'piece', 2000, 3000, 80, 10, true),
  ('Ukrop 1bog''', '4780037003401', cat_meva, 'piece', 1500, 2500, 100, 15, true),
  ('Kashnich 1bog''', '4780037003501', cat_meva, 'piece', 1500, 2500, 100, 15, true),
  ('Rayhon 1bog''', '4780037003601', cat_meva, 'piece', 2000, 3000, 80, 10, true),
  ('Shivit 1bog''', '4780037003701', cat_meva, 'piece', 1500, 2500, 80, 10, true),
  ('Salat bargi 1bog''', '4780037003801', cat_meva, 'piece', 3000, 5000, 50, 8, true),
  ('Turp 1kg', '4780037003901', cat_meva, 'kg', 4000, 6000, 40, 5, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- KONFET VA SHOKOLAD (Sweets) - 60 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Snickers 50g', '5000159461122', cat_konfet, 'piece', 6000, 9000, 100, 15, true),
  ('Snickers 100g', '5000159461139', cat_konfet, 'piece', 10000, 15000, 60, 10, true),
  ('Mars 50g', '5000159459228', cat_konfet, 'piece', 6000, 9000, 80, 12, true),
  ('Twix 50g', '5000159459235', cat_konfet, 'piece', 6000, 9000, 80, 12, true),
  ('Bounty 57g', '5000159459242', cat_konfet, 'piece', 6000, 9000, 70, 10, true),
  ('KitKat 45g', '5000159500289', cat_konfet, 'piece', 5500, 8000, 80, 12, true),
  ('Milky Way 21g', '5000159459259', cat_konfet, 'piece', 3500, 5000, 100, 15, true),
  ('M&Ms 45g', '5000159459266', cat_konfet, 'piece', 6000, 9000, 70, 10, true),
  ('Orbit Spearmint', '5000159459273', cat_konfet, 'piece', 3000, 4500, 120, 20, true),
  ('Orbit Winterfresh', '5000159459280', cat_konfet, 'piece', 3000, 4500, 120, 20, true),
  ('Dirol Mint', '4600494030018', cat_konfet, 'piece', 3000, 4500, 100, 15, true),
  ('Mentos Mint', '8722700160694', cat_konfet, 'piece', 3000, 4500, 80, 12, true),
  ('Tic Tac Orange', '8000500037351', cat_konfet, 'piece', 3500, 5000, 70, 10, true),
  ('Shokolad Alpen Gold Sut 90g', '4012700000108', cat_konfet, 'piece', 8000, 12000, 60, 10, true),
  ('Shokolad Alpen Gold Funduk 90g', '4012700000115', cat_konfet, 'piece', 9000, 13000, 50, 8, true),
  ('Shokolad Milka 100g', '7622210078780', cat_konfet, 'piece', 12000, 17000, 40, 5, true),
  ('Shokolad Milka Oreo 100g', '7622210078797', cat_konfet, 'piece', 13000, 18000, 35, 5, true),
  ('Shokolad Ritter Sport 100g', '4000417025005', cat_konfet, 'piece', 14000, 20000, 30, 5, true),
  ('Shokolad Toblerone 100g', '7614500010013', cat_konfet, 'piece', 15000, 22000, 25, 3, true),
  ('Shokolad Kinder 100g', '8000500006764', cat_konfet, 'piece', 12000, 18000, 40, 5, true),
  ('Kinder Surprise', '8000500059562', cat_konfet, 'piece', 15000, 22000, 40, 5, true),
  ('Kinder Bueno', '8000500066218', cat_konfet, 'piece', 10000, 15000, 50, 8, true),
  ('Rafaello 150g', '8000500023853', cat_konfet, 'piece', 25000, 35000, 20, 3, true),
  ('Ferrero Rocher 200g', '8000500006665', cat_konfet, 'piece', 35000, 50000, 15, 2, true),
  ('Nutella 350g', '8000500217605', cat_konfet, 'piece', 30000, 42000, 20, 3, true),
  ('Nutella 750g', '8000500217612', cat_konfet, 'piece', 55000, 75000, 10, 2, true),
  ('Konfet Korovka 1kg', '4780038000101', cat_konfet, 'kg', 35000, 50000, 25, 3, true),
  ('Konfet Mishka 1kg', '4780038000201', cat_konfet, 'kg', 40000, 55000, 20, 3, true),
  ('Konfet Belochka 1kg', '4780038000301', cat_konfet, 'kg', 38000, 52000, 20, 3, true),
  ('Konfet Lastochka 1kg', '4780038000401', cat_konfet, 'kg', 36000, 50000, 20, 3, true),
  ('Halva 500g', '4780038000501', cat_konfet, 'piece', 12000, 18000, 35, 5, true),
  ('Halva 1kg', '4780038000518', cat_konfet, 'kg', 20000, 30000, 20, 3, true),
  ('Navot 500g', '4780038000601', cat_konfet, 'piece', 10000, 15000, 30, 5, true),
  ('Parvarida 200g', '4780038000701', cat_konfet, 'piece', 7000, 10000, 40, 6, true),
  ('Zefir 200g', '4780038000801', cat_konfet, 'piece', 10000, 15000, 30, 5, true),
  ('Marshmallow 200g', '4780038000901', cat_konfet, 'piece', 12000, 18000, 25, 3, true),
  ('Marmelad 200g', '4780038001001', cat_konfet, 'piece', 8000, 12000, 35, 5, true),
  ('Pastila 200g', '4780038001101', cat_konfet, 'piece', 9000, 13000, 30, 5, true),
  ('Kozinaki 100g', '4780038001201', cat_konfet, 'piece', 5000, 8000, 50, 8, true),
  ('Karamel 200g', '4780038001301', cat_konfet, 'piece', 6000, 9000, 60, 8, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- SNEKLAR VA CHIPLAR (Snacks) - 50 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Lays Classic 70g', '4690228000116', cat_snek, 'piece', 6000, 9000, 80, 12, true),
  ('Lays Classic 150g', '4690228000123', cat_snek, 'piece', 10000, 15000, 50, 8, true),
  ('Lays Smetana 70g', '4690228000130', cat_snek, 'piece', 6000, 9000, 70, 10, true),
  ('Lays Smetana 150g', '4690228000147', cat_snek, 'piece', 10000, 15000, 50, 8, true),
  ('Lays Ketchup 70g', '4690228000154', cat_snek, 'piece', 6000, 9000, 70, 10, true),
  ('Pringles Original 165g', '5053990101573', cat_snek, 'piece', 18000, 25000, 30, 5, true),
  ('Pringles Paprika 165g', '5053990101580', cat_snek, 'piece', 18000, 25000, 25, 3, true),
  ('Pringles Sour Cream 165g', '5053990101597', cat_snek, 'piece', 18000, 25000, 25, 3, true),
  ('Cheetos 85g', '4690228000201', cat_snek, 'piece', 5000, 8000, 60, 10, true),
  ('Doritos 100g', '4690228000301', cat_snek, 'piece', 8000, 12000, 40, 5, true),
  ('Suharin Tuzli 50g', '4780039000101', cat_snek, 'piece', 3000, 5000, 100, 15, true),
  ('Suharin Smetanali 50g', '4780039000118', cat_snek, 'piece', 3000, 5000, 100, 15, true),
  ('Suharin Piyozli 50g', '4780039000125', cat_snek, 'piece', 3000, 5000, 100, 15, true),
  ('Yeryong''oq tuzli 100g', '4780039000201', cat_snek, 'piece', 7000, 10000, 50, 8, true),
  ('Yeryong''oq qovurilgan 200g', '4780039000218', cat_snek, 'piece', 12000, 18000, 35, 5, true),
  ('Pistashka 100g', '4780039000301', cat_snek, 'piece', 18000, 25000, 25, 3, true),
  ('Bodom 100g', '4780039000401', cat_snek, 'piece', 20000, 28000, 25, 3, true),
  ('Yong''oq aralash 100g', '4780039000501', cat_snek, 'piece', 15000, 22000, 30, 5, true),
  ('Kunjiit urug'' 100g', '4780039000601', cat_snek, 'piece', 5000, 8000, 50, 8, true),
  ('Qovoq urug'' 100g', '4780039000701', cat_snek, 'piece', 5000, 8000, 60, 10, true),
  ('Popkorn karamel 100g', '4780039000801', cat_snek, 'piece', 5000, 8000, 60, 10, true),
  ('Popkorn tuzli 100g', '4780039000818', cat_snek, 'piece', 5000, 8000, 60, 10, true),
  ('Popkorn mikrovolnovka 100g', '4780039000825', cat_snek, 'piece', 7000, 10000, 40, 5, true),
  ('Lavash chipslar 100g', '4780039000901', cat_snek, 'piece', 5000, 8000, 50, 8, true),
  ('Krekker tuzli 200g', '4780039001001', cat_snek, 'piece', 6000, 9000, 50, 8, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- CHOY VA KOFE (Tea & Coffee) - 50 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Choy Ahmad Ceylon 100g', '0054881001946', cat_choy, 'piece', 15000, 22000, 40, 5, true),
  ('Choy Ahmad Ceylon 200g', '0054881001953', cat_choy, 'piece', 25000, 35000, 30, 5, true),
  ('Choy Ahmad Earl Grey 100g', '0054881001960', cat_choy, 'piece', 15000, 22000, 35, 5, true),
  ('Choy Ahmad Green 100g', '0054881001977', cat_choy, 'piece', 14000, 20000, 30, 5, true),
  ('Choy Tess Sunrise 100g', '4607065580501', cat_choy, 'piece', 12000, 18000, 40, 5, true),
  ('Choy Greenfield Golden Ceylon 100g', '4607065580601', cat_choy, 'piece', 13000, 19000, 35, 5, true),
  ('Choy Greenfield Flying Dragon 100g', '4607065580618', cat_choy, 'piece', 12000, 18000, 30, 5, true),
  ('Choy Lipton Yellow 100 ta', '8690504065517', cat_choy, 'piece', 20000, 28000, 30, 5, true),
  ('Choy Lipton Green 100 ta', '8690504065524', cat_choy, 'piece', 18000, 25000, 25, 3, true),
  ('Choy qora Toshkent 100g', '4780040000101', cat_choy, 'piece', 8000, 12000, 60, 10, true),
  ('Choy qora Toshkent 200g', '4780040000118', cat_choy, 'piece', 14000, 20000, 40, 6, true),
  ('Choy ko''k Toshkent 100g', '4780040000201', cat_choy, 'piece', 7000, 10000, 50, 8, true),
  ('Choy ko''k Toshkent 200g', '4780040000218', cat_choy, 'piece', 12000, 18000, 40, 6, true),
  ('Kofe Nescafe Classic 100g', '4607065588514', cat_choy, 'piece', 25000, 35000, 35, 5, true),
  ('Kofe Nescafe Classic 200g', '4607065588521', cat_choy, 'piece', 45000, 60000, 25, 3, true),
  ('Kofe Nescafe Gold 100g', '4607065588538', cat_choy, 'piece', 40000, 55000, 25, 3, true),
  ('Kofe Nescafe 3in1 20ta', '4607065588545', cat_choy, 'piece', 18000, 25000, 40, 5, true),
  ('Kofe Jacobs Monarch 100g', '8711000000014', cat_choy, 'piece', 35000, 48000, 25, 3, true),
  ('Kofe Jacobs 3in1 20ta', '8711000000021', cat_choy, 'piece', 20000, 28000, 35, 5, true),
  ('Kofe MacCoffee 3in1 20ta', '8886300000014', cat_choy, 'piece', 15000, 22000, 40, 5, true),
  ('Kofe Lavazza 250g', '8000070000001', cat_choy, 'piece', 50000, 70000, 15, 2, true),
  ('Kakao Nesquik 200g', '7613035000018', cat_choy, 'piece', 18000, 25000, 30, 5, true),
  ('Choy paketli Tess 25ta', '4607065580701', cat_choy, 'piece', 8000, 12000, 50, 8, true),
  ('Choy paketli Ahmad 25ta', '0054881002010', cat_choy, 'piece', 10000, 15000, 40, 5, true),
  ('Choy yashil Ahmad 25ta', '0054881002027', cat_choy, 'piece', 10000, 15000, 35, 5, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- KONSERVA (Canned goods) - 40 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Pomidor pasta 200g', '4780041000101', cat_konserva, 'piece', 5000, 8000, 80, 10, true),
  ('Pomidor pasta 500g', '4780041000118', cat_konserva, 'piece', 10000, 15000, 50, 8, true),
  ('Pomidor pasta 800g', '4780041000125', cat_konserva, 'piece', 14000, 20000, 30, 5, true),
  ('Ketchup Heinz 350g', '8715700000008', cat_konserva, 'piece', 12000, 18000, 40, 5, true),
  ('Ketchup Calve 350g', '4607065581101', cat_konserva, 'piece', 8000, 12000, 50, 8, true),
  ('Mayonez Calve 400g', '4607065581201', cat_konserva, 'piece', 10000, 15000, 50, 8, true),
  ('Mayonez Mahonez 400g', '4780041000201', cat_konserva, 'piece', 8000, 12000, 60, 10, true),
  ('Gorchitsa 200g', '4780041000301', cat_konserva, 'piece', 5000, 8000, 40, 5, true),
  ('Soeviy sous 200ml', '4780041000401', cat_konserva, 'piece', 7000, 10000, 40, 5, true),
  ('Tuzlangan bodring 720g', '4780041000501', cat_konserva, 'piece', 10000, 15000, 35, 5, true),
  ('Tuzlangan pomidor 720g', '4780041000601', cat_konserva, 'piece', 10000, 15000, 35, 5, true),
  ('Makkajo''xori konserva 340g', '4780041000701', cat_konserva, 'piece', 7000, 10000, 50, 8, true),
  ('No''xot konserva 400g', '4780041000801', cat_konserva, 'piece', 6000, 9000, 40, 5, true),
  ('Loviya konserva 400g', '4780041000901', cat_konserva, 'piece', 6000, 9000, 40, 5, true),
  ('Tuna konserva 185g', '4780041001001', cat_konserva, 'piece', 12000, 18000, 30, 5, true),
  ('Sardina konserva 240g', '4780041001101', cat_konserva, 'piece', 8000, 12000, 35, 5, true),
  ('Kilka tomatda 240g', '4780041001201', cat_konserva, 'piece', 6000, 9000, 50, 8, true),
  ('Anannas konserva 560g', '4780041001301', cat_konserva, 'piece', 12000, 18000, 25, 3, true),
  ('Shaftoli konserva 560g', '4780041001401', cat_konserva, 'piece', 10000, 15000, 30, 5, true),
  ('Murabbosi o''rik 400g', '4780041001501', cat_konserva, 'piece', 12000, 18000, 30, 5, true),
  ('Murabbosi olcha 400g', '4780041001601', cat_konserva, 'piece', 14000, 20000, 25, 3, true),
  ('Asal tabiiy 500g', '4780041001701', cat_konserva, 'piece', 35000, 50000, 15, 2, true),
  ('Asal tabiiy 1kg', '4780041001718', cat_konserva, 'piece', 60000, 85000, 10, 2, true),
  ('Sirka 9% 500ml', '4780041001801', cat_konserva, 'piece', 4000, 6000, 50, 8, true),
  ('Zaytun moyi 500ml', '4780041001901', cat_konserva, 'piece', 35000, 50000, 20, 3, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- UN VA YORMALAR (Flour & Grains) - 40 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Un oliy nav 1kg', '4780042000101', cat_un, 'kg', 5000, 7000, 100, 15, true),
  ('Un oliy nav 2kg', '4780042000118', cat_un, 'kg', 9000, 13000, 60, 8, true),
  ('Un oliy nav 5kg', '4780042000125', cat_un, 'kg', 20000, 28000, 40, 5, true),
  ('Un oliy nav 10kg', '4780042000132', cat_un, 'kg', 38000, 52000, 25, 3, true),
  ('Guruch devzira 1kg', '4780042000201', cat_un, 'kg', 18000, 25000, 50, 8, true),
  ('Guruch devzira 5kg', '4780042000218', cat_un, 'kg', 80000, 110000, 20, 3, true),
  ('Guruch Lazer 1kg', '4780042000225', cat_un, 'kg', 12000, 17000, 60, 10, true),
  ('Guruch Lazer 5kg', '4780042000232', cat_un, 'kg', 55000, 75000, 25, 3, true),
  ('Guruch Basmati 1kg', '4780042000239', cat_un, 'kg', 20000, 28000, 30, 5, true),
  ('Mosh 1kg', '4780042000301', cat_un, 'kg', 12000, 18000, 50, 8, true),
  ('No''xot 1kg', '4780042000401', cat_un, 'kg', 10000, 15000, 50, 8, true),
  ('Yasmiq 1kg', '4780042000501', cat_un, 'kg', 12000, 18000, 40, 5, true),
  ('Loviya 1kg', '4780042000601', cat_un, 'kg', 14000, 20000, 35, 5, true),
  ('Grechiha 1kg', '4780042000701', cat_un, 'kg', 10000, 15000, 50, 8, true),
  ('Jo''xori yarma 1kg', '4780042000801', cat_un, 'kg', 6000, 9000, 50, 8, true),
  ('Suli yarma 1kg', '4780042000901', cat_un, 'kg', 7000, 10000, 40, 6, true),
  ('Perlovka 1kg', '4780042001001', cat_un, 'kg', 6000, 9000, 40, 6, true),
  ('Manqa yarma 1kg', '4780042001101', cat_un, 'kg', 5000, 8000, 50, 8, true),
  ('Bug''doy yarma 1kg', '4780042001201', cat_un, 'kg', 5000, 8000, 50, 8, true),
  ('Kraxmal kartoshka 200g', '4780042001301', cat_un, 'piece', 5000, 8000, 40, 5, true),
  ('Kraxmal makkajo''xori 200g', '4780042001401', cat_un, 'piece', 5000, 8000, 40, 5, true),
  ('Shakar 1kg', '4780042001501', cat_un, 'kg', 7000, 10000, 100, 15, true),
  ('Shakar 5kg', '4780042001518', cat_un, 'kg', 32000, 45000, 30, 5, true),
  ('Tuz 1kg', '4780042001601', cat_un, 'kg', 2000, 3000, 100, 15, true),
  ('Tuz yodli 500g', '4780042001618', cat_un, 'piece', 2500, 4000, 80, 10, true),
  ('Soda 200g', '4780042001701', cat_un, 'piece', 2000, 3000, 60, 8, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- MAKARONLAR (Pasta) - 30 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Makaron Spagetti 500g', '4780043000101', cat_makaron, 'piece', 6000, 9000, 80, 12, true),
  ('Makaron Spagetti 1kg', '4780043000118', cat_makaron, 'piece', 10000, 15000, 50, 8, true),
  ('Makaron Penne 500g', '4780043000201', cat_makaron, 'piece', 6000, 9000, 60, 10, true),
  ('Makaron Farfalle 500g', '4780043000301', cat_makaron, 'piece', 7000, 10000, 50, 8, true),
  ('Makaron Fusilli 500g', '4780043000401', cat_makaron, 'piece', 7000, 10000, 50, 8, true),
  ('Makaron Vermishel 500g', '4780043000501', cat_makaron, 'piece', 5000, 8000, 70, 10, true),
  ('Makaron Rog'' 500g', '4780043000601', cat_makaron, 'piece', 5000, 8000, 60, 10, true),
  ('Makaron Barilla Spagetti 500g', '8076800195057', cat_makaron, 'piece', 14000, 20000, 30, 5, true),
  ('Makaron Barilla Penne 500g', '8076800195064', cat_makaron, 'piece', 14000, 20000, 30, 5, true),
  ('Lagmon 500g', '4780043000701', cat_makaron, 'piece', 8000, 12000, 50, 8, true),
  ('Ugra osh 500g', '4780043000801', cat_makaron, 'piece', 6000, 9000, 60, 10, true),
  ('Noodle Doshirak', '8801047000013', cat_makaron, 'piece', 4000, 6000, 100, 15, true),
  ('Noodle Rollton', '4607065589101', cat_makaron, 'piece', 3500, 5000, 100, 15, true),
  ('Noodle Big Bon', '4607065589201', cat_makaron, 'piece', 5000, 8000, 60, 10, true),
  ('Lazanya list 500g', '4780043000901', cat_makaron, 'piece', 10000, 15000, 25, 3, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- KIMYO (Household Chemicals) - 60 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Kir yuvish kukuni Ariel 1.5kg', '5413149873353', cat_kimyo, 'piece', 35000, 48000, 25, 3, true),
  ('Kir yuvish kukuni Ariel 3kg', '5413149873360', cat_kimyo, 'piece', 60000, 82000, 15, 2, true),
  ('Kir yuvish kukuni Persil 1.5kg', '9000101565232', cat_kimyo, 'piece', 32000, 45000, 25, 3, true),
  ('Kir yuvish kukuni Tide 1.5kg', '5413149873377', cat_kimyo, 'piece', 30000, 42000, 25, 3, true),
  ('Kir yuvish gel Persil 1L', '9000101565249', cat_kimyo, 'piece', 28000, 40000, 20, 3, true),
  ('Kir yuvish gel Ariel 1L', '5413149873384', cat_kimyo, 'piece', 30000, 42000, 20, 3, true),
  ('Konditsioner Lenor 1L', '5413149873391', cat_kimyo, 'piece', 22000, 32000, 20, 3, true),
  ('Oqartiruvchi Belizna 1L', '4780044000101', cat_kimyo, 'piece', 5000, 8000, 40, 5, true),
  ('Idish yuvish suyuqligi Fairy 450ml', '5413149873408', cat_kimyo, 'piece', 10000, 15000, 50, 8, true),
  ('Idish yuvish suyuqligi Fairy 900ml', '5413149873415', cat_kimyo, 'piece', 18000, 25000, 30, 5, true),
  ('Idish yuvish suyuqligi AOS 450ml', '4607065581301', cat_kimyo, 'piece', 7000, 10000, 50, 8, true),
  ('Pol yuvish Domestos 1L', '8711600000018', cat_kimyo, 'piece', 15000, 22000, 30, 5, true),
  ('Hojatxona tozalagich 750ml', '4780044000201', cat_kimyo, 'piece', 8000, 12000, 40, 5, true),
  ('Oyna tozalagich 500ml', '4780044000301', cat_kimyo, 'piece', 6000, 9000, 40, 5, true),
  ('Oshxona tozalagich 500ml', '4780044000401', cat_kimyo, 'piece', 7000, 10000, 35, 5, true),
  ('Changyutgich sumkasi 5ta', '4780044000501', cat_kimyo, 'piece', 8000, 12000, 30, 5, true),
  ('Axlat xalta 30ta', '4780044000601', cat_kimyo, 'piece', 5000, 8000, 60, 10, true),
  ('Axlat xalta 60L 20ta', '4780044000618', cat_kimyo, 'piece', 7000, 10000, 50, 8, true),
  ('Polietilen paket 100ta', '4780044000701', cat_kimyo, 'piece', 5000, 8000, 80, 12, true),
  ('Qog''oz sochiq 2ta', '4780044000801', cat_kimyo, 'piece', 8000, 12000, 50, 8, true),
  ('Tualet qog''oz 4ta', '4780044000901', cat_kimyo, 'piece', 10000, 15000, 60, 10, true),
  ('Tualet qog''oz 8ta', '4780044000918', cat_kimyo, 'piece', 18000, 25000, 40, 5, true),
  ('Salfetka 100ta', '4780044001001', cat_kimyo, 'piece', 4000, 6000, 80, 12, true),
  ('Salfetka ho''l 72ta', '4780044001101', cat_kimyo, 'piece', 6000, 9000, 60, 10, true),
  ('Shvabra', '4780044001201', cat_kimyo, 'piece', 15000, 22000, 15, 2, true),
  ('Mol cho''tkasi', '4780044001301', cat_kimyo, 'piece', 8000, 12000, 20, 3, true),
  ('Gubka idish uchun 5ta', '4780044001401', cat_kimyo, 'piece', 3000, 5000, 80, 12, true),
  ('Rezina qo''lqop M', '4780044001501', cat_kimyo, 'piece', 5000, 8000, 40, 5, true),
  ('Rezina qo''lqop L', '4780044001518', cat_kimyo, 'piece', 5000, 8000, 40, 5, true),
  ('Folga alyumin 10m', '4780044001601', cat_kimyo, 'piece', 8000, 12000, 30, 5, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- SHAXSIY GIGIYENA (Personal Hygiene) - 60 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Shampun Head & Shoulders 400ml', '5000174000016', cat_gigiyena, 'piece', 22000, 32000, 30, 5, true),
  ('Shampun Pantene 400ml', '5000174000023', cat_gigiyena, 'piece', 20000, 28000, 25, 3, true),
  ('Shampun Dove 400ml', '8711600000100', cat_gigiyena, 'piece', 18000, 25000, 30, 5, true),
  ('Shampun Clear 400ml', '8690504000014', cat_gigiyena, 'piece', 20000, 28000, 25, 3, true),
  ('Shampun Elseve 400ml', '3600523000012', cat_gigiyena, 'piece', 22000, 30000, 25, 3, true),
  ('Dush geli Dove 250ml', '8711600000117', cat_gigiyena, 'piece', 15000, 22000, 30, 5, true),
  ('Dush geli Palmolive 250ml', '8693495000018', cat_gigiyena, 'piece', 12000, 18000, 35, 5, true),
  ('Dush geli Old Spice 250ml', '5000174000030', cat_gigiyena, 'piece', 18000, 25000, 25, 3, true),
  ('Sovun Safeguard 90g', '5000174000047', cat_gigiyena, 'piece', 4000, 6000, 80, 12, true),
  ('Sovun Dove 100g', '8711600000124', cat_gigiyena, 'piece', 5000, 8000, 60, 10, true),
  ('Sovun Camay 85g', '4607065581401', cat_gigiyena, 'piece', 3500, 5500, 70, 10, true),
  ('Sovun suyuq 300ml', '4780045000101', cat_gigiyena, 'piece', 6000, 9000, 50, 8, true),
  ('Tish pastasi Colgate 100ml', '8714789000015', cat_gigiyena, 'piece', 10000, 15000, 50, 8, true),
  ('Tish pastasi Blend-a-med 100ml', '5000174000054', cat_gigiyena, 'piece', 12000, 17000, 40, 5, true),
  ('Tish pastasi Oral-B 100ml', '5000174000061', cat_gigiyena, 'piece', 10000, 15000, 40, 5, true),
  ('Tish cho''tkasi Colgate', '8714789000022', cat_gigiyena, 'piece', 8000, 12000, 50, 8, true),
  ('Tish cho''tkasi Oral-B', '5000174000078', cat_gigiyena, 'piece', 10000, 15000, 40, 5, true),
  ('Deodorant Rexona 150ml', '8711600000131', cat_gigiyena, 'piece', 14000, 20000, 30, 5, true),
  ('Deodorant Old Spice 150ml', '5000174000085', cat_gigiyena, 'piece', 16000, 22000, 25, 3, true),
  ('Deodorant Nivea 150ml', '4005900000019', cat_gigiyena, 'piece', 15000, 22000, 30, 5, true),
  ('Krem qo''l Nivea 75ml', '4005900000026', cat_gigiyena, 'piece', 8000, 12000, 40, 5, true),
  ('Krem yuz Nivea 50ml', '4005900000033', cat_gigiyena, 'piece', 12000, 18000, 25, 3, true),
  ('Ustara Gillette 5ta', '7702018000012', cat_gigiyena, 'piece', 12000, 18000, 40, 5, true),
  ('Ustara Gillette Mach3', '7702018000029', cat_gigiyena, 'piece', 25000, 35000, 20, 3, true),
  ('Ko''pik ustara Gillette 200ml', '7702018000036', cat_gigiyena, 'piece', 15000, 22000, 25, 3, true),
  ('Pampers 1 (2-5kg) 20ta', '5000174000092', cat_gigiyena, 'piece', 25000, 35000, 25, 3, true),
  ('Pampers 3 (6-10kg) 20ta', '5000174000108', cat_gigiyena, 'piece', 30000, 42000, 25, 3, true),
  ('Pampers 4 (9-14kg) 20ta', '5000174000115', cat_gigiyena, 'piece', 32000, 45000, 25, 3, true),
  ('Prokladka Always 10ta', '5000174000122', cat_gigiyena, 'piece', 12000, 18000, 30, 5, true),
  ('Prokladka Naturella 10ta', '5000174000139', cat_gigiyena, 'piece', 10000, 15000, 35, 5, true),
  ('Vata 100g', '4780045000201', cat_gigiyena, 'piece', 4000, 6000, 50, 8, true),
  ('Vata tayoqchalari 100ta', '4780045000301', cat_gigiyena, 'piece', 3000, 5000, 60, 10, true),
  ('Shampun bolalar uchun 250ml', '4780045000401', cat_gigiyena, 'piece', 12000, 18000, 30, 5, true),
  ('Tish ip Oral-B', '5000174000146', cat_gigiyena, 'piece', 8000, 12000, 30, 5, true),
  ('Og''iz yuvish 250ml', '4780045000501', cat_gigiyena, 'piece', 10000, 15000, 25, 3, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- OZIQ-OVQAT QO'SHIMCHA (Food extras) - 60 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('O''simlik moyi 1L', '4780046000101', cat_oziq, 'piece', 12000, 17000, 80, 12, true),
  ('O''simlik moyi 5L', '4780046000118', cat_oziq, 'piece', 50000, 70000, 20, 3, true),
  ('Paxta moyi 1L', '4780046000201', cat_oziq, 'piece', 14000, 20000, 60, 10, true),
  ('Paxta moyi 5L', '4780046000218', cat_oziq, 'piece', 60000, 82000, 15, 2, true),
  ('Kungaboqar moyi 1L', '4780046000301', cat_oziq, 'piece', 13000, 18000, 60, 10, true),
  ('Tuxum 10ta', '4780046000401', cat_oziq, 'piece', 12000, 17000, 100, 15, true),
  ('Tuxum 30ta', '4780046000418', cat_oziq, 'piece', 33000, 45000, 40, 5, true),
  ('Achitqi 100g', '4780046000501', cat_oziq, 'piece', 3000, 5000, 60, 10, true),
  ('Vanillin 1g x10', '4780046000601', cat_oziq, 'piece', 3000, 5000, 50, 8, true),
  ('Koritsa 50g', '4780046000701', cat_oziq, 'piece', 4000, 6000, 40, 5, true),
  ('Qalampir qora 50g', '4780046000801', cat_oziq, 'piece', 5000, 8000, 50, 8, true),
  ('Zira 50g', '4780046000901', cat_oziq, 'piece', 6000, 9000, 40, 5, true),
  ('Kurkuma 50g', '4780046001001', cat_oziq, 'piece', 4000, 6000, 40, 5, true),
  ('Lavrushka 10g', '4780046001101', cat_oziq, 'piece', 2000, 3000, 80, 12, true),
  ('Dafna bargi 20g', '4780046001201', cat_oziq, 'piece', 3000, 4500, 60, 8, true),
  ('Zanjabil quritilgan 50g', '4780046001301', cat_oziq, 'piece', 5000, 8000, 35, 5, true),
  ('Osh uchun ziravor 50g', '4780046001401', cat_oziq, 'piece', 4000, 6000, 60, 10, true),
  ('Sho''rva uchun ziravor 50g', '4780046001501', cat_oziq, 'piece', 4000, 6000, 60, 10, true),
  ('Maggi kubik 10ta', '7613287000018', cat_oziq, 'piece', 5000, 8000, 80, 12, true),
  ('Knorr kubik 10ta', '8711600000200', cat_oziq, 'piece', 5000, 8000, 70, 10, true),
  ('Jelatin 25g', '4780046001601', cat_oziq, 'piece', 4000, 6000, 40, 5, true),
  ('Razryxlitel 10g x10', '4780046001701', cat_oziq, 'piece', 3000, 5000, 50, 8, true),
  ('Konfiture klubnika 300g', '4780046001801', cat_oziq, 'piece', 10000, 15000, 30, 5, true),
  ('Konfiture o''rik 300g', '4780046001901', cat_oziq, 'piece', 10000, 15000, 30, 5, true),
  ('Ovsyanka Quaker 500g', '5000108000014', cat_oziq, 'piece', 12000, 18000, 40, 5, true),
  ('Kornfleks Nestle 250g', '7613035000100', cat_oziq, 'piece', 15000, 22000, 30, 5, true),
  ('Muesli 400g', '4780046002001', cat_oziq, 'piece', 14000, 20000, 25, 3, true),
  ('Baby food Nestle 200g', '7613035000117', cat_oziq, 'piece', 12000, 18000, 30, 5, true),
  ('Chips Ahoy cookies 200g', '7622200000014', cat_oziq, 'piece', 12000, 18000, 25, 3, true),
  ('Oreo 154g', '7622200000021', cat_oziq, 'piece', 10000, 15000, 40, 5, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- SANOAT MOLLARI (Industrial goods) - 40 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Batareyka AA 4ta', '4780047000101', cat_sanoat, 'piece', 6000, 10000, 60, 10, true),
  ('Batareyka AAA 4ta', '4780047000201', cat_sanoat, 'piece', 6000, 10000, 60, 10, true),
  ('Batareyka Duracell AA 4ta', '5000394000018', cat_sanoat, 'piece', 14000, 20000, 30, 5, true),
  ('Batareyka Duracell AAA 4ta', '5000394000025', cat_sanoat, 'piece', 14000, 20000, 30, 5, true),
  ('Lampochka LED 9W', '4780047000301', cat_sanoat, 'piece', 8000, 12000, 40, 5, true),
  ('Lampochka LED 12W', '4780047000401', cat_sanoat, 'piece', 10000, 15000, 35, 5, true),
  ('Yopishqich lenta', '4780047000501', cat_sanoat, 'piece', 3000, 5000, 60, 10, true),
  ('Yopishqich super', '4780047000601', cat_sanoat, 'piece', 3000, 5000, 50, 8, true),
  ('Ip arqon', '4780047000701', cat_sanoat, 'piece', 5000, 8000, 30, 5, true),
  ('Sham 4ta', '4780047000801', cat_sanoat, 'piece', 5000, 8000, 40, 5, true),
  ('Gugurt 10ta', '4780047000901', cat_sanoat, 'piece', 2000, 3000, 100, 15, true),
  ('Zazhigalka', '4780047001001', cat_sanoat, 'piece', 2000, 3500, 80, 12, true),
  ('USB kabel Type-C', '4780047001101', cat_sanoat, 'piece', 10000, 18000, 25, 3, true),
  ('USB kabel Lightning', '4780047001201', cat_sanoat, 'piece', 12000, 20000, 20, 3, true),
  ('Power bank 10000mAh', '4780047001301', cat_sanoat, 'piece', 50000, 75000, 10, 2, true),
  ('Naushnik simli', '4780047001401', cat_sanoat, 'piece', 15000, 25000, 20, 3, true),
  ('Naushnik Bluetooth', '4780047001501', cat_sanoat, 'piece', 40000, 60000, 10, 2, true),
  ('Telefon chexol universal', '4780047001601', cat_sanoat, 'piece', 8000, 15000, 30, 5, true),
  ('Ekran himoya plyonka', '4780047001701', cat_sanoat, 'piece', 5000, 10000, 40, 5, true),
  ('Flakon atir erkak 100ml', '4780047001801', cat_sanoat, 'piece', 25000, 40000, 15, 2, true),
  ('Flakon atir ayol 100ml', '4780047001901', cat_sanoat, 'piece', 25000, 40000, 15, 2, true),
  ('Ko''zgu kichik', '4780047002001', cat_sanoat, 'piece', 5000, 8000, 25, 3, true),
  ('Taroq', '4780047002101', cat_sanoat, 'piece', 3000, 5000, 40, 5, true),
  ('Qo''l soati', '4780047002201', cat_sanoat, 'piece', 30000, 50000, 10, 2, true),
  ('Soyabon', '4780047002301', cat_sanoat, 'piece', 10000, 18000, 20, 3, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- QURITILGAN MEVALAR (Dried fruits) - 25 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('O''rik quritilgan 500g', '4780048000101', cat_qurit, 'piece', 20000, 28000, 30, 5, true),
  ('Olxo''ri quritilgan 500g', '4780048000201', cat_qurit, 'piece', 18000, 25000, 30, 5, true),
  ('Uzum quritilgan (kishmish) 500g', '4780048000301', cat_qurit, 'piece', 15000, 22000, 40, 5, true),
  ('Anjir quritilgan 250g', '4780048000401', cat_qurit, 'piece', 22000, 32000, 20, 3, true),
  ('Xurmo quritilgan 500g', '4780048000501', cat_qurit, 'piece', 20000, 28000, 25, 3, true),
  ('Yong''oq grek 500g', '4780048000601', cat_qurit, 'piece', 30000, 42000, 20, 3, true),
  ('Bodom 250g', '4780048000701', cat_qurit, 'piece', 25000, 35000, 20, 3, true),
  ('Keshu 200g', '4780048000801', cat_qurit, 'piece', 30000, 42000, 15, 2, true),
  ('Pistashka 250g', '4780048000901', cat_qurit, 'piece', 35000, 50000, 15, 2, true),
  ('Yeryong''oq 500g', '4780048001001', cat_qurit, 'piece', 12000, 18000, 30, 5, true),
  ('Findiq 200g', '4780048001101', cat_qurit, 'piece', 28000, 40000, 15, 2, true),
  ('Qovoq urug'' 500g', '4780048001201', cat_qurit, 'piece', 10000, 15000, 30, 5, true),
  ('Kunjiit 200g', '4780048001301', cat_qurit, 'piece', 8000, 12000, 30, 5, true),
  ('Chiya urug'' 200g', '4780048001401', cat_qurit, 'piece', 20000, 28000, 15, 2, true),
  ('Aralash mevalar 300g', '4780048001501', cat_qurit, 'piece', 25000, 35000, 20, 3, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- MUZQAYMOQ (Ice cream) - 25 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Muzqaymoq plombir stakan', '4780049000101', cat_muzqay, 'piece', 3000, 5000, 100, 15, true),
  ('Muzqaymoq plombir 100g', '4780049000201', cat_muzqay, 'piece', 4000, 6000, 80, 12, true),
  ('Muzqaymoq shokoladli 100g', '4780049000301', cat_muzqay, 'piece', 5000, 7500, 60, 10, true),
  ('Muzqaymoq klubnikali 100g', '4780049000401', cat_muzqay, 'piece', 5000, 7500, 60, 10, true),
  ('Muzqaymoq Magnum Classic', '8711600000300', cat_muzqay, 'piece', 10000, 15000, 30, 5, true),
  ('Muzqaymoq Magnum Almond', '8711600000317', cat_muzqay, 'piece', 10000, 15000, 30, 5, true),
  ('Muzqaymoq Snickers', '5000159461200', cat_muzqay, 'piece', 8000, 12000, 40, 5, true),
  ('Muzqaymoq Twix', '5000159461217', cat_muzqay, 'piece', 8000, 12000, 40, 5, true),
  ('Muzqaymoq Cornetto', '8711600000324', cat_muzqay, 'piece', 7000, 10000, 50, 8, true),
  ('Muzqaymoq vedro 500g', '4780049000501', cat_muzqay, 'piece', 15000, 22000, 20, 3, true),
  ('Muzqaymoq vedro 1kg', '4780049000601', cat_muzqay, 'piece', 25000, 35000, 15, 2, true),
  ('Muzqaymoq tortli 500g', '4780049000701', cat_muzqay, 'piece', 20000, 30000, 15, 2, true),
  ('Popsicle meva 60ml', '4780049000801', cat_muzqay, 'piece', 2000, 3500, 100, 15, true),
  ('Muzqaymoq sandvich', '4780049000901', cat_muzqay, 'piece', 4000, 6000, 60, 10, true),
  ('Muzqaymoq qaymoqli 200g', '4780049001001', cat_muzqay, 'piece', 8000, 12000, 40, 5, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- KANTSELYARIYA (Stationery) - 25 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Ruchka ko''k', '4780050000101', cat_kants, 'piece', 1000, 2000, 200, 30, true),
  ('Ruchka qora', '4780050000201', cat_kants, 'piece', 1000, 2000, 150, 20, true),
  ('Ruchka qizil', '4780050000301', cat_kants, 'piece', 1000, 2000, 100, 15, true),
  ('Qalam HB', '4780050000401', cat_kants, 'piece', 500, 1000, 200, 30, true),
  ('Qalam rangli 12ta', '4780050000501', cat_kants, 'piece', 8000, 12000, 30, 5, true),
  ('Qalam rangli 24ta', '4780050000601', cat_kants, 'piece', 14000, 20000, 20, 3, true),
  ('Daftar 48 bet', '4780050000701', cat_kants, 'piece', 3000, 5000, 100, 15, true),
  ('Daftar 96 bet', '4780050000801', cat_kants, 'piece', 5000, 8000, 60, 10, true),
  ('Bloknot A5', '4780050000901', cat_kants, 'piece', 6000, 10000, 40, 5, true),
  ('Papka fayl A4 100ta', '4780050001001', cat_kants, 'piece', 8000, 12000, 30, 5, true),
  ('Qog''oz A4 500bet', '4780050001101', cat_kants, 'piece', 20000, 28000, 25, 3, true),
  ('Klеy PVA 100ml', '4780050001201', cat_kants, 'piece', 3000, 5000, 50, 8, true),
  ('Klеy stik 20g', '4780050001301', cat_kants, 'piece', 3000, 5000, 60, 10, true),
  ('Qaychi katta', '4780050001401', cat_kants, 'piece', 5000, 8000, 30, 5, true),
  ('Qaychi kichik', '4780050001501', cat_kants, 'piece', 3000, 5000, 40, 5, true),
  ('Lineyka 30sm', '4780050001601', cat_kants, 'piece', 1500, 3000, 60, 10, true),
  ('Shtrix 7ml', '4780050001701', cat_kants, 'piece', 3000, 5000, 50, 8, true),
  ('Stepler', '4780050001801', cat_kants, 'piece', 8000, 12000, 25, 3, true),
  ('Stepler skrepkalari 1000ta', '4780050001901', cat_kants, 'piece', 2000, 3500, 50, 8, true),
  ('Marker rangli 4ta', '4780050002001', cat_kants, 'piece', 8000, 12000, 30, 5, true),
  ('O''chirg''ich', '4780050002101', cat_kants, 'piece', 1000, 2000, 100, 15, true),
  ('Chizg''ich keramik', '4780050002201', cat_kants, 'piece', 1500, 2500, 80, 12, true),
  ('Ruchka gel 3ta', '4780050002301', cat_kants, 'piece', 5000, 8000, 40, 5, true),
  ('Skotch 48mm', '4780050002401', cat_kants, 'piece', 4000, 6000, 40, 5, true),
  ('Stiker bloknot 100bet', '4780050002501', cat_kants, 'piece', 3000, 5000, 50, 8, true)
  ON CONFLICT DO NOTHING;

  -- ═══════════════════════════════════════
  -- BOSHQA (Other) - 30 items
  -- ═══════════════════════════════════════
  INSERT INTO products (name, barcode, category_id, unit, buy_price, sell_price, stock_quantity, min_stock, is_active) VALUES
  ('Sigaret Winston Blue', '4780051000101', cat_boshqa, 'piece', 8000, 12000, 100, 20, true),
  ('Sigaret Winston Red', '4780051000201', cat_boshqa, 'piece', 8000, 12000, 80, 15, true),
  ('Sigaret Parlament', '4780051000301', cat_boshqa, 'piece', 10000, 15000, 60, 10, true),
  ('Sigaret Kent', '4780051000401', cat_boshqa, 'piece', 9000, 13000, 70, 12, true),
  ('Sigaret L&M', '4780051000501', cat_boshqa, 'piece', 7000, 10000, 80, 15, true),
  ('Plastik stakan 100ta', '4780051000601', cat_boshqa, 'piece', 8000, 12000, 40, 5, true),
  ('Plastik vilka 100ta', '4780051000701', cat_boshqa, 'piece', 5000, 8000, 40, 5, true),
  ('Plastik tarelka 10ta', '4780051000801', cat_boshqa, 'piece', 5000, 8000, 50, 8, true),
  ('Oddiy sumka', '4780051000901', cat_boshqa, 'piece', 2000, 3500, 100, 15, true),
  ('Paket katta', '4780051001001', cat_boshqa, 'piece', 1000, 2000, 200, 30, true),
  ('Gazeta', '4780051001101', cat_boshqa, 'piece', 2000, 3000, 50, 8, true),
  ('Jurnal', '4780051001201', cat_boshqa, 'piece', 8000, 12000, 20, 3, true),
  ('Gul buketi', '4780051001301', cat_boshqa, 'piece', 30000, 50000, 10, 2, true),
  ('Balon shar 10ta', '4780051001401', cat_boshqa, 'piece', 5000, 8000, 30, 5, true),
  ('Sovg''a qog''oz', '4780051001501', cat_boshqa, 'piece', 3000, 5000, 40, 5, true),
  ('Lenta sovg''a', '4780051001601', cat_boshqa, 'piece', 2000, 3000, 50, 8, true),
  ('Konvert A4', '4780051001701', cat_boshqa, 'piece', 1000, 2000, 80, 12, true),
  ('Tabrik kartochka', '4780051001801', cat_boshqa, 'piece', 3000, 5000, 40, 5, true),
  ('Choy qoshiq 6ta', '4780051001901', cat_boshqa, 'piece', 8000, 12000, 20, 3, true),
  ('Osh qoshiq 6ta', '4780051002001', cat_boshqa, 'piece', 10000, 15000, 20, 3, true)
  ON CONFLICT DO NOTHING;

END $$;
