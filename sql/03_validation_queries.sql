USE ecommerce_test;
-- Duplicate emails (expect no rows)
SELECT email, COUNT(*) FROM users GROUP BY email HAVING COUNT(*) > 1;
-- Out of stock products
SELECT id, name FROM products WHERE stock = 0;
-- Order total mismatch (expect no rows)
SELECT o.id, o.total, SUM(i.quantity * i.unit_price) AS calculated FROM orders o JOIN order_items i ON i.order_id = o.id
GROUP BY o.id, o.total HAVING o.total <> calculated;
-- Orders per customer
SELECT u.email, COUNT(o.id) AS orders, COALESCE(SUM(o.total),0) AS spent FROM users u LEFT JOIN orders o ON o.user_id = u.id GROUP BY u.email;
