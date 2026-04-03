package com.hms.ui;

import com.hms.Main;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.service.AuthService;
import com.hms.session.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ReceptionistDashboardController {

    @FXML private Label welcomeLabel;

    @FXML
    public void initialize() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null || user.getRole() != Role.RECEPTIONIST) {
            Platform.runLater(() -> Main.loadScene("login.fxml", "Hospital Management System - Login"));
            return;
        }
        welcomeLabel.setText("Welcome, " + user.getFullName() + " (Receptionist)");
    }

    @FXML
    private void handleManagePatients() {
        Main.loadScene("patient_management.fxml", "Patient Management");
    }

    @FXML
    private void handleManageAppointments() {
        Main.loadScene("appointment_management.fxml", "Appointment Management");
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
