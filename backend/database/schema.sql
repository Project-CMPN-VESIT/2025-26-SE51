DROP DATABASE IF EXISTS kisansaathi_db;
CREATE DATABASE kisansaathi_db;
USE kisansaathi_db;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    mobile VARCHAR(10) UNIQUE NOT NULL,
    pin VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE mandis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    lat DECIMAL(10, 8) NOT NULL,
    lon DECIMAL(11, 8) NOT NULL
);

CREATE TABLE market_prices (
    id INT AUTO_INCREMENT PRIMARY KEY,
    mandi_name VARCHAR(100) NOT NULL,
    crop_name VARCHAR(50) NOT NULL,
    price INT NOT NULL,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_mandi_crop (mandi_name, crop_name)
);

CREATE TABLE weather_cache (
    location VARCHAR(100) PRIMARY KEY,
    temp DECIMAL(5,2),
    `condition` VARCHAR(50),
    humidity INT,
    wind_speed DECIMAL(5,2),
    rain DECIMAL(5,2),
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- SEED DATA (Exact Matches)
INSERT INTO mandis (name, lat, lon) VALUES
('Yavatmal', 20.3888, 78.1204),
('Wardha', 20.7453, 78.6022),
('Amravati', 20.9320, 77.7523),
('Nagpur', 21.1458, 79.0882),
('Pune', 18.5204, 73.8567),
('Mumbai', 19.0760, 72.8777),
('Nashik', 19.9975, 73.7898);

INSERT INTO market_prices (mandi_name, crop_name, price) VALUES
('Yavatmal', 'Cotton', 7550),
('Nagpur', 'Cotton', 7900),
('Pune', 'Soyabean', 4800),
('Yavatmal', 'Wheat', 2400)
ON DUPLICATE KEY UPDATE price=VALUES(price);