-- ============================================================================
-- Mivorashop - Complete MySQL 8 Database Schema & Sample Data
-- Matches Hibernate ORM 6.x Entity Mappings exactly
-- ============================================================================

CREATE DATABASE IF NOT EXISTS mivorashop_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE mivorashop_db;

-- Drop in reverse foreign-key dependency order (safe re-run for fresh setup)
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product_tags;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS tags;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS user_profiles;

-- 1. user_profiles (@OneToOne inverse side with users)
CREATE TABLE user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone VARCHAR(25),
    address VARCHAR(255),
    city VARCHAR(80),
    pincode VARCHAR(15),
    bio VARCHAR(300)
) ENGINE=InnoDB;

-- 2. users (@OneToOne owning side -> user_profiles, @OneToMany -> orders)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    last_login_at DATETIME(6) NULL,
    profile_id BIGINT NULL,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_profile UNIQUE (profile_id),
    CONSTRAINT fk_users_profile FOREIGN KEY (profile_id)
        REFERENCES user_profiles(id) ON DELETE SET NULL,
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER', 'SELLER', 'ADMIN'))
) ENGINE=InnoDB;

-- 3. categories (@OneToMany -> products)
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT uk_categories_name UNIQUE (name)
) ENGINE=InnoDB;

-- 4. tags (@ManyToMany <-> products via product_tags)
CREATE TABLE tags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    CONSTRAINT uk_tags_name UNIQUE (name)
) ENGINE=InnoDB;

-- 5. products (@ManyToOne -> categories, @ManyToOne -> users [seller])
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(40) NOT NULL,
    product_name VARCHAR(160) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(12, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    category_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    CONSTRAINT uk_products_sku UNIQUE (sku),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id)
        REFERENCES categories(id) ON DELETE RESTRICT,
    CONSTRAINT fk_products_seller FOREIGN KEY (seller_id)
        REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT chk_products_price CHECK (price >= 0),
    CONSTRAINT chk_products_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

-- 6. product_tags (@ManyToMany join table)
CREATE TABLE product_tags (
    product_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (product_id, tag_id),
    CONSTRAINT fk_pt_product FOREIGN KEY (product_id)
        REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_pt_tag FOREIGN KEY (tag_id)
        REFERENCES tags(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. orders (@ManyToOne -> users [customer], @OneToMany -> order_items)
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    ordered_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_orders_number UNIQUE (order_number),
    CONSTRAINT fk_orders_customer FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT chk_orders_status CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    CONSTRAINT chk_orders_total CHECK (total_amount >= 0)
) ENGINE=InnoDB;

-- 8. order_items (@ManyToOne -> orders, @ManyToOne -> products)
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name_snapshot VARCHAR(160) NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id)
        REFERENCES products(id) ON DELETE RESTRICT,
    CONSTRAINT chk_oi_qty CHECK (quantity > 0),
    CONSTRAINT chk_oi_price CHECK (unit_price >= 0)
) ENGINE=InnoDB;

-- ============================================================================
-- Realistic Sample Data
-- ============================================================================

INSERT INTO user_profiles (phone, address, city, pincode, bio) VALUES
    ('+91-9876543210', '42 Anna Salai', 'Chennai', '600002', 'Verified electronics seller'),
    ('+91-9840012345', '18 MG Road', 'Bengaluru', '560001', 'Tech enthusiast and frequent buyer'),
    ('+91-9444011122', '7 Race Course Road', 'Coimbatore', '641018', 'Store operations manager');

-- Note: For live authentication via UserService, register users through Java so PBKDF2 hashes are generated.
INSERT INTO users (full_name, email, password_hash, role, profile_id) VALUES
    ('Mivora Retail', 'seller@mivorashop.com', 'pbkdf2$placeholder$seed$replace_via_app', 'SELLER', 1),
    ('Arun Kumar', 'arun@mivorashop.com', 'pbkdf2$placeholder$seed$replace_via_app', 'CUSTOMER', 2),
    ('Priya Nair', 'priya@mivorashop.com', 'pbkdf2$placeholder$seed$replace_via_app', 'ADMIN', 3);

INSERT INTO categories (name, description) VALUES
    ('Electronics', 'Smartphones, wearables, and computing devices'),
    ('Audio', 'Headphones, speakers, and studio gear'),
    ('Home', 'Minimalist lighting and kitchen essentials'),
    ('Accessories', 'Keyboards, sleeves, and everyday carry'),
    ('Upcoming', 'Category reserved for future launches (0 products)');

INSERT INTO tags (name) VALUES
    ('Bestseller'),
    ('Wireless'),
    ('New Arrival'),
    ('Eco Friendly'),
    ('Premium');

INSERT INTO products (sku, product_name, description, price, stock, active, category_id, seller_id) VALUES
    ('ELEC-001', 'Samsung Galaxy S24', '6.2-inch AMOLED flagship smartphone', 54999.00, 12, TRUE, 1, 1),
    ('ELEC-002', 'Smart Fitness Watch', 'GPS, heart-rate, and 10-day battery', 7999.00, 4, TRUE, 1, 1),
    ('AUDI-001', 'Sony WH-1000XM5', 'Active noise-cancelling wireless headphones', 24990.00, 8, TRUE, 2, 1),
    ('AUDI-002', 'Studio Desk Speaker', 'Compact near-field Bluetooth monitor', 8999.00, 3, TRUE, 2, 1),
    ('HOME-001', 'Ceramic Pour-Over Kettle', 'Matte stoneware gooseneck kettle', 2750.00, 14, TRUE, 3, 1),
    ('ACCS-001', 'Mechanical Keycap Keyboard', 'Hot-swappable tactile switches', 4299.00, 20, TRUE, 4, 1);

INSERT INTO product_tags (product_id, tag_id) VALUES
    (1, 1), (1, 5),
    (2, 2), (2, 3),
    (3, 1), (3, 2), (3, 5),
    (4, 2),
    (5, 4),
    (6, 1), (6, 2);

INSERT INTO orders (order_number, user_id, status, total_amount) VALUES
    ('ORD-2026-1001', 2, 'CONFIRMED', 59298.00),
    ('ORD-2026-1002', 2, 'SHIPPED', 24990.00);

INSERT INTO order_items (order_id, product_id, product_name_snapshot, unit_price, quantity) VALUES
    (1, 1, 'Samsung Galaxy S24', 54999.00, 1),
    (1, 6, 'Mechanical Keycap Keyboard', 4299.00, 1),
    (2, 3, 'Sony WH-1000XM5', 24990.00, 1);

-- ============================================================================
-- Verification SELECT Queries
-- ============================================================================

SELECT u.id, u.full_name, u.email, u.role, p.city, p.phone
FROM users u
LEFT JOIN user_profiles p ON u.profile_id = p.id;

SELECT pr.sku, pr.product_name, c.name AS category, pr.price, pr.stock, u.full_name AS seller
FROM products pr
INNER JOIN categories c ON pr.category_id = c.id
INNER JOIN users u ON pr.seller_id = u.id
ORDER BY pr.price DESC;

SELECT pr.product_name, GROUP_CONCAT(t.name ORDER BY t.name SEPARATOR ', ') AS tags
FROM products pr
INNER JOIN product_tags pt ON pr.id = pt.product_id
INNER JOIN tags t ON pt.tag_id = t.id
GROUP BY pr.product_name;

SELECT o.order_number, u.full_name AS customer, o.status, o.total_amount,
       COUNT(oi.id) AS line_items
FROM orders o
INNER JOIN users u ON o.user_id = u.id
LEFT JOIN order_items oi ON o.id = oi.order_id
GROUP BY o.id, o.order_number, u.full_name, o.status, o.total_amount
ORDER BY o.ordered_at DESC;
