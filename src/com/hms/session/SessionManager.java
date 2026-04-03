package com.hms.session;

import com.hms.Main;
import com.hms.dao.AuditLogDAO;
import com.hms.model.User;
import javafx.application.Platform;

import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SessionManager {

    private static SessionManager instance;
    private User currentUser;
    private long lastActivityTime;
    private ScheduledExecutorService scheduler;

    private static final long TIMEOUT_MS = 10 * 60 * 1000; // 10 minutes

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void startSession(User user) {
        this.currentUser = user;
        this.lastActivityTime = System.currentTimeMillis();
        startTimeoutTimer();
    }

    // Call this when the user does something to reset the timeout clock
    public void updateActivity() {
        this.lastActivityTime = System.currentTimeMillis();
    }

    private void startTimeoutTimer() {
        stopTimer();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true); // won't block JVM shutdown
            return t;
        });

        // Check every 30 seconds if the session has expired
        scheduler.scheduleAtFixedRate(() -> {
            if (currentUser != null && (System.currentTimeMillis() - lastActivityTime) > TIMEOUT_MS) {
                System.out.println("Session timed out.");
                // Log timeout event
                try {
                    AuditLogDAO auditLogDAO = new AuditLogDAO();
                    auditLogDAO.write(currentUser.getUserId(), "SESSION_TIMEOUT", null, null, null);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                currentUser = null;
                stopTimer();
                // Redirect to login on the JavaFX thread
                Platform.runLater(() -> {
                    Main.loadScene("login.fxml", "Hospital Management System - Login");
                });
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    private void stopTimer() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
    }

    // Just clears the session data without writing audit log
    public void clearSession() {
        currentUser = null;
        stopTimer();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
