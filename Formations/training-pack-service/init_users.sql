-- Script d'initialisation des utilisateurs pour EzLearning
-- Base de données: easylearning_trainingpack

USE easylearning_trainingpack;

-- Supprimer les utilisateurs existants
DELETE FROM users;

-- Réinitialiser l'auto-increment
ALTER TABLE users AUTO_INCREMENT = 1;

-- Insérer les utilisateurs de test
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
('karim.sassi', 'karim.sassi@student.com', 'Karim', 'Sassi', 'password123', TRUE, NOW(), NOW()),
('leila.ben.salem', 'leila.bensalem@ezlearning.com', 'Leila', 'Ben Salem', 'password123', TRUE, NOW(), NOW()),
('omar.chedly', 'omar.chedly@student.com', 'Omar', 'Chedly', 'password123', TRUE, NOW(), NOW()),
('ines.mrad', 'ines.mrad@student.com', 'Ines', 'Mrad', 'password123', TRUE, NOW(), NOW()),
('rami.touati', 'rami.touati@ezlearning.com', 'Rami', 'Touati', 'password123', TRUE, NOW(), NOW()),
('sarra.khelifi', 'sarra.khelifi@student.com', 'Sarra', 'Khelifi', 'password123', TRUE, NOW(), NOW());

-- Vérifier l'insertion
SELECT id, username, first_name, last_name, email, is_active FROM users ORDER BY id;

-- Afficher le nombre d'utilisateurs
SELECT COUNT(*) as total_users FROM users;
