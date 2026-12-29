-- ==========================================================
-- Commission-Based Sales Staff Tracker - Database Schema
-- CGB1201 Java Programming Project
-- ==========================================================

CREATE DATABASE IF NOT EXISTS sales_tracker
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE sales_tracker;

-- ----------------------------------------------------------
-- STAFF: HR profile for each sales staff member
-- ----------------------------------------------------------
CREATE TABLE staff (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(120)   NOT NULL,
    email         VARCHAR(150)   NOT NULL,
    phone         VARCHAR(20),
    base_salary   DECIMAL(12,2)  NOT NULL,
    join_date     DATE           NOT NULL,
    active        BOOLEAN        NOT NULL DEFAULT TRUE,
    UNIQUE KEY uq_staff_email (email)
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- USERS: login accounts (Manager or Sales Staff)
-- ----------------------------------------------------------
CREATE TABLE users (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(120)  NOT NULL,
    email          VARCHAR(150)  NOT NULL,
    phone          VARCHAR(20),
    username       VARCHAR(60)   NOT NULL,
    password_hash  VARCHAR(255)  NOT NULL,
    role           ENUM('MANAGER','SALES_STAFF') NOT NULL,
    staff_id       BIGINT        NULL,
    active         BOOLEAN       NOT NULL DEFAULT TRUE,
    UNIQUE KEY uq_users_username (username),
    CONSTRAINT fk_users_staff FOREIGN KEY (staff_id) REFERENCES staff(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- PRODUCTS: catalog sold by the store
-- ----------------------------------------------------------
CREATE TABLE products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150)  NOT NULL,
    category    VARCHAR(80),
    unit_price  DECIMAL(12,2) NOT NULL,
    active      BOOLEAN       NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- SALES: daily transaction log
-- ----------------------------------------------------------
CREATE TABLE sales (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    staff_id       BIGINT        NOT NULL,
    product_id     BIGINT        NOT NULL,
    quantity       INT           NOT NULL,
    sale_amount    DECIMAL(12,2) NOT NULL,
    sale_timestamp DATETIME      NOT NULL,
    notes          VARCHAR(255),
    CONSTRAINT fk_sales_staff   FOREIGN KEY (staff_id)   REFERENCES staff(id)    ON DELETE CASCADE,
    CONSTRAINT fk_sales_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    INDEX idx_sales_staff_time (staff_id, sale_timestamp),
    INDEX idx_sales_time (sale_timestamp)
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- COMMISSION_SLABS: configurable tiered commission rules
-- ----------------------------------------------------------
CREATE TABLE commission_slabs (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    slab_order   INT           NOT NULL,
    min_amount   DECIMAL(12,2) NOT NULL,
    max_amount   DECIMAL(12,2) NULL,   -- NULL = open-ended top tier
    rate_percent DECIMAL(5,2)  NOT NULL,
    UNIQUE KEY uq_slab_order (slab_order)
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- MONTHLY_PAYROLL: generated payslip / payout records
-- ----------------------------------------------------------
CREATE TABLE monthly_payroll (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    staff_id            BIGINT        NOT NULL,
    pay_year            INT           NOT NULL,
    pay_month           INT           NOT NULL,
    total_sales         DECIMAL(12,2) NOT NULL,
    commission_amount   DECIMAL(12,2) NOT NULL,
    base_salary         DECIMAL(12,2) NOT NULL,
    bonus_amount        DECIMAL(12,2) NOT NULL,
    total_compensation  DECIMAL(12,2) NOT NULL,
    generated_at        DATETIME      NOT NULL,
    CONSTRAINT fk_payroll_staff FOREIGN KEY (staff_id) REFERENCES staff(id) ON DELETE CASCADE,
    UNIQUE KEY uq_payroll_staff_month (staff_id, pay_year, pay_month)
) ENGINE=InnoDB;
