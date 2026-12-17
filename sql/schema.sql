-- CyberGuard SOC - MySQL 8.0 Database Schema
-- Execute this script before enabling db.enabled=true in config/db.properties

CREATE DATABASE IF NOT EXISTS cyberguard_soc
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cyberguard_soc;

CREATE TABLE IF NOT EXISTS admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(40) NOT NULL DEFAULT 'SOC_ADMIN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS network_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    log_timestamp DATETIME NOT NULL,
    source_ip VARCHAR(45) NOT NULL,
    destination_ip VARCHAR(45) NOT NULL DEFAULT '10.0.1.10',
    destination_port INT NOT NULL,
    protocol VARCHAR(16) NOT NULL,
    activity_type VARCHAR(32) NOT NULL,
    bytes_transferred BIGINT NOT NULL DEFAULT 0,
    traffic_status VARCHAR(16) NOT NULL DEFAULT 'ALLOW',
    data_origin VARCHAR(16) NOT NULL DEFAULT 'REAL',
    INDEX idx_logs_ip (source_ip),
    INDEX idx_logs_time (log_timestamp)
);

CREATE TABLE IF NOT EXISTS security_alerts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    source_ip VARCHAR(45) NOT NULL,
    threat_category VARCHAR(80) NOT NULL,
    severity VARCHAR(16) NOT NULL,
    risk_score INT NOT NULL DEFAULT 50,
    detection_timestamp DATETIME NOT NULL,
    description TEXT NOT NULL,
    recommended_action TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    assigned_to VARCHAR(64) NOT NULL DEFAULT 'Unassigned',
    investigation_notes TEXT NOT NULL,
    resolved_timestamp DATETIME NULL,
    resolved_by VARCHAR(64) NULL,
    activity_history TEXT NOT NULL,
    INDEX idx_alerts_status (status),
    INDEX idx_alerts_ip (source_ip)
);

CREATE TABLE IF NOT EXISTS blacklisted_ips (
    ip_address VARCHAR(45) PRIMARY KEY,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS threat_intel (
    ip_address VARCHAR(45) PRIMARY KEY,
    reputation VARCHAR(24) NOT NULL,
    threat_category VARCHAR(80) NOT NULL,
    risk_level VARCHAR(16) NOT NULL,
    risk_score INT NOT NULL,
    source_feed VARCHAR(80) NOT NULL,
    notes TEXT NOT NULL,
    first_seen DATETIME NOT NULL,
    last_seen DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS soc_settings (
    id INT PRIMARY KEY,
    brute_force_limit INT NOT NULL DEFAULT 5,
    port_scan_limit INT NOT NULL DEFAULT 6,
    flood_limit INT NOT NULL DEFAULT 15,
    large_transfer_mb INT NOT NULL DEFAULT 50,
    live_stream_enabled TINYINT(1) NOT NULL DEFAULT 0,
    live_stream_batch INT NOT NULL DEFAULT 4
);

-- Default admin accounts (Bhumi / hii123 and Ishika / hey123)
INSERT IGNORE INTO admins (username, password_hash, full_name, role)
VALUES
    ('Bhumi', '69450cb99cfb82ef97bfa90c805b8306342d344b0bd23607a3bd26eb46747990', 'Bhumi', 'SOC_ADMIN'),
    ('Ishika', '0266720d1e6117f455ed51fc0e9d2d91f90b37dbfa3b30e8356771c9a9b41731', 'Ishika', 'SOC_ADMIN');

-- Default blacklisted threat indicators
INSERT IGNORE INTO blacklisted_ips (ip_address) VALUES ('185.220.101.7'), ('45.155.205.9');
