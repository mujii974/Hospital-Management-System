package com.hms.service;

import com.hms.dao.AuditLogDAO;
import com.hms.dao.UserDAO;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.security.PasswordUtil;
import com.hms.security.RBACGuard;
import com.hms.session.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class UserManagementService {

    private final UserDAO userDAO = new UserDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public User createUser(String username, String fullName, String tempPassword, Role role)
            throws SQLException {

        RBACGuard.requireRole(Role.ADMIN);

        // Check if username already exists
        if (userDAO.findByUsername(username) != null) {
            throw new SQLException("Username '" + username + "' already exists.");
        }

        String adminId = SessionManager.getInstance().getCurrentUser().getUserId();

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setPasswordHash(PasswordUtil.hashPassword(tempPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        user.setForcePasswordChange(true);
        user.setCreatedAt(LocalDateTime.now().toString());

        userDAO.insert(user);

        auditLogDAO.write(adminId, "USER_CREATE", user.getUserId(),
                null, "Username=" + username + " Role=" + role.name());

        return user;
    }

    public void disableUser(String userId) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN);

        User target = userDAO.findById(userId);
        if (target == null) {
            throw new SQLException("User not found.");
        }

        String adminId = SessionManager.getInstance().getCurrentUser().getUserId();

        userDAO.setActive(userId, false);

        auditLogDAO.write(adminId, "USER_DISABLE", userId,
                "active", "disabled");
    }

    public void enableUser(String userId) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN);

        User target = userDAO.findById(userId);
        if (target == null) {
            throw new SQLException("User not found.");
        }

        String adminId = SessionManager.getInstance().getCurrentUser().getUserId();

        userDAO.setActive(userId, true);

        auditLogDAO.write(adminId, "USER_ENABLE", userId,
                "disabled", "active");
    }

    public void resetPassword(String userId, String tempPassword) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN);

        String adminId = SessionManager.getInstance().getCurrentUser().getUserId();

        // Admin cannot reset their own password through this flow
        if (adminId.equals(userId)) {
            throw new SQLException("Cannot reset your own password through admin reset. Use Change Password instead.");
        }

        User target = userDAO.findById(userId);
        if (target == null) {
            throw new SQLException("User not found.");
        }

        userDAO.resetPassword(userId, PasswordUtil.hashPassword(tempPassword));

        auditLogDAO.write(adminId, "PASSWORD_RESET", userId,
                null, "Password reset by admin (force change on next login)");
    }

    public void changeOwnPassword(String currentPassword, String newPassword) throws SQLException {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            throw new SQLException("No user is logged in.");
        }

        // Verify current password
        if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            throw new SQLException("Current password is incorrect.");
        }

        userDAO.updatePassword(user.getUserId(), PasswordUtil.hashPassword(newPassword));

        // Update the session user's hash so old password stops working immediately
        user.setPasswordHash(PasswordUtil.hashPassword(newPassword));
        user.setForcePasswordChange(false);

        auditLogDAO.write(user.getUserId(), "PASSWORD_CHANGE", user.getUserId(),
                null, "User changed own password");
    }

    public List<User> getAllUsers() throws SQLException {
        RBACGuard.requireRole(Role.ADMIN);
        return userDAO.findAll();
    }
}
