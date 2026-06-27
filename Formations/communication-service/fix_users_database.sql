-- Fix users table and insert test data
USE easylearning_trainingpack;

-- Add is_active column if it doesn't exist
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS username VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS password VARCHAR(255);

-- Delete existing users
DELETE FROM users;

-- Insert test users with all required fields
INSERT INTO users (username, email, first_name, last_name, password, is_active, created_at, updated_at) VALUES
('admin', 'admin@ezlearning.com', 'Admin', 'System', 'password123', TRUE, NOW(), NOW()),
('mohamed.benali', 'mohamed.benali@ezlearning.com', 'Mohamed', 'Ben Ali', 'password123', TRUE, NOW(), NOW()),
('fatma.trabelsi', 'fatma.trabelsi@ezlearning.com', 'Fatma', 'Trabelsi', 'password123', TRUE, NOW(), NOW()),
('ahmed.gharbi', 'ahmed.gharbi@student.com', 'Ahmed', 'Gharbi', 'password123', TRUE, NOW(), NOW()),
('salma.mansour', 'salma.mansour@student.com', 'Salma', 'Mansour', 'password123', TRUE, NOW(), NOW()),
('youssef.kacem', 'youssef.kacem@student.com', 'Youssef', 'Kacem', 'password123', TRUE, NOW(), NOW()),
('amira.bouaziz', 'amira.bouaziz@student.com', 'Amira', 'Bouaziz', 'password123', TRUE, NOW(), NOW()),
('mehdi.jebali', 'mehdi.jebali@ezlearning.com', 'Mehdi', 'Jebali', 'password123', TRUE, NOW(), NOW()),
('nour.hamdi', 'nour.hamdi@student.com', 'Nour', 'Hamdi', 'password123', TRUE, NOW(), NOW()),
('karim.sassi', 'karim.sassi@student.com', 'Karim', 'Sassi', 'password123', TRUE, NOW(), NOW());

-- Verify insertion
SELECT id, username, first_name, last_name, email, is_active FROM users;
