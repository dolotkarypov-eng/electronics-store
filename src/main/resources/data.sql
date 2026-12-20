INSERT INTO suppliers (company_name, contact_email) VALUES
 ('TechWorld', 'sales@techworld.kg'),
 ('Digital Asia', 'info@digitalasia.kg'),
 ('GadgetPro', 'hello@gadgetpro.kg');

INSERT INTO products (name, brand, price, quantity, warranty_months, category, description, specs, image_url, supplier_id) VALUES
 ('Gaming Laptop', 'ASUS', 1200.00, 5, 24, 'Ноутбуки',
  'Мощный игровой ноутбук для игр и работы с графикой. Быстрый экран и эффективное охлаждение.',
  'Процессор: Intel Core i7|Видеокарта: NVIDIA RTX 4060 8 ГБ|Оперативная память: 16 ГБ DDR5|Накопитель: SSD 512 ГБ|Экран: 15.6" Full HD 144 Гц',
  '/images/laptop.png', 1),
 ('Smartphone', 'Apple', 800.00, 12, 12, 'Смартфоны',
  'Флагманский смартфон с яркой OLED-матрицей и отличной камерой.',
  'Экран: 6.1" OLED|Память: 128 ГБ|Основная камера: 48 Мп|Процессор: A16 Bionic|Автономность: до 20 часов видео',
  '/images/phone.png', 2),
 ('Wireless Headphones', 'Sony', 150.00, 20, 12, 'Аудио',
  'Беспроводные наушники с активным шумоподавлением и чистым звуком.',
  'Тип: накладные, беспроводные|Шумоподавление: активное|Автономность: до 30 часов|Bluetooth: 5.2|Вес: 250 г',
  '/images/headphones.png', 2),
 ('Wi-Fi Router', 'TP-Link', 67.50, 15, 6, 'Сеть',
  'Быстрый роутер для дома: стабильный Wi-Fi во всех комнатах.',
  'Стандарт: Wi-Fi 6|Скорость: до 3000 Мбит/с|Диапазоны: 2.4 и 5 ГГц|Порты LAN: 4 × Gigabit|Антенны: 6',
  '/images/router.png', 3),
 ('Smart Watch', 'Samsung', 250.00, 8, 12, 'Гаджеты',
  'Умные часы для спорта и повседневной жизни со здоровым датчиками.',
  'Экран: 1.4" AMOLED|Датчики: пульс, кислород, сон|Влагозащита: 5 ATM|Автономность: до 40 часов|GPS: есть',
  '/images/watch.png', 1),
 ('Tablet', 'Xiaomi', 320.00, 0, 12, 'Планшеты',
  'Лёгкий планшет с большим экраном для учёбы, фильмов и игр.',
  'Экран: 11" 2.5K 120 Гц|Память: 128 ГБ|Оперативная память: 8 ГБ|Батарея: 8000 мАч|Камера: 13 Мп',
  '/images/tablet.png', 3);

INSERT INTO customers (full_name, phone, email) VALUES
 ('Dolotbek Karypov', '996700123456', 'dolot@example.com'),
 ('Aizada Test',      '996555987654', NULL);

INSERT INTO orders (customer_id, status, payment_status, card_last4) VALUES (1, 'NEW', 'PAID', '4242');



INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
 (1, 3, 2, 150.00),
 (1, 4, 1,  67.50);