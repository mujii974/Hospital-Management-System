-- MySQL/MariaDB Schema for Hospital Management System (HMS)
-- Run this in phpMyAdmin or MySQL CLI to set up the database.
-- The Java app also creates these tables automatically on startup.

CREATE DATABASE IF NOT EXISTS hms;
USE hms;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK(role IN ('ADMIN','RECEPTIONIST','DOCTOR','NURSE')),
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    failed_login_count INT NOT NULL DEFAULT 0,
    locked_until VARCHAR(50),
    force_password_change TINYINT(1) NOT NULL DEFAULT 0,
    created_at VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

-- Patients table
CREATE TABLE IF NOT EXISTS patients (
    patient_id VARCHAR(36) PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    dob VARCHAR(20) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    health_card_no VARCHAR(20) UNIQUE NOT NULL,
    contact_info VARCHAR(255) NOT NULL,
    is_voided TINYINT(1) NOT NULL DEFAULT 0,
    created_by VARCHAR(36) NOT NULL,
    created_at VARCHAR(50) NOT NULL,
    FOREIGN KEY (created_by) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- Appointments table
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id VARCHAR(36) PRIMARY KEY,
    patient_id VARCHAR(36) NOT NULL,
    doctor_id VARCHAR(36) NOT NULL,
    date VARCHAR(20) NOT NULL,
    time_slot VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK(status IN ('SCHEDULED','CANCELLED','COMPLETED')),
    is_voided TINYINT(1) NOT NULL DEFAULT 0,
    created_by VARCHAR(36) NOT NULL,
    created_at VARCHAR(50) NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (doctor_id) REFERENCES users(user_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- Medical records table
CREATE TABLE IF NOT EXISTS medical_records (
    record_id VARCHAR(36) PRIMARY KEY,
    patient_id VARCHAR(36) NOT NULL,
    doctor_id VARCHAR(36) NOT NULL,
    appointment_id VARCHAR(36),
    diagnosis TEXT NOT NULL,
    treatment TEXT NOT NULL,
    clinical_notes TEXT,
    date_recorded VARCHAR(50) NOT NULL,
    is_voided TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (doctor_id) REFERENCES users(user_id),
    FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)
) ENGINE=InnoDB;

-- Audit log table
CREATE TABLE IF NOT EXISTS audit_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(36),
    timestamp VARCHAR(50) NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    target_record_id VARCHAR(36),
    old_value TEXT,
    new_value TEXT
) ENGINE=InnoDB;
