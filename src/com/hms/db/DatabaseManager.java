package com.hms.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_HOST = "127.0.0.1";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "hms";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static Connection connection;

    public static void initialize() {
        try {
            // Create the database if it doesn't exist
            String serverUrl = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT
                    + "?useSSL=false&allowPublicKeyRetrieval=true";
            Connection initConn = DriverManager.getConnection(serverUrl, DB_USER, DB_PASS);
            Statement initStmt = initConn.createStatement();
            initStmt.execute("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            initStmt.close();
            initConn.close();

            // Connect to the actual database
            String dbUrl = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
                    + "?useSSL=false&allowPublicKeyRetrieval=true";
            connection = DriverManager.getConnection(dbUrl, DB_USER, DB_PASS);
            System.out.println("Database connected.");
            createTables();
            DatabaseSeeder.seedIfEmpty();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        return connection;
    }

    private static void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Users table
        stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                "user_id VARCHAR(36) PRIMARY KEY, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password_hash VARCHAR(255) NOT NULL, " +
                "full_name VARCHAR(100) NOT NULL, " +
                "role VARCHAR(20) NOT NULL CHECK(role IN ('ADMIN','RECEPTIONIST','DOCTOR','NURSE')), " +
                "is_active TINYINT(1) NOT NULL DEFAULT 1, " +
                "failed_login_count INT NOT NULL DEFAULT 0, " +
                "locked_until VARCHAR(50), " +
                "force_password_change TINYINT(1) NOT NULL DEFAULT 0, " +
                "created_at VARCHAR(50) NOT NULL" +
                ") ENGINE=InnoDB");

        // Patients table
        stmt.execute("CREATE TABLE IF NOT EXISTS patients (" +
                "patient_id VARCHAR(36) PRIMARY KEY, " +
                "first_name VARCHAR(100) NOT NULL, " +
                "last_name VARCHAR(100) NOT NULL, " +
                "dob VARCHAR(20) NOT NULL, " +
                "gender VARCHAR(10) NOT NULL, " +
                "health_card_no VARCHAR(20) UNIQUE NOT NULL, " +
                "contact_info VARCHAR(255) NOT NULL, " +
                "is_voided TINYINT(1) NOT NULL DEFAULT 0, " +
                "created_by VARCHAR(36) NOT NULL, " +
                "created_at VARCHAR(50) NOT NULL, " +
                "FOREIGN KEY (created_by) REFERENCES users(user_id)" +
                ") ENGINE=InnoDB");

        // Appointments table
        stmt.execute("CREATE TABLE IF NOT EXISTS appointments (" +
                "appointment_id VARCHAR(36) PRIMARY KEY, " +
                "patient_id VARCHAR(36) NOT NULL, " +
                "doctor_id VARCHAR(36) NOT NULL, " +
                "date VARCHAR(20) NOT NULL, " +
                "time_slot VARCHAR(20) NOT NULL, " +
                "status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK(status IN ('SCHEDULED','CANCELLED','COMPLETED')), " +
                "is_voided TINYINT(1) NOT NULL DEFAULT 0, " +
                "created_by VARCHAR(36) NOT NULL, " +
                "created_at VARCHAR(50) NOT NULL, " +
                "FOREIGN KEY (patient_id) REFERENCES patients(patient_id), " +
                "FOREIGN KEY (doctor_id) REFERENCES users(user_id), " +
                "FOREIGN KEY (created_by) REFERENCES users(user_id)" +
                ") ENGINE=InnoDB");

        // Medical records table
        stmt.execute("CREATE TABLE IF NOT EXISTS medical_records (" +
                "record_id VARCHAR(36) PRIMARY KEY, " +
                "patient_id VARCHAR(36) NOT NULL, " +
                "doctor_id VARCHAR(36) NOT NULL, " +
                "appointment_id VARCHAR(36), " +
                "diagnosis TEXT NOT NULL, " +
                "treatment TEXT NOT NULL, " +
                "clinical_notes TEXT, " +
                "date_recorded VARCHAR(50) NOT NULL, " +
                "is_voided TINYINT(1) NOT NULL DEFAULT 0, " +
                "FOREIGN KEY (patient_id) REFERENCES patients(patient_id), " +
                "FOREIGN KEY (doctor_id) REFERENCES users(user_id), " +
                "FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)" +
                ") ENGINE=InnoDB");

        // Audit log table
        stmt.execute("CREATE TABLE IF NOT EXISTS audit_log (" +
                "log_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "user_id VARCHAR(36), " +
                "timestamp VARCHAR(50) NOT NULL, " +
                "action_type VARCHAR(50) NOT NULL, " +
                "target_record_id VARCHAR(36), " +
                "old_value TEXT, " +
                "new_value TEXT" +
                ") ENGINE=InnoDB");

        stmt.close();
        System.out.println("Tables created.");
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
