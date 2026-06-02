-- ============================================
-- Hospital OPD Billing System - Database Schema
-- Version: 2.0 (Enhanced)
-- ============================================

CREATE DATABASE IF NOT EXISTS hospital_opd;
USE hospital_opd;

-- -----------------------------------------------
-- Table: patients (Registration)
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15) NOT NULL,
    age INT,
    gender ENUM('Male', 'Female', 'Other'),
    address TEXT,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------------------------
-- Table: doctors
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100),
    available BOOLEAN DEFAULT TRUE
);

-- -----------------------------------------------
-- Table: opd_queue (Token & Queue)
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS opd_queue (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    token_number INT NOT NULL,
    doctor_id INT,
    status ENUM('WAITING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'WAITING',
    appointment_date DATE DEFAULT (CURDATE()),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id),
    FOREIGN KEY (doctor_id) REFERENCES doctors(id)
);

-- -----------------------------------------------
-- Table: opd_billing
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS opd_billing (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    queue_id INT,
    consultation_fee DECIMAL(10,2) DEFAULT 0.00,
    service_charge DECIMAL(10,2) DEFAULT 0.00,
    medicine_charge DECIMAL(10,2) DEFAULT 0.00,
    discount DECIMAL(10,2) DEFAULT 0.00,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_status ENUM('PENDING', 'PAID', 'CANCELLED') DEFAULT 'PENDING',
    payment_mode ENUM('CASH', 'CARD', 'UPI') DEFAULT 'CASH',
    bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id),
    FOREIGN KEY (queue_id) REFERENCES opd_queue(id)
);

-- -----------------------------------------------
-- Table: admin_users
-- -----------------------------------------------
CREATE TABLE IF NOT EXISTS admin_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    role ENUM('SUPER_ADMIN', 'STAFF') DEFAULT 'STAFF'
);

-- -----------------------------------------------
-- Sample Data
-- -----------------------------------------------
INSERT INTO doctors (name, specialization) VALUES
('Dr. Rajesh Kumar', 'General Physician'),
('Dr. Priya Sharma', 'Cardiology'),
('Dr. Anil Mehta', 'Orthopedics'),
('Dr. Sunita Rao', 'Pediatrics');

INSERT INTO admin_users (username, password, email, role) VALUES
('admin', 'admin123', 'admin@hospital.com', 'SUPER_ADMIN');
