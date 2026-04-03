package com.hms.ui;

import com.hms.Main;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.service.AuthService;
import com.hms.session.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MedicalStaffDashboardController {

    @FXML private Label welcomeLabel;

    @FXML
    public void initialize() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null || (user.getRole() != Role.DOCTOR && user.getRole() != Role.NURSE)) {
            Platform.runLater(() -> Main.loadScene("login.fxml", "Hospital Management System - Login"));
            return;
        }
        welcomeLabel.setText("Welcome, " + user.getFullName() + " (" + user.getRole() + ")");
    }

    @FXML
    private void handleMedicalRecords() {
        Main.loadScene("medical_records.fxml", "Medical Records");
    }

    @FXML
    private void handleChangePassword() {
        Main.loadScene("change_password.fxml", "Change Password");
    }

    @FXML
    private void handleLogout() {
        new AuthService().logout();
        Main.loadScene("login.fxml", "Hospital Management System - Login");
    }
}
