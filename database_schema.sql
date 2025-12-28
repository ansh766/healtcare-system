-- Healthcare Management System Database Schema
-- Enhanced with Role-Based Access Control and Appointment Management

-- Create database
CREATE DATABASE IF NOT EXISTS Onlinehealthcare_management_system;
USE Onlinehealthcare_management_system;

-- Users table with role-based access control
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    phone VARCHAR(20),
    role ENUM('PATIENT', 'DOCTOR', 'ADMIN', 'RECEPTIONIST') NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50)
);

-- Appointments table for scheduling system
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id VARCHAR(50) PRIMARY KEY,
    patient_id VARCHAR(50) NOT NULL,
    patient_name VARCHAR(200) NOT NULL,
    patient_email VARCHAR(150),
    patient_phone VARCHAR(20),
    doctor_id VARCHAR(50) NOT NULL,
    doctor_name VARCHAR(200) NOT NULL,
    appointment_datetime DATETIME NOT NULL,
    purpose TEXT,
    status ENUM('SCHEDULED', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'NO_SHOW') DEFAULT 'SCHEDULED',
    notes TEXT,
    reminder_sent BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_appointment_datetime (appointment_datetime),
    INDEX idx_status (status)
);

-- Access log table for security auditing
CREATE TABLE IF NOT EXISTS access_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50),
    username VARCHAR(100),
    role VARCHAR(20),
    action VARCHAR(100),
    details TEXT,
    ip_address VARCHAR(45),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_timestamp (timestamp),
    INDEX idx_action (action)
);

-- Notification queue table for email/SMS reminders
CREATE TABLE IF NOT EXISTS notification_queue (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id VARCHAR(50),
    recipient_email VARCHAR(150),
    recipient_phone VARCHAR(20),
    notification_type ENUM('EMAIL', 'SMS', 'BOTH') DEFAULT 'EMAIL',
    message_type ENUM('CONFIRMATION', 'REMINDER', 'CANCELLATION') NOT NULL,
    message_content TEXT,
    scheduled_time DATETIME,
    sent_time DATETIME NULL,
    status ENUM('PENDING', 'SENT', 'FAILED') DEFAULT 'PENDING',
    retry_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_scheduled_time (scheduled_time),
    INDEX idx_status (status)
);

-- Insert default admin user
INSERT IGNORE INTO users (user_id, username, password, full_name, email, phone, role, is_active, created_at) 
VALUES 
('ADMIN001', 'admin', 'admin123', 'System Administrator', 'admin@healthcare.com', '1234567890', 'ADMIN', TRUE, NOW()),
('DOC001', 'doctor1', 'doc123', 'Dr. John Smith', 'doctor1@healthcare.com', '1234567891', 'DOCTOR', TRUE, NOW()),
('REC001', 'reception', 'rec123', 'Reception Staff', 'reception@healthcare.com', '1234567892', 'RECEPTIONIST', TRUE, NOW());

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_appointments_datetime_doctor ON appointments(doctor_id, appointment_datetime);
CREATE INDEX IF NOT EXISTS idx_appointments_patient_datetime ON appointments(patient_id, appointment_datetime);
CREATE INDEX IF NOT EXISTS idx_users_role_active ON users(role, is_active);

COMMIT;