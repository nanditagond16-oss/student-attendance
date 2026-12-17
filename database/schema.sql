CREATE DATABASE IF NOT EXISTS smart_attendance
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_attendance;

CREATE TABLE IF NOT EXISTS students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  usn VARCHAR(30) NOT NULL UNIQUE,
  branch VARCHAR(80) NOT NULL,
  semester TINYINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CHECK (semester BETWEEN 1 AND 8)
);

CREATE TABLE IF NOT EXISTS attendance (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  attendance_date DATE NOT NULL,
  status ENUM('PRESENT','ABSENT') NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_attendance_student FOREIGN KEY (student_id)
    REFERENCES students(id) ON DELETE CASCADE,
  CONSTRAINT uq_attendance_student_date UNIQUE (student_id, attendance_date),
  INDEX idx_attendance_date (attendance_date)
);
