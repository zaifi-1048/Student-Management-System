package com.huzaifa.sms.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles the SQLite connection lifecycle and one-time schema setup.
 * A single shared connection is reused across all DAOs (fine for a
 * desktop Swing app which is effectively single-user / single-threaded
 * on the DB access side).
 */
public final class DatabaseManager {

    private static final String DB_FILE = "student_management.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private static Connection connection;

    private DatabaseManager() {
    }

    public static synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                // Enforce FK constraints (SQLite disables them by default)
                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
                initializeSchema();
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found on classpath.", e);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database: " + e.getMessage(), e);
        }
        return connection;
    }

    private static void initializeSchema() throws SQLException {
        String students = """
                CREATE TABLE IF NOT EXISTS students (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    roll_no         TEXT NOT NULL UNIQUE,
                    name            TEXT NOT NULL,
                    email           TEXT,
                    phone           TEXT,
                    department      TEXT,
                    enrollment_date TEXT
                );
                """;

        String courses = """
                CREATE TABLE IF NOT EXISTS courses (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    course_code   TEXT NOT NULL UNIQUE,
                    course_name   TEXT NOT NULL,
                    credit_hours  INTEGER NOT NULL DEFAULT 3
                );
                """;

        String enrollments = """
                CREATE TABLE IF NOT EXISTS enrollments (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id  INTEGER NOT NULL,
                    course_id   INTEGER NOT NULL,
                    semester    TEXT,
                    grade       TEXT,
                    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                    FOREIGN KEY (course_id)  REFERENCES courses(id)  ON DELETE CASCADE,
                    UNIQUE(student_id, course_id, semester)
                );
                """;

        try (Statement st = connection.createStatement()) {
            st.execute(students);
            st.execute(courses);
            st.execute(enrollments);
        }
    }

    public static synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {
        }
    }
}
