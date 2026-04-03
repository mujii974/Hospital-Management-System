package com.hms.ui;

import com.hms.Main;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.security.InputValidator;
import com.hms.service.UserManagementService;
import com.hms.session.SessionManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;

public class UserManagementController {

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colActive;
    @FXML private TableColumn<User, String> colForceChange;
    @FXML private TableColumn<User, String> colCreatedAt;

    @FXML private TextField newUsernameField;
    @FXML private TextField newFullNameField;
    @FXML private TextField newPasswordField;
    @FXML private ComboBox<Role> roleCombo;
    @FXML private Label statusLabel;

    private final UserManagementService userService = new UserManagementService();
    private User selectedUser = null;

    @FXML
    public void initialize() {
        // RBAC check — only ADMIN
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null || user.getRole() != Role.ADMIN) {
            Platform.runLater(() -> Main.loadScene("login.fxml", "Hospital Management System - Login"));
            return;
        }

        // Table columns
        colUsername.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getUsername()));
        colFullName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getFullName()));
        colRole.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRole().name()));
        colActive.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isActive() ? "Yes" : "No"));
        colForceChange.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isForcePasswordChange() ? "Yes" : "No"));
        colCreatedAt.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCreatedAt()));

        // Role dropdown (all 4 roles)
        roleCombo.setItems(FXCollections.observableArrayList(
                Role.ADMIN, Role.RECEPTIONIST, Role.DOCTOR, Role.NURSE));

        // Table row click
        userTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    selectedUser = newVal;
                });

        handleRefresh();
    }

    @FXML
    private void handleRefresh() {
        try {
            List<User> users = userService.getAllUsers();
            userTable.setItems(FXCollections.observableArrayList(users));
            setStatus("Loaded " + users.size() + " user(s).", false);
        } catch (SQLException e) {
            setStatus("Failed to load users: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleCreateUser() {
        String username = newUsernameField.getText().trim();
        String fullName = newFullNameField.getText().trim();
        String tempPassword = newPasswordField.getText();
        Role role = roleCombo.getValue();

        // Validate
        if (!InputValidator.isValidUsername(username)) {
            setStatus("Username must be 4-30 alphanumeric/underscore characters.", true);
            return;
        }
        if (!InputValidator.isValidName(fullName)) {
            setStatus("Full name must be letters, spaces, or hyphens (max 100).", true);
            return;
        }
        if (tempPassword.isEmpty() || tempPassword.length() < 6) {
            setStatus("Temporary password must be at least 6 characters.", true);
            return;
        }
        if (role == null) {
            setStatus("Please select a role.", true);
            return;
        }

        try {
            userService.createUser(username, fullName, tempPassword, role);
            setStatus("User '" + username + "' created. They must change password on first login.", false);
            newUsernameField.clear();
            newFullNameField.clear();
            newPasswordField.clear();
            roleCombo.setValue(null);
            handleRefresh();
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
        }
    }

    @FXML
    private void handleDisable() {
        if (selectedUser == null) {
            setStatus("Select a user from the table first.", true);
            return;
        }

        // Prevent admin from disabling themselves
        String currentUserId = SessionManager.getInstance().getCurrentUser().getUserId();
        if (currentUserId.equals(selectedUser.getUserId())) {
            setStatus("You cannot disable your own account.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Disable account '" + selectedUser.getUsername() + "'?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Disable");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    userService.disableUser(selectedUser.getUserId());
                    setStatus("Account '" + selectedUser.getUsername() + "' disabled.", false);
                    handleRefresh();
                } catch (SQLException e) {
                    setStatus(e.getMessage(), true);
                }
            }
        });
    }

    @FXML
    private void handleEnable() {
        if (selectedUser == null) {
            setStatus("Select a user from the table first.", true);
            return;
        }

        try {
            userService.enableUser(selectedUser.getUserId());
            setStatus("Account '" + selectedUser.getUsername() + "' enabled.", false);
            handleRefresh();
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
        }
    }

    @FXML
    private void handleResetPassword() {
        if (selectedUser == null) {
            setStatus("Select a user from the table first.", true);
            return;
        }

        // Prompt for temporary password
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset password for '" + selectedUser.getUsername() + "'");
        dialog.setContentText("Enter temporary password:");
        dialog.showAndWait().ifPresent(tempPassword -> {
            if (tempPassword.isEmpty() || tempPassword.length() < 6) {
                setStatus("Temporary password must be at least 6 characters.", true);
                return;
            }
            try {
                userService.resetPassword(selectedUser.getUserId(), tempPassword);
                setStatus("Password reset for '" + selectedUser.getUsername() +
                        "'. They must change it on next login.", false);
                handleRefresh();
            } catch (SQLException e) {
                setStatus(e.getMessage(), true);
            }
        });
    }

    @FXML
    private void handleBack() {
        Main.loadScene("admin_dashboard.fxml", "Admin Dashboard");
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }
}
