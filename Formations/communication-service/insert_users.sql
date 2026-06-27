-- Insertion des utilisateurs de test dans la base easylearning_trainingpack

USE easylearning_trainingpack;

-- Supprimer les utilisateurs existants si nécessaire
-- DELETE FROM user;

-- Insérer les utilisateurs
INSERT INTO user (first_name, last_name, email, role) VALUES
('Mohamed', 'Ben Ali', 'mohamed.benali@ezlearning.com', 'INSTRUCTOR'),
('Fatma', 'Trabelsi', 'fatma.trabelsi@ezlearning.com', 'INSTRUCTOR'),
('Ahmed', 'Gharbi', 'ahmed.gharbi@student.com', 'STUDENT'),
('Salma', 'Mansour', 'salma.mansour@student.com', 'STUDENT'),
('Youssef', 'Kacem', 'youssef.kacem@student.com', 'STUDENT'),
('Amira', 'Bouaziz', 'amira.bouaziz@student.com', 'STUDENT'),
('Mehdi', 'Jebali', 'mehdi.jebali@ezlearning.com', 'INSTRUCTOR'),
('Nour', 'Hamdi', 'nour.hamdi@student.com', 'STUDENT'),
('Karim', 'Sassi', 'karim.sassi@student.com', 'STUDENT'),
('Admin', 'System', 'admin@ezlearning.com', 'ADMIN');

SELECT * FROM user;
