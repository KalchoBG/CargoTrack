-- ============================================
-- CargoTrack – SQL схема (генерирана от Hibernate)
-- База: cargo_track_db (MySQL 8, utf8mb4)
-- ============================================
-- Таблиците се създават АВТОМАТИЧНО при стартиране
-- на приложението (spring.jpa.hibernate.ddl-auto=update).
-- Този файл е само за справка.
-- ============================================

CREATE DATABASE IF NOT EXISTS cargo_track_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cargo_track_db;

-- ----- Клиенти -----
CREATE TABLE IF NOT EXISTS clients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    eik VARCHAR(30) NOT NULL UNIQUE,
    phone VARCHAR(30),
    email VARCHAR(100),
    type ENUM('PRIVATE', 'COMPANY') NOT NULL,
    loyal_customer BIT NOT NULL DEFAULT 0,
    deleted BIT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----- Шофьори -----
CREATE TABLE IF NOT EXISTS drivers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    license_number VARCHAR(30) NOT NULL UNIQUE,
    categories VARCHAR(50),
    status ENUM('FREE', 'ON_TRIP', 'ON_LEAVE') NOT NULL DEFAULT 'FREE',
    deleted BIT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----- Превозни средства -----
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_number VARCHAR(20) NOT NULL UNIQUE,
    max_weight_kg DOUBLE NOT NULL,
    max_volume_m3 DOUBLE NOT NULL,
    fuel_consumption_per100km DOUBLE NOT NULL,
    status ENUM('AVAILABLE', 'ON_TRIP', 'IN_REPAIR', 'RETIRED') NOT NULL DEFAULT 'AVAILABLE',
    deleted BIT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----- Курсове -----
CREATE TABLE IF NOT EXISTS trips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    driver_id BIGINT NOT NULL,
    departure_date DATETIME NOT NULL,
    expected_arrival DATETIME NOT NULL,
    status ENUM('PLANNED', 'ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PLANNED',
    deleted BIT NOT NULL DEFAULT 0,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    FOREIGN KEY (driver_id) REFERENCES drivers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----- Заявки (товарителници) -----
CREATE TABLE IF NOT EXISTS shipments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    waybill_number VARCHAR(40) NOT NULL UNIQUE,
    client_id BIGINT NOT NULL,
    trip_id BIGINT NULL,
    origin_city VARCHAR(100) NOT NULL,
    destination_city VARCHAR(100) NOT NULL,
    distance_km DOUBLE NOT NULL,
    weight_kg DOUBLE NOT NULL,
    volume_m3 DOUBLE NOT NULL,
    base_price_per_km DOUBLE NOT NULL,
    status ENUM('NEW', 'ASSIGNED', 'IN_TRANSIT', 'DELIVERED', 'REJECTED') NOT NULL DEFAULT 'NEW',
    created_at DATETIME NOT NULL,
    deleted BIT NOT NULL DEFAULT 0,
    FOREIGN KEY (client_id) REFERENCES clients(id),
    FOREIGN KEY (trip_id) REFERENCES trips(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----- Потребител за приложението -----
CREATE USER IF NOT EXISTS 'cargotrack'@'localhost' IDENTIFIED BY 'cargotrack2025';
GRANT ALL PRIVILEGES ON cargo_track_db.* TO 'cargotrack'@'localhost';
FLUSH PRIVILEGES;
