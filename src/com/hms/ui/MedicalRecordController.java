package com.hms.ui;

import com.hms.Main;
import com.hms.dao.PatientDAO;
import com.hms.model.MedicalRecord;
import com.hms.model.Patient;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.security.InputValidator;
import com.hms.service.MedicalRecordService;
import com.hms.session.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class MedicalRecordController {

    @FXML private TextField healthCardField;
    @FXML private Label patientInfoLabel;
    @FXML private TableView<MedicalRecord> recordsTable;
    @FXML private TableColumn<MedicalRecord, String> colDate;
    @FXML private TableColumn<MedicalRecord, String> colDoctor;
    @FXML private TableColumn<MedicalRecord, String> colDiagnosis;
    @FXML private TableColumn<MedicalRecord, String> colTreatment;
    @FXML private TableColumn<MedicalRecord, String> colNotes;

    @FXML private VBox addRecordForm;
    @FXML private TextField appointmentIdField;
    @FXML private TextArea diagnosisField;
    @FXML private TextArea treatmentField;
    @FXML private TextArea clinicalNotesField;
    @FXML private Label statusLabel;

    private final MedicalRecordService medicalRecordService = new MedicalRecordService();
    private final PatientDAO patientDAO = new PatientDAO();
    private Patient currentPatient = null;

    @FXML
    public void initialize() {
        // RBAC check — only DOCTOR and NURSE
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null || (user.getRole() != Role.DOCTOR && user.getRole() != Role.NURSE)) {
            Platform.runLater(() -> Main.loadScene("login.fxml", "Hospital Management System - Login"));
            return;
        }

        // Table columns
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateRecorded"));
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colDiagnosis.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        colTreatment.setCellValueFactory(new PropertyValueFactory<>("treatment"));
        colNotes.setCellValueFactory(new PropertyValueFactory<>("clinicalNotes"));

        // Hide add form for NURSE (view-only)
        if (user.getRole() == Role.NURSE) {
            addRecordForm.setVisible(false);
            addRecordForm.setManaged(false);
        }

        patientInfoLabel.setText("");
    }

    @FXML
    private void handleLookup() {
        String healthCard = healthCardField.getText().trim();
        if (!InputValidator.isValidHealthCardNo(healthCard)) {
            setStatus("Invalid health card number format.", true);
            return;
        }

        try {
            Patient patient = patientDAO.findByHealthCardNo(healthCard);
            if (patient == null) {
                setStatus("No patient found with that health card number.", true);
                currentPatient = null;
                patientInfoLabel.setText("");
                recordsTable.getItems().clear();
                return;
            }

            currentPatient = patient;
            patientInfoLabel.setText("Patient: " + patient.getFullName() +
                    "  |  DOB: " + patient.getDob() +
                    "  |  Health Card: " + patient.getHealthCardNo());

            // Load medical history
            List<MedicalRecord> records = medicalRecordService.getHistoryForPatient(patient.getPatientId());
            recordsTable.setItems(FXCollections.observableArrayList(records));
            setStatus("Found " + records.size() + " record(s).", false);

        } catch (SQLException e) {
            setStatus("Error: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleSaveRecord() {
        if (currentPatient == null) {
            setStatus("Look up a patient first.", true);
            return;
        }

        String diagnosis = diagnosisField.getText().trim();
        String treatment = treatmentField.getText().trim();
        String clinicalNotes = clinicalNotesField.getText().trim();
        String appointmentId = appointmentIdField.getText().trim();

        // Validate required fields
        if (!InputValidator.isNotBlank(diagnosis)) {
            setStatus("Diagnosis is required.", true);
            return;
        }
        if (!InputValidator.isNotBlank(treatment)) {
            setStatus("Treatment is required.", true);
            return;
        }

        // Length checks for free-text fields
        if (!InputValidator.isWithinLength(diagnosis, 2000)) {
            setStatus("Diagnosis must be 2000 characters or less.", true);
            return;
        }
        if (!InputValidator.isWithinLength(treatment, 2000)) {
            setStatus("Treatment must be 2000 characters or less.", true);
            return;
        }
        if (!InputValidator.isWithinLength(clinicalNotes, 2000)) {
            setStatus("Clinical notes must be 2000 characters or less.", true);
            return;
        }

        // appointment_id is optional — pass null if empty
        String apptId = appointmentId.isEmpty() ? null : appointmentId;

        try {
            medicalRecordService.addRecord(
                    currentPatient.getPatientId(),
                    apptId,
                    diagnosis,
                    treatment,
                    clinicalNotes.isEmpty() ? null : clinicalNotes
            );
            setStatus("Medical record saved successfully.", false);
            handleClearForm();

            // Refresh the history table
            List<MedicalRecord> records = medicalRecordService.getHistoryForPatient(
                    currentPatient.getPatientId());
            recordsTable.setItems(FXCollections.observableArrayList(records));

        } catch (SecurityException e) {
            setStatus("Access denied: " + e.getMessage(), true);
        } catch (SQLException e) {
            setStatus("Error saving record: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleClearForm() {
        appointmentIdField.clear();
        diagnosisField.clear();
        treatmentField.clear();
        clinicalNotesField.clear();
    }

    @FXML
    private void handleBack() {
        Main.loadScene("medical_staff_dashboard.fxml", "Medical Staff Dashboard");
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }
}
