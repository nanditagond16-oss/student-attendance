package com.smartattendance.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** One small JDBC boundary; configure DB_URL, DB_USER and DB_PASSWORD to use persistent MySQL. */
public final class DatabaseConnection {
    private DatabaseConnection() {}
    public static boolean isConfigured() { return System.getenv("DB_URL") != null && !System.getenv("DB_URL").isBlank(); }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        if (url == null || url.isBlank()) throw new SQLException("DB_URL is not configured.");
        String user = System.getenv().getOrDefault("DB_USER", "root");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    public static void initializeSchema() throws SQLException {
        if (!isConfigured()) return;
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS students (id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(100) NOT NULL, usn VARCHAR(30) NOT NULL UNIQUE, branch VARCHAR(80) NOT NULL, semester TINYINT NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CHECK (semester BETWEEN 1 AND 8))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS attendance (id BIGINT PRIMARY KEY AUTO_INCREMENT, student_id BIGINT NOT NULL, attendance_date DATE NOT NULL, status ENUM('PRESENT','ABSENT') NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, CONSTRAINT uq_attendance_student_date UNIQUE (student_id, attendance_date), INDEX idx_attendance_date (attendance_date))");
        }
    }
}
