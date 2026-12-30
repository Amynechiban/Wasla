-- Wasla : creation de la base, de l'utilisateur et de la table des comptes
-- A executer UNE fois en tant que root (MySQL Workbench ou console mysql)
-- Remplacer CHANGE_MOI par le DB_PASSWORD de votre fichier .env

CREATE DATABASE IF NOT EXISTS wasla CHARACTER SET utf8mb4;

CREATE USER IF NOT EXISTS 'wasla_app'@'localhost' IDENTIFIED BY 'alorsondance';
GRANT SELECT, INSERT, UPDATE, DELETE ON wasla.* TO 'wasla_app'@'localhost';
FLUSH PRIVILEGES;

USE wasla;

CREATE TABLE IF NOT EXISTS comptes (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role     ENUM('Client', 'Restaurateur', 'Livreur') NOT NULL,
    nom      VARCHAR(100) NOT NULL
);

INSERT IGNORE INTO comptes (username, password, role, nom) VALUES
    ('amine',   'amine123',   'Client',       'Amine'),
    ('sara',    'sara123',    'Client',       'Sara'),
    ('hassan',  'hassan123',  'Restaurateur', 'Hassan'),
    ('leila',   'leila123',   'Restaurateur', 'Leila'),
    ('youssef', 'youssef123', 'Livreur',      'Youssef'),
    ('karim',   'karim123',   'Livreur',      'Karim'),
    ('omar',    'omar123',    'Livreur',      'Omar');
