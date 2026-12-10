-- =============================================================================
-- Diabetes Patient Record Management System (DPRMS)
-- Seed Data (100% FICTIONAL / DUMMY DATA ONLY — No Real Patient Data)
-- =============================================================================
-- Demo Logins:
--   Doctor: drsample / Doctor@123
--   Nurse:  nurse01  / Nurse@123
-- =============================================================================

USE dprms;

-- 1. Users (passwords hashed with jBCrypt)
INSERT IGNORE INTO users (id, username, password_hash, role, failed_attempts) VALUES
(1, 'drsample', '$2a$10$0cZXnk6x1Mq7vBlTARv/K.jGTKEMFi7yDBpsyUbS/HVCC/6BeJa5e', 'Doctor', 0),
(2, 'nurse01',  '$2a$10$ZrYjVehTNeD9qJQMJyLMbeiutyR4A1BFmtqxze/qVVuCHdX8Zshyi', 'Nurse',  0);

-- 2. Six Dummy Patients (Type 1, Type 2, Gestational, Prediabetes, including one ARCHIVED)
INSERT IGNORE INTO patients (id, name, age, gender, phone, diabetes_type, allergies, doctor_notes, status, archived_by, archived_on) VALUES
(101, 'Aarav Mehta',    52, 'Male',   '9000000101', 'Type 2',      'Sulfa drugs',     'Monitor morning fasting levels closely; continue low-GI diet.', 'ACTIVE',   NULL, NULL),
(102, 'Priya Nair',     27, 'Female', '9000000102', 'Type 1',      'Penicillin',      'Uses basal-bolus insulin regimen; review carb counting.',        'ACTIVE',   NULL, NULL),
(103, 'Kavita Joshi',   31, 'Female', '9000000103', 'Gestational', NULL,              'Weekly fasting and 2-hour post-meal monitoring.',                'ACTIVE',   NULL, NULL),
(104, 'Suresh Iyer',    46, 'Male',   '9000000104', 'Prediabetes', 'Aspirin',         'Lifestyle modification: 30 min daily walk and reduced sugar.',   'ACTIVE',   NULL, NULL),
(105, 'Meena Kulkarni', 59, 'Female', '9000000105', 'Type 2',      NULL,              'Stable on oral therapy; next HbA1c review in 3 months.',         'ACTIVE',   NULL, NULL),
(106, 'Vikram Rao',     64, 'Male',   '9000000106', 'Type 1',      'Latex',           'Transferred to regional clinic; record archived for reference.',  'ARCHIVED', 1,    '2026-11-15 10:30:00');

-- Reset patients AUTO_INCREMENT beyond seeded IDs
ALTER TABLE patients AUTO_INCREMENT = 107;

-- 3. Seven Blood Sugar Readings for Patient 101
-- Includes high fasting values (> 126 mg/dL) and a low value (< 70 mg/dL)
INSERT IGNORE INTO readings (id, patient_id, value, reading_type, date_time, hba1c, added_by) VALUES
(1, 101, 118.0, 'Fasting',    '2026-12-01 07:30:00', 7.4,  1),
(2, 101, 158.0, 'Fasting',    '2026-12-02 07:45:00', NULL, 2),
(3, 101, 165.0, 'After meal', '2026-12-03 14:00:00', NULL, 2),
(4, 101,  62.0, 'Random',     '2026-12-05 17:15:00', NULL, 2),
(5, 101, 142.0, 'Fasting',    '2026-12-06 07:30:00', NULL, 1),
(6, 101, 112.0, 'Fasting',    '2026-12-08 07:25:00', NULL, 2),
(7, 101, 134.0, 'After meal', '2026-12-09 13:45:00', 7.1,  1),
-- Additional sample readings for other dummy patients
(8, 102, 132.0, 'Fasting',    '2026-12-08 08:00:00', 7.6,  1),
(9, 103,  94.0, 'Fasting',    '2026-12-09 07:50:00', 5.8,  2);

-- 4. Dummy Medicines
INSERT IGNORE INTO medicines (id, patient_id, name, dose, start_date) VALUES
(1, 101, 'Metformin',       '500 mg twice daily',   '2026-09-01'),
(2, 101, 'Glimepiride',     '1 mg before breakfast','2026-11-10'),
(3, 102, 'Insulin Glargine','14 units at bedtime',  '2026-06-15');

-- 5. Initial Audit Log Entries
INSERT IGNORE INTO audit_log (id, timestamp, user_id, role, patient_id, action) VALUES
(1, '2026-11-15 10:30:00', 1, 'Doctor', 106, 'ARCHIVE'),
(2, '2026-12-08 08:05:00', 2, 'Nurse',  101, 'ADD'),
(3, '2026-12-09 13:50:00', 1, 'Doctor', 101, 'VIEW');
