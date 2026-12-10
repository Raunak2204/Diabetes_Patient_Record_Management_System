-- =============================================================================
-- Diabetes Patient Record Management System (DPRMS)
-- Database Schema for MySQL 8 (Exactly 5 tables)
-- Note: Records are archived, never deleted.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS dprms
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dprms;

-- 1. Users table (Doctors and Nurses)
CREATE TABLE IF NOT EXISTS users (
    id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    failed_attempts INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    CONSTRAINT chk_users_role CHECK (role IN ('Doctor', 'Nurse'))
) ENGINE=InnoDB;

-- 2. Patients table (starts at ID 101 for clinic record numbers)
CREATE TABLE IF NOT EXISTS patients (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    diabetes_type VARCHAR(30) NOT NULL,
    allergies TEXT NULL,
    doctor_notes TEXT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    archived_by INT NULL,
    archived_on DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_patients_status CHECK (status IN ('ACTIVE', 'ARCHIVED')),
    CONSTRAINT fk_patients_archived_by FOREIGN KEY (archived_by) REFERENCES users(id)
) ENGINE=InnoDB AUTO_INCREMENT=101;

-- 3. Blood sugar and HbA1c readings table
CREATE TABLE IF NOT EXISTS readings (
    id INT NOT NULL AUTO_INCREMENT,
    patient_id INT NOT NULL,
    value DECIMAL(6,1) NOT NULL,
    reading_type VARCHAR(20) NOT NULL,
    date_time DATETIME NOT NULL,
    hba1c DECIMAL(4,1) NULL,
    added_by INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_readings_type CHECK (reading_type IN ('Fasting', 'After meal', 'Random')),
    CONSTRAINT fk_readings_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_readings_added_by FOREIGN KEY (added_by) REFERENCES users(id)
) ENGINE=InnoDB;

-- 4. Medicines table
CREATE TABLE IF NOT EXISTS medicines (
    id INT NOT NULL AUTO_INCREMENT,
    patient_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    dose VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_medicines_patient FOREIGN KEY (patient_id) REFERENCES patients(id)
) ENGINE=InnoDB;

-- 5. Audit log table (tracks VIEW, ADD, EDIT, ARCHIVE)
CREATE TABLE IF NOT EXISTS audit_log (
    id INT NOT NULL AUTO_INCREMENT,
    timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id INT NOT NULL,
    role VARCHAR(20) NOT NULL,
    patient_id INT NULL,
    action VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_audit_action CHECK (action IN ('VIEW', 'ADD', 'EDIT', 'ARCHIVE')),
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_audit_patient FOREIGN KEY (patient_id) REFERENCES patients(id)
) ENGINE=InnoDB;
