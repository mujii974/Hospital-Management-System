package com.hms.ui;

import com.hms.Main;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.service.UserManagementService;
import com.hms.session.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

import java.sql.SQLException;

public class ChangePasswordController {

    @FXML private Label infoLabel;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button cancelButton;
    @FXML private Label statusLabel;

    private final UserManagementService userService = new UserManagementService();
    private boolean forcedChange = false;

    @FXML
    public void initialize() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            Main.loadScene("login.fxml", "Hospital Management System - Login");
            return;
        }

        // If user has force_password_change flag, they cannot cancel
        if (user.isForcePasswordChange()) {
            forcedChange = true;
            infoLabel.setText("You must change your password before continuing.");
            cancelButton.setVisible(false);
            cancelButton.setManaged(false);
        }
    }

    @FXML
    private void handleChangePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            setStatus("All fields are required.");
            return;
        }

        if (newPassword.length() < 6) {
            setStatus("New password must be at least 6 characters.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            setStatus("New passwords do not match.");
            return;
        }

        if (currentPassword.equals(newPassword)) {
            setStatus("New password must be different from current password.");
            return;
        }

        try {
            userService.changeOwnPassword(currentPassword, newPassword);

            // After forced change, go to dashboard
            if (forcedChange) {
                Role role = SessionManager.getInstance().getCurrentUser().getRole();
                loadDashboard(role);
            } else {
                // Voluntary change — go back to dashboard
                Role role = SessionManager.getInstance().getCurrentUser().getRole();
                loadDashboard(role);
            }
        } catch (SQLException e) {
            setStatus(e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        // Only available for voluntary changes (not forced)
        Role role = SessionManager.getInstance().getCurrentUser().getRole();
        loadDashboard(role);
    }

    private void loadDashboard(Role role) {
        switch (role) {
            case ADMIN:
                Main.loadScene("admin_dashboard.fxml", "Admin Dashboard");
                break;
            case RECEPTIONIST:
                Main.loadScene("receptionist_dashboard.fxml", "Receptionist Dashboard");
                break;
            case DOCTOR:
            case NURSE:
                Main.loadScene("medical_staff_dashboard.fxml", "Medical Staff Dashboard");
                break;
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }
}
