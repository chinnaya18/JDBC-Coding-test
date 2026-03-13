-- ============================================================
-- Online Shopping System - Database Schema & Sample Data
-- ============================================================

CREATE DATABASE IF NOT EXISTS OnlineShoppingDB;
USE OnlineShoppingDB;

-- -----------------------------------------------------------
-- Table: Products
-- -----------------------------------------------------------
CREATE TABLE Products (
    product_id   INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category     VARCHAR(50)  NOT NULL,
    price        DECIMAL(10,2) NOT NULL
);

-- -----------------------------------------------------------
-- Table: Customers
-- -----------------------------------------------------------
CREATE TABLE Customers (
    customer_id   INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    city          VARCHAR(50)  NOT NULL
);

-- -----------------------------------------------------------
-- Table: Orders
-- -----------------------------------------------------------
CREATE TABLE Orders (
    order_id    INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL,
    order_date  DATE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES Customers(customer_id),
    FOREIGN KEY (product_id)  REFERENCES Products(product_id)
);

-- -----------------------------------------------------------
-- Sample Data – Products
-- -----------------------------------------------------------
INSERT INTO Products (product_name, category, price) VALUES
('Laptop',        'Electronics', 45000.00),
('Smartphone',    'Electronics',  8500.00),
('Headphones',    'Accessories',  1500.00),
('Running Shoes', 'Footwear',     3200.00),
('Smartwatch',    'Electronics',  6500.00),
('Backpack',      'Accessories',  1200.00),
('Tablet',        'Electronics', 22000.00),
('Keyboard',      'Accessories',   800.00);

-- -----------------------------------------------------------
-- Sample Data – Customers
-- -----------------------------------------------------------
INSERT INTO Customers (customer_name, city) VALUES
('Amit Sharma',   'Mumbai'),
('Priya Verma',   'Delhi'),
('Rahul Singh',   'Bangalore'),
('Sneha Patel',   'Ahmedabad'),
('Vikram Rao',    'Mumbai'),
('Neha Gupta',    'Chennai'),
('Arjun Mehta',   'Delhi');

-- -----------------------------------------------------------
-- Sample Data – Orders
-- -----------------------------------------------------------
INSERT INTO Orders (customer_id, product_id, quantity, order_date) VALUES
(1, 1, 1, '2025-01-15'),
(1, 3, 2, '2025-01-20'),
(2, 2, 1, '2025-02-05'),
(3, 5, 1, '2025-02-10'),
(4, 4, 2, '2025-02-18'),
(5, 1, 1, '2025-03-01'),
(6, 7, 1, '2025-03-05'),
(2, 6, 3, '2025-03-10'),
(7, 2, 2, '2025-03-12'),
(3, 8, 1, '2025-03-15'),
(4, 5, 1, '2025-03-20'),
(6, 3, 2, '2025-03-25');
