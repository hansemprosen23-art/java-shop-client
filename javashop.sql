-- Create Database
CREATE DATABASE IF NOT EXISTS javashop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE javashop;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(32) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL -- 'CUSTOMER', 'SHOP_OWNER', 'ADMIN'
);

-- Initialize Admin Account
-- Password should be hashed in production, but for this assignment simple text might suffice or simple hash. 
-- I will use plain text for simplicity as per "password" requirement unless specified otherwise, but best practice is hash. 
-- The prompt doesn't specify hashing, but "admin + preset password". I'll use 'admin'/'123456'.
INSERT INTO users (id, username, password, role) 
SELECT REPLACE(UUID(), '-', ''), 'admin', '123456', 'ADMIN' 
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- Product Table
CREATE TABLE IF NOT EXISTS products (
    id VARCHAR(36) PRIMARY KEY, -- Java UUID.toString() is 36 chars usually (with dashes) or 32 without. Prompt says "UUID". I'll use 36 to be safe or 32 if I strip dashes.
    name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    price DECIMAL(10, 2) NOT NULL, -- Sales Price
    cost DECIMAL(10, 2) NOT NULL,  -- Cost Price
    shop_owner_id VARCHAR(32) NOT NULL,
    status VARCHAR(20) NOT NULL, -- 'ON_SHELF', 'OFF_SHELF'
    FOREIGN KEY (shop_owner_id) REFERENCES users(id)
);

-- Sales/Order Table
CREATE TABLE IF NOT EXISTS orders (
    id VARCHAR(36) PRIMARY KEY,
    product_id VARCHAR(36) NOT NULL,
    customer_id VARCHAR(32) NOT NULL,
    shop_owner_id VARCHAR(32) NOT NULL,
    quantity INT NOT NULL,
    purchase_price DECIMAL(10, 2) NOT NULL, -- Price at the time of purchase
    purchase_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'COMPLETED', -- 'COMPLETED', 'RETURNED'
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (shop_owner_id) REFERENCES users(id)
);
