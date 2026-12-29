-- ==========================================================
-- Commission-Based Sales Staff Tracker - Sample / Seed Data
-- CGB1201 Java Programming Project
--
-- TEST CREDENTIALS (clearly marked for grading/demo purposes):
--   Manager     -> username: manager1   | password: manager123
--   Sales Staff -> username: tharun     | password: staff123
--   Sales Staff -> username: vijay      | password: staff123
--   Sales Staff -> username: yaswanth   | password: staff123
-- ==========================================================

USE sales_tracker;

-- ---------------- Commission Slabs (3% / 5% / 8%) ----------------
INSERT INTO commission_slabs (slab_order, min_amount, max_amount, rate_percent) VALUES
    (1, 0.00,       50000.00,  3.00),
    (2, 50000.01,   100000.00, 5.00),
    (3, 100000.01,  NULL,      8.00);

-- ---------------- Staff ----------------
INSERT INTO staff (full_name, email, phone, base_salary, join_date, active) VALUES
    ('Tharun Athithya A',      'tharun.a@salestracker.test',    '9840011122', 18000.00, '2025-06-01', TRUE),
    ('Vijayarasu K',           'vijayarasu.k@salestracker.test','9840033344', 18000.00, '2025-06-01', TRUE),
    ('Yaswantheswaran M N',    'yaswanth.mn@salestracker.test', '9840055566', 18000.00, '2025-07-15', TRUE);

-- ---------------- Users (login accounts) ----------------
-- password_hash values are BCrypt hashes.
-- manager123 -> $2b$10$NKpLYoGrObY/ZtLUu6B9yuBj1s3.Ep68QdgJ3CBRMJx.te4pq2JJS
-- staff123   -> $2b$10$0Ztke6HxRmmx8HAS0e98kuT0c6ppL8HPzI4mwCJ7Yan4Py4z600ca
INSERT INTO users (full_name, email, phone, username, password_hash, role, staff_id, active) VALUES
    ('Store Manager', 'manager1@salestracker.test', '9840099900',
     'manager1', '$2b$10$NKpLYoGrObY/ZtLUu6B9yuBj1s3.Ep68QdgJ3CBRMJx.te4pq2JJS', 'MANAGER', NULL, TRUE),
    ('Tharun Athithya A', 'tharun.a@salestracker.test', '9840011122',
     'tharun', '$2b$10$0Ztke6HxRmmx8HAS0e98kuT0c6ppL8HPzI4mwCJ7Yan4Py4z600ca', 'SALES_STAFF', 1, TRUE),
    ('Vijayarasu K', 'vijayarasu.k@salestracker.test', '9840033344',
     'vijay', '$2b$10$0Ztke6HxRmmx8HAS0e98kuT0c6ppL8HPzI4mwCJ7Yan4Py4z600ca', 'SALES_STAFF', 2, TRUE),
    ('Yaswantheswaran M N', 'yaswanth.mn@salestracker.test', '9840055566',
     'yaswanth', '$2b$10$0Ztke6HxRmmx8HAS0e98kuT0c6ppL8HPzI4mwCJ7Yan4Py4z600ca', 'SALES_STAFF', 3, TRUE);

-- ---------------- Products ----------------
INSERT INTO products (name, category, unit_price, active) VALUES
    ('4K Smart Television 55"',  'Electronics', 42000.00, TRUE),
    ('Front-Load Washing Machine','Appliances',  28500.00, TRUE),
    ('Split Air Conditioner 1.5T','Appliances',  35000.00, TRUE),
    ('Mixer Grinder',            'Small Appliances', 3200.00, TRUE),
    ('Bluetooth Soundbar',       'Electronics', 8500.00, TRUE),
    ('Double-Door Refrigerator', 'Appliances',  31000.00, TRUE),
    ('Microwave Oven',           'Small Appliances', 9500.00, TRUE),
    ('Ceiling Fan Premium',      'Home',        2400.00, TRUE);

-- ---------------- Sample Sales (current month, realistic mix of amounts) ----------------
-- Tharun (staff_id = 1): pushes into the top 8% slab
INSERT INTO sales (staff_id, product_id, quantity, sale_amount, sale_timestamp, notes) VALUES
    (1, 1, 1, 42000.00, NOW() - INTERVAL 18 DAY, 'Walk-in customer, festival offer'),
    (1, 3, 1, 35000.00, NOW() - INTERVAL 15 DAY, 'Repeat customer'),
    (1, 6, 1, 31000.00, NOW() - INTERVAL 9  DAY, NULL),
    (1, 2, 1, 28500.00, NOW() - INTERVAL 3  DAY, 'Bundled installation');

-- Vijayarasu (staff_id = 2): lands in the middle 5% slab
INSERT INTO sales (staff_id, product_id, quantity, sale_amount, sale_timestamp, notes) VALUES
    (2, 5, 2, 17000.00, NOW() - INTERVAL 20 DAY, NULL),
    (2, 7, 3, 28500.00, NOW() - INTERVAL 12 DAY, 'Corporate bulk order'),
    (2, 4, 4, 12800.00, NOW() - INTERVAL 5  DAY, NULL);

-- Yaswantheswaran (staff_id = 3): stays in the entry 3% slab
INSERT INTO sales (staff_id, product_id, quantity, sale_amount, sale_timestamp, notes) VALUES
    (3, 8, 5, 12000.00, NOW() - INTERVAL 14 DAY, NULL),
    (3, 4, 3,  9600.00, NOW() - INTERVAL 7  DAY, NULL),
    (3, 5, 1,  8500.00, NOW() - INTERVAL 2  DAY, 'New customer');
