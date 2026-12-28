-- WARNING: drops and recreates the test database ecommerce_test.
DROP DATABASE IF EXISTS ecommerce_test;
CREATE DATABASE ecommerce_test;
USE ecommerce_test;
CREATE TABLE users (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(150) NOT NULL UNIQUE, password_hash CHAR(64) NOT NULL);
CREATE TABLE products (id INT PRIMARY KEY, name VARCHAR(100) NOT NULL, price INT NOT NULL CHECK (price >= 0), stock INT NOT NULL CHECK (stock >= 0));
CREATE TABLE orders (id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, total INT NOT NULL, FOREIGN KEY (user_id) REFERENCES users(id));
CREATE TABLE order_items (order_id INT NOT NULL, product_id INT NOT NULL, quantity INT NOT NULL CHECK (quantity > 0), unit_price INT NOT NULL,
  PRIMARY KEY (order_id, product_id), FOREIGN KEY (order_id) REFERENCES orders(id), FOREIGN KEY (product_id) REFERENCES products(id));
