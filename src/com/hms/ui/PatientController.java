package com.hms.ui;

import com.hms.Main;
import com.hms.model.Patient;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.security.InputValidator;
import com.hms.service.PatientService;
import com.hms.session.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.List;

public class PatientController {

    @FXML private TextField searchField;
    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient, String> colFirstName;
    @FXML private TableColumn<Patient, String> colLastName;
    @FXML private TableColumn<Patient, String> colDob;
    @FXML private TableColumn<Patient, String> colGender;
    @FXML private TableColumn<Patient, String> colHealthCard;
    @FXML private TableColumn<Patient, String> colContact;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField dobField;
    @FXML private ComboBox<String> genderCombo;
    @FXML private TextField healthCardField;
    @FXML private TextField contactField;
    @FXML private Button voidButton;
    @FXML private Label statusLabel;

    private final PatientService patientService = new PatientService();
    private Patient selectedPatient = null;

    @FXML
    public void initialize() {
        // RBAC check — only ADMIN and RECEPTIONIST can access patient management
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.RECEPTIONIST)) {
            Platform.runLater(() -> Main.loadScene("login.fxml", "Hospital Management System - Login"));
            return;
        }

        // Set up table columns
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colDob.setCellValueFactory(new PropertyValueFactory<>("dob"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colHealthCard.setCellValueFactory(new PropertyValueFactory<>("healthCardNo"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactInfo"));

        // Gender dropdown
        genderCombo.setItems(FXCollections.observableArrayList("Male", "Female"));

        // Only Admin can void patients
        Role currentRole = user.getRole();
        voidButton.setVisible(currentRole == Role.ADMIN);

        // Table row click loads patient into form
        patientTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        loadPatientIntoForm(newVal);
                    }
                });

        // Load all patients on open
        handleShowAll();
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            setStatus("Enter a search term.", true);
            return;
        }
        try {
            List<Patient> results = patientService.searchPatients(keyword);
            patientTable.setItems(FXCollections.observableArrayList(results));
            setStatus("Found " + results.size() + " result(s).", false);
        } catch (SQLException e) {
            setStatus("Search failed: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleShowAll() {
        try {
            List<Patient> patients = patientService.getAllPatients();
            patientTable.setItems(FXCollections.observableArrayList(patients));
            setStatus("Loaded " + patients.size() + " patient(s).", false);
        } catch (SQLException e) {
            setStatus("Failed to load patients: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleCreate() {
        String error = validateForm();
        if (error != null) {
            setStatus(error, true);
            return;
        }

        try {
            patientService.createPatient(
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    dobField.getText().trim(),
                    genderCombo.getValue(),
                    healthCardField.getText().trim(),
                    contactField.getText().trim()
            );
            setStatus("Patient created successfully.", false);
            handleClear();
            handleShowAll();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                setStatus("Health card number already exists.", true);
            } else {
                setStatus("Failed to create patient: " + e.getMessage(), true);
            }
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedPatient == null) {
            setStatus("Select a patient from the table first.", true);
            return;
        }

        String error = validateForm();
        if (error != null) {
            setStatus(error, true);
            return;
        }

        selectedPatient.setFirstName(firstNameField.getText().trim());
        selectedPatient.setLastName(lastNameField.getText().trim());
        selectedPatient.setDob(dobField.getText().trim());
        selectedPatient.setGender(genderCombo.getValue());
        selectedPatient.setHealthCardNo(healthCardField.getText().trim());
        selectedPatient.setContactInfo(contactField.getText().trim());

        try {
            patientService.updatePatient(selectedPatient);
            setStatus("Patient updated successfully.", false);
            handleShowAll();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                setStatus("Health card number already exists.", true);
            } else {
                setStatus("Failed to update patient: " + e.getMessage(), true);
            }
        }
    }

    @FXML
    private void handleVoid() {
        if (selectedPatient == null) {
            setStatus("Select a patient from the table first.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Void patient \"" + selectedPatient.getFullName() + "\"?\nThis cannot be undone.",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Void");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    patientService.voidPatient(selectedPatient.getPatientId());
                    setStatus("Patient voided.", false);
                    handleClear();
                    handleShowAll();
                } catch (SQLException e) {
                    setStatus("Failed to void patient: " + e.getMessage(), true);
                }
            }
        });
    }

    @FXML
    private void handleClear() {
        firstNameField.clear();
        lastNameField.clear();
        dobField.clear();
        genderCombo.getSelectionModel().clearSelection();
        healthCardField.clear();
        contactField.clear();
        selectedPatient = null;
        patientTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleBack() {
        Role role = SessionManager.getInstance().getCurrentUser().getRole();
        if (role == Role.ADMIN) {
            Main.loadScene("admin_dashboard.fxml", "Admin Dashboard");
        } else {
            Main.loadScene("receptionist_dashboard.fxml", "Receptionist Dashboard");
        }
    }

    private void loadPatientIntoForm(Patient p) {
        selectedPatient = p;
        firstNameField.setText(p.getFirstName());
        lastNameField.setText(p.getLastName());
        dobField.setText(p.getDob());
        genderCombo.setValue(p.getGender());
        healthCardField.setText(p.getHealthCardNo());
        contactField.setText(p.getContactInfo());
    }

    private String validateForm() {
        if (!InputValidator.isValidName(firstNameField.getText().trim())) {
            return "Invalid first name. Letters, spaces and hyphens only (max 100).";
        }
        if (!InputValidator.isValidName(lastNameField.getText().trim())) {
            return "Invalid last name. Letters, spaces and hyphens only (max 100).";
        }
        String dob = dobField.getText().trim();
        if (!dob.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            return "Date of birth must be in YYYY-MM-DD format.";
        }
        if (genderCombo.getValue() == null) {
            return "Please select a gender.";
        }
        if (!InputValidator.isValidHealthCardNo(healthCardField.getText().trim())) {
            return "Invalid health card number. Alphanumeric, 6-20 characters.";
        }
        if (!InputValidator.isNotBlank(contactField.getText())) {
            return "Contact info is required.";
        }
        if (!InputValidator.isWithinLength(contactField.getText().trim(), 200)) {
            return "Contact info too long (max 200 characters).";
        }
        return null;
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }
}
