CREATE DATABASE IF NOT EXISTS mivorashop_fresh_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE mivorashop_fresh_db;

-- Hibernate hbm2ddl=update creates and updates these mapped tables:
-- categories, users, user_profiles, tags, products, product_tags,
-- orders, and order_items.

-- Database verification queries
SELECT COUNT(*) AS customers FROM users;
SELECT COUNT(*) AS categories FROM categories;
SELECT COUNT(*) AS products FROM products;
SELECT COUNT(*) AS tags FROM tags;
SELECT COUNT(*) AS orders FROM orders;

SELECT u.id, u.full_name, u.email, u.role,
       p.phone, p.address, p.city, p.state, p.pincode
FROM users u
LEFT JOIN user_profiles p ON p.id = u.profile_id
ORDER BY u.id;

SELECT p.id, p.sku, p.product_name, p.price, p.stock, p.active,
       c.name AS category_name
FROM products p
JOIN categories c ON c.id = p.category_id
ORDER BY p.id;

SELECT o.id, o.order_number, o.status, o.total_amount,
       u.full_name AS customer_name
FROM orders o
JOIN users u ON u.id = o.user_id
ORDER BY o.id;
