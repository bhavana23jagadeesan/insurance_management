CREATE DATABASE IF NOT EXISTS insurance_db;
USE insurance_db;

CREATE TABLE IF NOT EXISTS policies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    premium_amount DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS customer_policies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT,
    policy_id INT,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    purchase_date DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (policy_id) REFERENCES policies(id)
);

CREATE TABLE IF NOT EXISTS premiums (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_policy_id INT,
    amount DOUBLE NOT NULL,
    payment_date DATE NOT NULL,
    FOREIGN KEY (customer_policy_id) REFERENCES customer_policies(id)
);

CREATE TABLE IF NOT EXISTS claims (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_policy_id INT,
    claim_amount DOUBLE NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    claim_date DATE NOT NULL,
    FOREIGN KEY (customer_policy_id) REFERENCES customer_policies(id)
);

-- Insert Dummy Data
INSERT INTO policies (name, type, premium_amount) VALUES
('HealthShield Basic', 'Health', 5000.00),
('LifeGuard Plus', 'Life', 12000.00),
('AutoSafe Comprehensive', 'Auto', 3500.00);

INSERT INTO customers (name, email, username, password, role) VALUES
('John Doe', 'john.doe@example.com', 'johndoe', 'password123', 'USER'),
('Jane Smith', 'jane.smith@example.com', 'janesmith', 'password456', 'USER'),
('Admin User', 'admin@example.com', 'admin', 'admin123', 'ADMIN');
