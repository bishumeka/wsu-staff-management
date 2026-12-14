-- ============================================================
-- WSU Staff Management (HR) System - Database Setup Script
-- Course: Java Programming (CoSc3053) | Group 7
-- Compatible with MySQL 8.x / 9.x and MariaDB (XAMPP)
-- ============================================================

DROP DATABASE IF EXISTS wsu_hr_db;

CREATE DATABASE wsu_hr_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE wsu_hr_db;

-- 1. Departments Table
CREATE TABLE departments (
    department_id     INT AUTO_INCREMENT PRIMARY KEY,
    department_code   VARCHAR(10)  NOT NULL UNIQUE,
    department_name   VARCHAR(100) NOT NULL UNIQUE,
    building_location VARCHAR(100),
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Positions Table
CREATE TABLE positions (
    position_id     INT AUTO_INCREMENT PRIMARY KEY,
    position_title  VARCHAR(100)   NOT NULL UNIQUE,
    base_salary     DECIMAL(12, 2) NOT NULL,
    employment_type ENUM('ACADEMIC', 'ADMINISTRATIVE', 'TECHNICAL') NOT NULL,
    description     VARCHAR(255),
    CONSTRAINT chk_position_salary CHECK (base_salary > 0)
) ENGINE=InnoDB;

-- 3. Users Table (BCrypt hashes are stored in password_hash)
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)            NOT NULL UNIQUE,
    password_hash VARCHAR(255)           NOT NULL,
    role          ENUM('ADMIN', 'STAFF') NOT NULL DEFAULT 'STAFF',
    is_active     BOOLEAN                NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP              NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 4. Staff Table
CREATE TABLE staff (
    staff_id      INT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(20)                               NOT NULL UNIQUE,
    user_id       INT                                       NULL UNIQUE,
    first_name    VARCHAR(50)                               NOT NULL,
    last_name     VARCHAR(50)                               NOT NULL,
    gender        ENUM('MALE', 'FEMALE')                    NOT NULL,
    email         VARCHAR(100)                              NOT NULL UNIQUE,
    phone         VARCHAR(20)                               NOT NULL UNIQUE,
    department_id INT                                       NOT NULL,
    position_id   INT                                       NOT NULL,
    hire_date     DATE                                      NOT NULL,
    salary        DECIMAL(12, 2)                            NOT NULL,
    status        ENUM('ACTIVE', 'ON_LEAVE', 'INACTIVE')    NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP                                 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_staff_salary CHECK (salary > 0),
    CONSTRAINT fk_staff_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_staff_department
        FOREIGN KEY (department_id) REFERENCES departments(department_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_staff_position
        FOREIGN KEY (position_id) REFERENCES positions(position_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5. Leave Requests Table
CREATE TABLE leave_requests (
    leave_id     INT AUTO_INCREMENT PRIMARY KEY,
    staff_id     INT                                                                NOT NULL,
    leave_type   ENUM('ANNUAL', 'SICK', 'MATERNITY', 'PATERNITY', 'UNPAID', 'STUDY') NOT NULL,
    start_date   DATE                                                               NOT NULL,
    end_date     DATE                                                               NOT NULL,
    reason       TEXT                                                               NOT NULL,
    status       ENUM('PENDING', 'APPROVED', 'REJECTED')                            NOT NULL DEFAULT 'PENDING',
    reviewed_by  INT                                                                NULL,
    requested_at TIMESTAMP                                                          NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_leave_dates CHECK (end_date >= start_date),
    CONSTRAINT fk_leave_staff
        FOREIGN KEY (staff_id) REFERENCES staff(staff_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_leave_reviewer
        FOREIGN KEY (reviewed_by) REFERENCES users(user_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- Sample Demonstration Data
-- ============================================================

INSERT INTO departments (department_code, department_name, building_location) VALUES
('CS',  'Computer Science',       'Informatics Block A'),
('SE',  'Software Engineering',   'Informatics Block B'),
('IT',  'Information Technology', 'Informatics Block A'),
('HR',  'Human Resources',        'Administration Building'),
('FIN', 'Finance Office',         'Administration Building');

INSERT INTO positions (position_title, base_salary, employment_type, description) VALUES
('Lecturer',             18500.00, 'ACADEMIC',       'Delivers undergraduate lectures and advises students'),
('Assistant Professor',  24000.00, 'ACADEMIC',       'Leads courses, research, and senior projects'),
('Lab Assistant',        12500.00, 'TECHNICAL',      'Maintains computer labs and assists practical sessions'),
('HR Officer',           16000.00, 'ADMINISTRATIVE', 'Manages recruitment, staff records, and leave tracking'),
('System Administrator', 20000.00, 'TECHNICAL',      'Administers campus servers and internal software');

-- NOTE: Placeholders below will be replaced automatically with real BCrypt hashes
-- by the Java app's startup seeder (PasswordInitializer) in Phase 2.
INSERT INTO users (username, password_hash, role, is_active) VALUES
('admin',  'PENDING_BCRYPT_HASH_ADMIN',  'ADMIN', TRUE),
('staff1', 'PENDING_BCRYPT_HASH_STAFF1', 'STAFF', TRUE),
('staff2', 'PENDING_BCRYPT_HASH_STAFF2', 'STAFF', TRUE);

INSERT INTO staff (
    employee_code, user_id, first_name, last_name, gender,
    email, phone, department_id, position_id, hire_date, salary, status
) VALUES
('WSU-STF-001', 1,    'Dawit',   'Bekele',   'MALE',   'dawit.bekele@wsu.edu.et',   '+251911234501', 4, 4, '2021-09-15', 17500.00, 'ACTIVE'),
('WSU-STF-002', 2,    'Selam',   'Tadesse',  'FEMALE', 'selam.tadesse@wsu.edu.et',  '+251911234502', 1, 1, '2022-02-01', 19000.00, 'ACTIVE'),
('WSU-STF-003', 3,    'Bereket', 'Alemu',    'MALE',   'bereket.alemu@wsu.edu.et',  '+251911234503', 2, 2, '2020-10-10', 25000.00, 'ON_LEAVE'),
('WSU-STF-004', NULL, 'Hanna',   'Girma',    'FEMALE', 'hanna.girma@wsu.edu.et',    '+251911234504', 1, 3, '2023-03-20', 13000.00, 'ACTIVE'),
('WSU-STF-005', NULL, 'Yonas',   'Mulugeta', 'MALE',   'yonas.mulugeta@wsu.edu.et', '+251911234505', 3, 5, '2022-07-05', 21000.00, 'ACTIVE');

INSERT INTO leave_requests (staff_id, leave_type, start_date, end_date, reason, status, reviewed_by) VALUES
(3, 'ANNUAL', '2026-12-10', '2026-12-20', 'Scheduled annual family leave', 'APPROVED', 1),
(2, 'SICK',   '2026-12-16', '2026-12-18', 'Medical checkup and rest',      'PENDING',  NULL),
(4, 'STUDY',  '2027-01-05', '2027-01-12', 'Workshop and exam preparation', 'PENDING',  NULL);
