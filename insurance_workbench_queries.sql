-- =======================================================
-- MySQL Workbench Queries for Insurance Management System
-- Use these to view and manage your project data
-- =======================================================

-- 1. Use the Insurance Database
USE insurance_db;

-- 2. View All Customers (Users)
-- This matches the 'SELECT * FROM users' logic in your screenshot
SELECT * FROM customers;

-- 3. View All Insurance Policies
SELECT * FROM policies;

-- 4. View Customer Holdings (Which customer has which policy)
SELECT * FROM customer_policies;

-- 5. View All Claims (Pending and Approved)
SELECT * FROM claims;

-- 6. View Premium Payments
SELECT * FROM premiums;

-- 7. Email Sync Utility (Similar to the UPDATE in your screenshot)
-- This ensures all customer emails match their usernames for testing
-- WARNING: This will overwrite existing emails in the customers table
-- UPDATE customers SET email = CONCAT(username, '@example.com') WHERE id > 0;

-- 8. Table Structures (Check columns and types)
DESCRIBE customers;
DESCRIBE policies;
DESCRIBE claims;

-- =======================================================
-- INSTRUCTIONS FOR LIVE UPDATES:
-- 1. Open MySQL Workbench and connect to your 'insurance_db'.
-- 2. Copy and paste these queries into a new SQL Tab (Ctrl+T).
-- 3. To see updates made by your Java app: 
--    - Click the 'Execute' button (the lightning bolt icon) 
--    - OR press Ctrl+Shift+Enter.
-- 4. The 'Result Grid' will show the latest data from your project.
-- =======================================================
