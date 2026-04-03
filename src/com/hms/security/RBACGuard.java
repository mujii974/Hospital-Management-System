package com.hms.security;

import com.hms.model.Role;
import com.hms.model.User;
import com.hms.session.SessionManager;

public class RBACGuard {

    // Call this at the top of any service method that needs role protection
    public static void requireRole(Role... allowedRoles) {
        User currentUser = SessionManager.getInstance().getCurrentUser();

        if (currentUser == null) {
            throw new SecurityException("No user is logged in.");
        }

        for (Role role : allowedRoles) {
            if (currentUser.getRole() == role) {
                return; // user has the required role
            }
        }

        throw new SecurityException("Access denied. Required role not met.");
    }
}
