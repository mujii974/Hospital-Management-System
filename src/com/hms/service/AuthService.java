package com.hms.service;

import com.hms.dao.AuditLogDAO;
import com.hms.dao.UserDAO;
import com.hms.model.User;
import com.hms.security.PasswordUtil;
import com.hms.session.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class AuthService {

    private UserDAO userDAO = new UserDAO();
    private AuditLogDAO auditLogDAO = new AuditLogDAO();

    public enum LoginResult {
        SUCCESS,
        INVALID_CREDENTIALS,
        ACCOUNT_DISABLED,
        ACCOUNT_LOCKED,
        FORCE_PASSWORD_CHANGE,
        SYSTEM_ERROR
    }

    public LoginResult login(String username, String password) {
        // Step 1: Look up user
        User user = userDAO.findByUsername(username);
        if (user == null) {
            // Generic message — don't reveal that the username doesn't exist
            tryAudit(null, "LOGIN_FAILURE", "Unknown user attempted");
            return LoginResult.INVALID_CREDENTIALS;
        }

        // Step 2: Check if account is active
        if (!user.isActive()) {
            tryAudit(user.getUserId(), "LOGIN_FAILURE_DISABLED", null);
            return LoginResult.ACCOUNT_DISABLED;
        }

        // Step 3: Check if account is locked
        if (user.getLockedUntil() != null && !user.getLockedUntil().isEmpty()) {
            LocalDateTime lockTime = LocalDateTime.parse(user.getLockedUntil());
            if (LocalDateTime.now().isBefore(lockTime)) {
                tryAudit(user.getUserId(), "LOGIN_FAILURE_LOCKED", null);
                return LoginResult.ACCOUNT_LOCKED;
            } else {
                // Lock expired — reset counter so user gets a fresh 3 attempts
                userDAO.resetFailedLoginCount(user.getUserId());
                user.setFailedLoginCount(0);
                user.setLockedUntil(null);
            }
        }

        // Step 4: Verify password with BCrypt
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            // Wrong password — increment failed count
            userDAO.incrementFailedLoginCount(user.getUserId());
            int newCount = user.getFailedLoginCount() + 1;

            // Lock after 3 consecutive failures (3rd bad attempt triggers lockout)
            if (newCount >= 3) {
                String lockUntil = LocalDateTime.now().plusMinutes(15).toString();
                userDAO.setLockedUntil(user.getUserId(), lockUntil);
            }

            tryAudit(user.getUserId(), "LOGIN_FAILURE", "Bad password");
            return LoginResult.INVALID_CREDENTIALS;
        }

        // Step 5: Login successful — audit MUST succeed before granting access
        userDAO.resetFailedLoginCount(user.getUserId());
        SessionManager.getInstance().startSession(user);
        try {
            auditLogDAO.write(user.getUserId(), "LOGIN_SUCCESS", null, null, null);
        } catch (SQLException e) {
            // Cannot log this login — fail securely, don't grant access
            e.printStackTrace();
            SessionManager.getInstance().clearSession();
            return LoginResult.SYSTEM_ERROR;
        }

        // Check if user needs to change password (handled in future sprint)
        if (user.isForcePasswordChange()) {
            return LoginResult.FORCE_PASSWORD_CHANGE;
        }

        return LoginResult.SUCCESS;
    }

    public void logout() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            tryAudit(user.getUserId(), "LOGOUT", null);
        }
        SessionManager.getInstance().clearSession();
    }

    // Helper for non-critical audit writes (login failures, logout)
    // If audit fails here, we still proceed since the action is a denial or cleanup
    private void tryAudit(String userId, String action, String detail) {
        try {
            auditLogDAO.write(userId, action, null, null, detail);
        } catch (SQLException e) {
            System.err.println("Warning: failed to write audit log for " + action);
            e.printStackTrace();
        }
    }
}
