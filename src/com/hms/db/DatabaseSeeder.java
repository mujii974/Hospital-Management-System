package com.hms.db;

import com.hms.security.PasswordUtil;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

public class DatabaseSeeder {

    public static void seedIfEmpty() {
        try {
            // Check if any users exist
            PreparedStatement check = DatabaseManager.getConnection()
                    .prepareStatement("SELECT COUNT(*) FROM users");
            ResultSet rs = check.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            check.close();

            if (count == 0) {
                // Seed default admin account
                String sql = "INSERT INTO users (user_id, username, password_hash, full_name, " +
                        "role, is_active, failed_login_count, force_password_change, created_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
                ps.setString(1, UUID.randomUUID().toString());
                ps.setString(2, "admin");
                ps.setString(3, PasswordUtil.hashPassword("admin123"));
                ps.setString(4, "System Administrator");
                ps.setString(5, "ADMIN");
                ps.setInt(6, 1);
                ps.setInt(7, 0);
                ps.setInt(8, 0);
                ps.setString(9, LocalDateTime.now().toString());
                ps.executeUpdate();
                ps.close();

                // Seed default receptionist account
                PreparedStatement ps2 = DatabaseManager.getConnection().prepareStatement(sql);
                ps2.setString(1, UUID.randomUUID().toString());
                ps2.setString(2, "reception");
                ps2.setString(3, PasswordUtil.hashPassword("reception123"));
                ps2.setString(4, "Front Desk Receptionist");
                ps2.setString(5, "RECEPTIONIST");
                ps2.setInt(6, 1);
                ps2.setInt(7, 0);
                ps2.setInt(8, 0);
                ps2.setString(9, LocalDateTime.now().toString());
                ps2.executeUpdate();
                ps2.close();

                // Seed default doctor account
                PreparedStatement ps3 = DatabaseManager.getConnection().prepareStatement(sql);
                ps3.setString(1, UUID.randomUUID().toString());
                ps3.setString(2, "doctor");
                ps3.setString(3, PasswordUtil.hashPassword("doctor123"));
                ps3.setString(4, "Dr. Sarah Smith");
                ps3.setString(5, "DOCTOR");
                ps3.setInt(6, 1);
                ps3.setInt(7, 0);
                ps3.setInt(8, 0);
                ps3.setString(9, LocalDateTime.now().toString());
                ps3.executeUpdate();
                ps3.close();

                // Seed default nurse account
                PreparedStatement ps4 = DatabaseManager.getConnection().prepareStatement(sql);
                ps4.setString(1, UUID.randomUUID().toString());
                ps4.setString(2, "nurse");
                ps4.setString(3, PasswordUtil.hashPassword("nurse123"));
                ps4.setString(4, "Nurse Emily Johnson");
                ps4.setString(5, "NURSE");
                ps4.setInt(6, 1);
                ps4.setInt(7, 0);
                ps4.setInt(8, 0);
                ps4.setString(9, LocalDateTime.now().toString());
                ps4.executeUpdate();
                ps4.close();

                System.out.println("Default accounts created (admin, reception, doctor, nurse).");
                System.out.println("  Username: admin");
                System.out.println("  Password: admin123");
            }
        } catch (SQLException e) {
            System.err.println("Error seeding database.");
            e.printStackTrace();
        }
    }
}
