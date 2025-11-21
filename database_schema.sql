-- Script de création de la base de données travel_buddy pour XAMPP
-- À exécuter dans phpMyAdmin

-- Création de la base de données
CREATE DATABASE IF NOT EXISTS travel_buddy;
USE travel_buddy;

-- Table des villes
CREATE TABLE IF NOT EXISTS cities (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    description TEXT,
    image_url TEXT
);

-- Table des utilisateurs
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    profile_image_url TEXT,
    verification_token VARCHAR(255) UNIQUE,
    is_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des favoris
CREATE TABLE IF NOT EXISTS favorites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    city_id INT NOT NULL,
    user_id INT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (city_id) REFERENCES cities(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Table des contacts
CREATE TABLE IF NOT EXISTS contacts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    city_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    note TEXT,
    FOREIGN KEY (city_id) REFERENCES cities(id) ON DELETE CASCADE
);

-- Table des entrées de journal
CREATE TABLE IF NOT EXISTS journal_entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    city_id INT NOT NULL,
    user_id INT NOT NULL,
    photo_path TEXT NOT NULL,
    caption TEXT,
    latitude DOUBLE,
    longitude DOUBLE,
    created_at BIGINT NOT NULL,
    FOREIGN KEY (city_id) REFERENCES cities(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insertion de données de test - Villes
INSERT INTO cities (name, country, description, image_url) VALUES
('Paris', 'France', 'La ville de l\'amour avec la Tour Eiffel et beaucoup de sites historiques.', 'https://images.unsplash.com/photo-1502602898657-3e91760cbb34?ixlib=rb-4.0.3&q=85'),
('Londres', 'Royaume-Uni', 'Capitale du Royaume-Uni connue pour Big Ben et Buckingham Palace.', 'https://images.unsplash.com/photo-1513635269975-59663e0ac1ad?ixlib=rb-4.0.3&q=85'),
('New York', 'États-Unis', 'La ville qui ne dort jamais avec l\'Empire State Building et Central Park.', 'https://images.unsplash.com/photo-1496442226666-8d4d0e62e6e9?ixlib=rb-4.0.3&q=85'),
('Tokyo', 'Japon', 'Mélange fascinant de tradition et de technologie moderne.', 'https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?ixlib=rb-4.0.3&q=85'),
('Rome', 'Italie', 'Ville historique avec le Colisée et le Vatican.', 'https://images.unsplash.com/photo-1515542622106-78bda8ba0e5b?ixlib=rb-4.0.3&q=85');

-- Insertion de données de test - Utilisateur
INSERT INTO users (username, email, password_hash, is_verified) VALUES
('testuser', 'test@example.com', 'password', TRUE); 