
CREATE DATABASE IF NOT EXISTS ndagani_pos;

USE ndagani_pos;

-- TABLE 1: USERS
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('CASHIER','SUPERVISOR','ADMIN') NOT NULL
);

-- TABLE 2: PRODUCTS
CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(40) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    reorder_level INT NOT NULL
);

-- TABLE 3: SALES
CREATE TABLE sales (
    sale_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    sale_time DATETIME NOT NULL,
    payment_method ENUM('CASH','MPESA') NOT NULL,
    mpesa_code VARCHAR(10),
    total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- TABLE 4: SALE ITEMS
CREATE TABLE sale_items (
    sale_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (sale_id, product_id),
    FOREIGN KEY (sale_id) REFERENCES sales(sale_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- SAMPLE PRODUCTS: 15 PRODUCTS

INSERT INTO products
(name, category, unit_price, stock, reorder_level)
VALUES
('DAP Fertilizer 50kg','FERTILIZER',4500,20,5),
('CAN Fertilizer 50kg','FERTILIZER',3800,15,5),
('NPK Fertilizer 50kg','FERTILIZER',4200,18,5),
('Urea Fertilizer 50kg','FERTILIZER',3900,12,4),

('Maize Seeds 2kg','SEEDS',650,30,8),
('Beans Seeds 1kg','SEEDS',280,25,5),
('Tomato Seeds 100g','SEEDS',450,20,5),
('Kales Seeds 100g','SEEDS',150,40,10),

('Dairy Meal 70kg','ANIMAL FEEDS',3200,15,5),
('Layers Mash 70kg','ANIMAL FEEDS',3500,20,5),
('Chick Mash 50kg','ANIMAL FEEDS',2900,10,3),
('Pig Growers 50kg','ANIMAL FEEDS',2600,12,4),

('Dewormer 100ml','VETERINARY',550,25,5),
('Tick Control 100ml','VETERINARY',700,20,5),
('Multivitamin 500ml','VETERINARY',850,15,4);

-- SAMPLE USERS
-- All demonstration passwords: demo1234
-- Passwords use salted PBKDF2-HMAC-SHA256.

INSERT INTO users (username, password_hash, role)
VALUES
('cashier1',
'pbkdf2$120000$bmRhZ2FuaS1jYXNoaWVyLTIwMjY=$F8+ioiHyCOYlPc9j7w/yJCk0Klrtdzv8Ym/Lf70iPWU=',
'CASHIER'),

('supervisor1',
'pbkdf2$120000$bmRhZ2FuaS1zdXBlcnZpc29yLTIwMjY=$P5O26espyNSGggFIzwTNKB6LddId0U2XLM532EWMEtg=',
'SUPERVISOR'),

('admin1',
'pbkdf2$120000$bmRhZ2FuaS1hZG1pbi0yMDI2$tJfXS6FRio3uBr7tkslazhsti8NNPb6g/z1/M6XjCPo=',
'ADMIN');
