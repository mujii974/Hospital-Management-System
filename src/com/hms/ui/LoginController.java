package com.hms.ui;

import com.hms.Main;
import com.hms.model.Role;
import com.hms.service.AuthService;
import com.hms.session.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        AuthService.LoginResult result = authService.login(username, password);

        switch (result) {
            case SUCCESS:
                // Route to the correct dashboard based on role
                Role role = SessionManager.getInstance().getCurrentUser().getRole();
                loadDashboard(role);
                break;
            case FORCE_PASSWORD_CHANGE:
                // Must change password before accessing any dashboard
                Main.loadScene("change_password.fxml", "Change Password");
                break;
            case ACCOUNT_DISABLED:
                errorLabel.setText("Account is disabled. Contact administrator.");
                break;
            case ACCOUNT_LOCKED:
                errorLabel.setText("Account is locked. Try again in 15 minutes.");
                break;
            case SYSTEM_ERROR:
                errorLabel.setText("System error. Please try again later.");
                break;
            case INVALID_CREDENTIALS:
            default:
                errorLabel.setText("Invalid credentials.");
                passwordField.clear();
                break;
        }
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
}
