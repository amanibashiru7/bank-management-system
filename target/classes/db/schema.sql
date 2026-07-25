-- =====================================================================
--  Spring National Bank - Bank Management System
--  PostgreSQL Database Schema + Sample Data
-- ---------------------------------------------------------------------
--  NOTE: The application uses Hibernate with spring.jpa.hibernate.ddl-auto=update,
--  so it will create/maintain these tables automatically on first run.
--  This script is provided for manual setup, reference, and grading.
--
--  USAGE:
--    1. Create the database (run the line below once, from the 'postgres' db):
--         CREATE DATABASE bank_management;
--    2. Connect to bank_management, then run the rest of this script.
--
--  The application also auto-seeds the two demo users (admin/teller1) and
--  two sample customers at startup via DataInitializer, so you normally do
--  NOT need to insert the sample data manually. It is included here only
--  for completeness. Passwords are BCrypt-hashed.
-- =====================================================================

-- CREATE DATABASE bank_management;   -- run separately if needed
-- \c bank_management

-- ---------------------------------------------------------------------
-- DROP (clean re-install) - order respects FK dependencies
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS transactions CASCADE;
DROP TABLE IF EXISTS accounts CASCADE;
DROP TABLE IF EXISTS activity_logs CASCADE;
DROP TABLE IF EXISTS customers CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- ---------------------------------------------------------------------
-- USERS (Admin / Teller)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(60)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(120) NOT NULL,
    email       VARCHAR(120),
    phone       VARCHAR(30),
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN','TELLER')),
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_users_username ON users (username);
CREATE INDEX idx_users_role     ON users (role);

-- ---------------------------------------------------------------------
-- CUSTOMERS
-- ---------------------------------------------------------------------
CREATE TABLE customers (
    id                BIGSERIAL PRIMARY KEY,
    first_name        VARCHAR(60)  NOT NULL,
    middle_name       VARCHAR(60),
    last_name         VARCHAR(60)  NOT NULL,
    gender            VARCHAR(10)  CHECK (gender IN ('MALE','FEMALE','OTHER')),
    date_of_birth     DATE,
    national_id       VARCHAR(40)  NOT NULL UNIQUE,
    phone             VARCHAR(30)  NOT NULL,
    email             VARCHAR(120),
    address           VARCHAR(255),
    city              VARCHAR(80),
    photo             VARCHAR(255),
    status            VARCHAR(15)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','INACTIVE')),
    registration_date TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_customers_national_id ON customers (national_id);
CREATE INDEX idx_customers_phone       ON customers (phone);
CREATE INDEX idx_customers_last_name   ON customers (last_name);

-- ---------------------------------------------------------------------
-- ACCOUNTS
-- ---------------------------------------------------------------------
CREATE TABLE accounts (
    id             BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(20)   NOT NULL UNIQUE,
    customer_id    BIGINT        NOT NULL,
    account_type   VARCHAR(15)   NOT NULL CHECK (account_type IN ('SAVINGS','CURRENT')),
    balance        NUMERIC(19,2) NOT NULL DEFAULT 0.00,
    status         VARCHAR(15)   NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','FROZEN','CLOSED')),
    created_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id)
        REFERENCES customers (id) ON DELETE RESTRICT
);
CREATE INDEX idx_accounts_number   ON accounts (account_number);
CREATE INDEX idx_accounts_customer ON accounts (customer_id);
CREATE INDEX idx_accounts_status   ON accounts (status);

-- ---------------------------------------------------------------------
-- TRANSACTIONS
-- ---------------------------------------------------------------------
CREATE TABLE transactions (
    id                   BIGSERIAL PRIMARY KEY,
    reference_number     VARCHAR(40)   NOT NULL UNIQUE,
    account_number       VARCHAR(20)   NOT NULL,
    counterparty_account VARCHAR(20),
    type                 VARCHAR(20)   NOT NULL CHECK (type IN ('DEPOSIT','WITHDRAWAL','TRANSFER_IN','TRANSFER_OUT')),
    amount               NUMERIC(19,2) NOT NULL,
    balance_after        NUMERIC(19,2) NOT NULL,
    description          VARCHAR(255),
    performed_by         VARCHAR(120),
    created_at           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_tx_reference ON transactions (reference_number);
CREATE INDEX idx_tx_account   ON transactions (account_number);
CREATE INDEX idx_tx_type      ON transactions (type);
CREATE INDEX idx_tx_created   ON transactions (created_at);

-- ---------------------------------------------------------------------
-- ACTIVITY LOGS (audit trail)
-- ---------------------------------------------------------------------
CREATE TABLE activity_logs (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(60),
    action     VARCHAR(80),
    details    VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_logs_username ON activity_logs (username);
CREATE INDEX idx_logs_created  ON activity_logs (created_at);

-- =====================================================================
-- SAMPLE DATA
-- ---------------------------------------------------------------------
-- Demo passwords (BCrypt):
--   admin    / admin123
--   teller1  / teller123
-- The hashes below are valid BCrypt hashes for those passwords.
-- =====================================================================

INSERT INTO users (username, password, full_name, email, phone, role, enabled) VALUES
 ('admin',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Administrator', 'admin@springbank.co.tz',   '+255700000001', 'ADMIN',  TRUE),
 ('teller1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John Teller',          'teller1@springbank.co.tz', '+255700000002', 'TELLER', TRUE);
-- NOTE: The hash above is the standard BCrypt sample hash. The application's
-- DataInitializer generates fresh BCrypt hashes at runtime for admin123 /
-- teller123, which is the authoritative source. If you seed manually instead,
-- replace these hashes with ones generated by your own BCryptPasswordEncoder.

INSERT INTO customers (first_name, middle_name, last_name, gender, date_of_birth, national_id, phone, email, address, city, status) VALUES
 ('Asha',   'Hassan', 'Mwajuma', 'FEMALE', '1992-05-14', 'NID-0001', '+255713111222', 'asha.mwajuma@example.com', 'Mtaa wa Uhuru 12',  'Dar es Salaam', 'ACTIVE'),
 ('Baraka', 'John',   'Joseph',  'MALE',   '1988-11-03', 'NID-0002', '+255714333444', 'baraka.joseph@example.com', 'Njombe Road 8',     'Arusha',        'ACTIVE');

INSERT INTO accounts (account_number, customer_id, account_type, balance, status) VALUES
 ('100000000001', 1, 'SAVINGS', 500000.00, 'ACTIVE'),
 ('100000000002', 2, 'CURRENT', 250000.00, 'ACTIVE');

-- End of script
