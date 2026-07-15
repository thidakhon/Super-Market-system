-- =========================================================
-- Supermarket Billing System - PostgreSQL Schema
-- =========================================================

CREATE DATABASE supermarket_db;

-- Connect to supermarket_db before running the rest:
-- \c supermarket_db

DROP TABLE IF EXISTS bill_items CASCADE;
DROP TABLE IF EXISTS bills CASCADE;
DROP TABLE IF EXISTS products CASCADE;

-- ---------------------------------------------------------
-- Products table
-- ---------------------------------------------------------
CREATE TABLE products (
    product_id      VARCHAR(20) PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    price           NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    qty             INTEGER NOT NULL DEFAULT 0 CHECK (qty >= 0),
    image_path      VARCHAR(255),
    low_stock_limit INTEGER NOT NULL DEFAULT 10,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ---------------------------------------------------------
-- Bills table (one row per completed sale / receipt)
-- ---------------------------------------------------------
CREATE TABLE bills (
    bill_no      VARCHAR(30) PRIMARY KEY,
    bill_date    DATE NOT NULL DEFAULT CURRENT_DATE,
    bill_time    TIME NOT NULL DEFAULT CURRENT_TIME,
    cashier_name VARCHAR(100),
    subtotal     NUMERIC(10,2) NOT NULL DEFAULT 0,
    discount     NUMERIC(10,2) NOT NULL DEFAULT 0,
    grand_total  NUMERIC(10,2) NOT NULL DEFAULT 0,
    created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ---------------------------------------------------------
-- Bill items table (line items per bill -> also powers History)
-- ---------------------------------------------------------
CREATE TABLE bill_items (
    id          SERIAL PRIMARY KEY,
    bill_no     VARCHAR(30) NOT NULL REFERENCES bills(bill_no) ON DELETE CASCADE,
    product_id  VARCHAR(20) NOT NULL REFERENCES products(product_id),
    item_name   VARCHAR(100) NOT NULL,
    price       NUMERIC(10,2) NOT NULL,
    qty         INTEGER NOT NULL,
    total       NUMERIC(10,2) NOT NULL
);

-- ---------------------------------------------------------
-- Sample seed data (matches the Figma mock data)
-- ---------------------------------------------------------
INSERT INTO products (product_id, name, price, qty, image_path, low_stock_limit) VALUES
('B200', 'Banana',        2.00, 50, NULL, 10),
('B201', 'Sunflower Oil', 2.00, 50, NULL, 10),
('B202', 'Rice',          12.00, 50, NULL, 10),
('B203', 'Sugar',         1.30, 50, NULL, 10),
('B204', 'Milk',          1.20, 50, NULL, 10),
('B205', 'Salt',          0.50, 50, NULL, 10),
('B206', 'Eggs',          2.40, 50, NULL, 10),
('B207', 'Tea',           2.80, 50, NULL, 10);

-- Handy view used by the Dashboard "Total" cards
CREATE OR REPLACE VIEW v_dashboard_totals AS
SELECT
    (SELECT COUNT(*) FROM products)                         AS total_products,
    (SELECT COALESCE(SUM(qty),0) FROM products)              AS total_stock,
    (SELECT COUNT(*) FROM bills WHERE bill_date = CURRENT_DATE) AS total_sales_today;
