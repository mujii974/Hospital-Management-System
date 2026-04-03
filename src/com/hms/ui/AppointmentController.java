package com.hms.ui;

import com.hms.Main;
import com.hms.dao.PatientDAO;
import com.hms.dao.UserDAO;
import com.hms.model.Appointment;
import com.hms.model.Patient;
import com.hms.model.Role;
import com.hms.model.User;
import com.hms.service.AppointmentService;
import com.hms.session.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.List;

public class AppointmentController {

    @FXML private TextField searchField;
    @FXML private TableView<Appointment> appointmentTable;
    @FXML private TableColumn<Appointment, String> colPatient;
    @FXML private TableColumn<Appointment, String> colDoctor;
    @FXML private TableColumn<Appointment, String> colDate;
    @FXML private TableColumn<Appointment, String> colTime;
    @FXML private TableColumn<Appointment, String> colStatus;

    @FXML private TextField patientHealthCardField;
    @FXML private ComboBox<User> doctorCombo;
    @FXML private TextField dateField;
    @FXML private ComboBox<String> timeSlotCombo;
    @FXML private Button voidButton;
    @FXML private Label statusLabel;

    private final AppointmentService appointmentService = new AppointmentService();
    private final PatientDAO patientDAO = new PatientDAO();
    private final UserDAO userDAO = new UserDAO();
    private Appointment selectedAppointment = null;

    @FXML
    public void initialize() {
        // RBAC check — only ADMIN and RECEPTIONIST
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.RECEPTIONIST)) {
            Platform.runLater(() -> Main.loadScene("login.fxml", "Hospital Management System - Login"));
            return;
        }

        // Table columns
        colPatient.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Load doctors into dropdown
        List<User> doctors = userDAO.findByRole(Role.DOCTOR);
        doctorCombo.setItems(FXCollections.observableArrayList(doctors));
        doctorCombo.setConverter(new StringConverter<User>() {
            @Override
            public String toString(User u) {
                return u == null ? "" : u.getFullName();
            }
            @Override
            public User fromString(String s) { return null; }
        });

        // Time slot dropdown (simple hourly slots)
        timeSlotCombo.setItems(FXCollections.observableArrayList(
                "09:00", "10:00", "11:00", "12:00",
                "13:00", "14:00", "15:00", "16:00", "17:00"
        ));

        // Only Admin can void
        voidButton.setVisible(user.getRole() == Role.ADMIN);

        // Table row click
        appointmentTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        loadAppointmentIntoForm(newVal);
                    }
                });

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
            List<Appointment> results = appointmentService.searchAppointments(keyword);
            appointmentTable.setItems(FXCollections.observableArrayList(results));
            setStatus("Found " + results.size() + " result(s).", false);
        } catch (SQLException e) {
            setStatus("Search failed: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleShowAll() {
        try {
            List<Appointment> appointments = appointmentService.getAllAppointments();
            appointmentTable.setItems(FXCollections.observableArrayList(appointments));
            setStatus("Loaded " + appointments.size() + " appointment(s).", false);
        } catch (SQLException e) {
            setStatus("Failed to load appointments: " + e.getMessage(), true);
        }
    }

    @FXML
    private void handleSchedule() {
        // Validate inputs
        String error = validateForm();
        if (error != null) {
            setStatus(error, true);
            return;
        }

        // Look up patient by health card number
        Patient patient;
        try {
            patient = patientDAO.findByHealthCardNo(patientHealthCardField.getText().trim());
        } catch (SQLException e) {
            setStatus("Error looking up patient: " + e.getMessage(), true);
            return;
        }
        if (patient == null) {
            setStatus("No patient found with that health card number.", true);
            return;
        }

        User doctor = doctorCombo.getValue();
        try {
            appointmentService.scheduleAppointment(
                    patient.getPatientId(),
                    doctor.getUserId(),
                    dateField.getText().trim(),
                    timeSlotCombo.getValue()
            );
            setStatus("Appointment scheduled successfully.", false);
            handleClear();
            handleShowAll();
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
        }
    }

    @FXML
    private void handleReschedule() {
        if (selectedAppointment == null) {
            setStatus("Select an appointment from the table first.", true);
            return;
        }

        String date = dateField.getText().trim();
        String timeSlot = timeSlotCombo.getValue();

        if (!date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            setStatus("Date must be in YYYY-MM-DD format.", true);
            return;
        }
        if (timeSlot == null) {
            setStatus("Please select a time slot.", true);
            return;
        }

        try {
            appointmentService.rescheduleAppointment(
                    selectedAppointment.getAppointmentId(), date, timeSlot);
            setStatus("Appointment rescheduled successfully.", false);
            handleClear();
            handleShowAll();
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
        }
    }

    @FXML
    private void handleCancel() {
        if (selectedAppointment == null) {
            setStatus("Select an appointment from the table first.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel this appointment?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Cancel");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    appointmentService.cancelAppointment(selectedAppointment.getAppointmentId());
                    setStatus("Appointment cancelled.", false);
                    handleClear();
                    handleShowAll();
                } catch (SQLException e) {
                    setStatus(e.getMessage(), true);
                }
            }
        });
    }

    @FXML
    private void handleVoid() {
        if (selectedAppointment == null) {
            setStatus("Select an appointment from the table first.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Void this appointment? This cannot be undone.",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirm Void");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    appointmentService.voidAppointment(selectedAppointment.getAppointmentId());
                    setStatus("Appointment voided.", false);
                    handleClear();
                    handleShowAll();
                } catch (SQLException e) {
                    setStatus(e.getMessage(), true);
                }
            }
        });
    }

    @FXML
    private void handleClear() {
        patientHealthCardField.clear();
        doctorCombo.getSelectionModel().clearSelection();
        dateField.clear();
        timeSlotCombo.getSelectionModel().clearSelection();
        selectedAppointment = null;
        appointmentTable.getSelectionModel().clearSelection();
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

    private void loadAppointmentIntoForm(Appointment a) {
        selectedAppointment = a;
        // Show patient's health card by looking it up
        try {
            Patient p = patientDAO.findById(a.getPatientId());
            if (p != null) {
                patientHealthCardField.setText(p.getHealthCardNo());
            }
        } catch (SQLException e) {
            patientHealthCardField.setText("");
        }
        // Select matching doctor in combo
        for (User doc : doctorCombo.getItems()) {
            if (doc.getUserId().equals(a.getDoctorId())) {
                doctorCombo.setValue(doc);
                break;
            }
        }
        dateField.setText(a.getDate());
        timeSlotCombo.setValue(a.getTimeSlot());
    }

    private String validateForm() {
        if (patientHealthCardField.getText().trim().isEmpty()) {
            return "Patient health card number is required.";
        }
        if (doctorCombo.getValue() == null) {
            return "Please select a doctor.";
        }
        String date = dateField.getText().trim();
        if (!date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            return "Date must be in YYYY-MM-DD format.";
        }
        if (timeSlotCombo.getValue() == null) {
            return "Please select a time slot.";
        }
        return null;
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }
}
