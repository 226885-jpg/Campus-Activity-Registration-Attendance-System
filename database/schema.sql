CREATE DATABASE IF NOT EXISTS campus_activity_system;
USE campus_activity_system;

CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(30),
    programme VARCHAR(100) NOT NULL,
    year_of_study INT NOT NULL
);

CREATE TABLE IF NOT EXISTS activities (
    activity_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    activity_date DATE NOT NULL,
    venue VARCHAR(120) NOT NULL,
    capacity INT NOT NULL,
    description VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS registrations (
    registration_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    status VARCHAR(30) DEFAULT 'REGISTERED' NOT NULL,
    CONSTRAINT fk_reg_student FOREIGN KEY (student_id) REFERENCES students(student_id),
    CONSTRAINT fk_reg_activity FOREIGN KEY (activity_id) REFERENCES activities(activity_id),
    CONSTRAINT uq_student_activity UNIQUE (student_id, activity_id)
);

CREATE TABLE IF NOT EXISTS attendance_records (
    attendance_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_id BIGINT NOT NULL UNIQUE,
    attendance_status VARCHAR(20) DEFAULT 'PENDING' NOT NULL,
    remarks VARCHAR(255),
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_att_registration FOREIGN KEY (registration_id) REFERENCES registrations(registration_id)
);

CREATE OR REPLACE VIEW tracking AS
SELECT
    ar.attendance_id,
    s.student_name,
    s.email,
    a.activity_name,
    a.activity_date,
    ar.attendance_status,
    ar.remarks,
    ar.recorded_at
FROM attendance_records ar
JOIN registrations r ON ar.registration_id = r.registration_id
JOIN students s ON r.student_id = s.student_id
JOIN activities a ON r.activity_id = a.activity_id;

INSERT INTO students (student_name, email, phone, programme, year_of_study)
VALUES
    ('Aisha Rahman', 'aisha.rahman@student.edu', '0123456789', 'Computer Science', 2),
    ('Daniel Lee', 'daniel.lee@student.edu', '0112233445', 'Information Systems', 3),
    ('Nur Iman', 'nur.iman@student.edu', '0139988776', 'Software Engineering', 1),
    ('Kevin Tan', 'kevin.tan@student.edu', '0167788990', 'Data Analytics', 4);

INSERT INTO activities (activity_name, category, activity_date, venue, capacity, description)
VALUES
    ('Database Design Workshop', 'Workshop', '2026-07-05', 'Lab 2', 40, 'Hands-on ERD and SQL workshop for students.'),
    ('Campus Coding Challenge', 'Competition', '2026-07-06', 'Main Hall', 80, 'Team-based coding activity for campus participants.'),
    ('AI Career Talk', 'Seminar', '2026-07-08', 'Auditorium A', 120, 'Industry speaker session about AI career pathways.'),
    ('Cybersecurity Awareness Booth', 'Campaign', '2026-07-10', 'Student Centre', 60, 'Campus awareness activity with registration and attendance tracking.');

INSERT INTO registrations (student_id, activity_id, status)
VALUES
    (1, 1, 'REGISTERED'),
    (2, 2, 'REGISTERED'),
    (3, 3, 'REGISTERED');

INSERT INTO attendance_records (registration_id, attendance_status, remarks)
VALUES
    (1, 'PRESENT', 'Checked in at registration desk'),
    (2, 'PENDING', 'Awaiting event day check-in');
