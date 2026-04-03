package com.hms.dao;

import com.hms.db.DatabaseManager;
import com.hms.model.Role;
import com.hms.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    private Connection getConnection() {
        return DatabaseManager.getConnection();
    }

    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = mapUser(rs);
                rs.close();
                ps.close();
                return user;
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findById(String userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = mapUser(rs);
                rs.close();
                ps.close();
                return user;
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void incrementFailedLoginCount(String userId) {
        String sql = "UPDATE users SET failed_login_count = failed_login_count + 1 WHERE user_id = ?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setString(1, userId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setLockedUntil(String userId, String lockedUntil) {
        String sql = "UPDATE users SET locked_until = ? WHERE user_id = ?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setString(1, lockedUntil);
            ps.setString(2, userId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void resetFailedLoginCount(String userId) {
        String sql = "UPDATE users SET failed_login_count = 0, locked_until = NULL WHERE user_id = ?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setString(1, userId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public java.util.List<User> findByRole(Role role) {
        String sql = "SELECT * FROM users WHERE role = ? AND is_active = 1";
        java.util.List<User> users = new java.util.ArrayList<>();
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setString(1, role.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                users.add(mapUser(rs));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public java.util.List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        java.util.List<User> users = new java.util.ArrayList<>();
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            users.add(mapUser(rs));
        }
        rs.close();
        ps.close();
        return users;
    }

    public void insert(User user) throws SQLException {
        String sql = "INSERT INTO users (user_id, username, password_hash, full_name, " +
                "role, is_active, failed_login_count, force_password_change, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, 0, ?, ?)";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, user.getUserId());
        ps.setString(2, user.getUsername());
        ps.setString(3, user.getPasswordHash());
        ps.setString(4, user.getFullName());
        ps.setString(5, user.getRole().name());
        ps.setInt(6, user.isActive() ? 1 : 0);
        ps.setInt(7, user.isForcePasswordChange() ? 1 : 0);
        ps.setString(8, user.getCreatedAt());
        ps.executeUpdate();
        ps.close();
    }

    public void setActive(String userId, boolean active) throws SQLException {
        String sql = "UPDATE users SET is_active = ? WHERE user_id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setInt(1, active ? 1 : 0);
        ps.setString(2, userId);
        ps.executeUpdate();
        ps.close();
    }

    public void updatePassword(String userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ?, force_password_change = 0 WHERE user_id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, newPasswordHash);
        ps.setString(2, userId);
        ps.executeUpdate();
        ps.close();
    }

    public void resetPassword(String userId, String tempPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ?, force_password_change = 1 WHERE user_id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, tempPasswordHash);
        ps.setString(2, userId);
        ps.executeUpdate();
        ps.close();
    }

    // Maps a ResultSet row to a User object
    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getString("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setActive(rs.getInt("is_active") == 1);
        user.setFailedLoginCount(rs.getInt("failed_login_count"));
        user.setLockedUntil(rs.getString("locked_until"));
        user.setForcePasswordChange(rs.getInt("force_password_change") == 1);
        user.setCreatedAt(rs.getString("created_at"));
        return user;
    }
}
