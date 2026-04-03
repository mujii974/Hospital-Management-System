package com.hms.service;

import com.hms.dao.AuditLogDAO;
import com.hms.dao.PatientDAO;
import com.hms.model.Patient;
import com.hms.model.Role;
import com.hms.security.RBACGuard;
import com.hms.session.SessionManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PatientService {

    private final PatientDAO patientDAO = new PatientDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public Patient createPatient(String firstName, String lastName, String dob,
                                  String gender, String healthCardNo, String contactInfo)
            throws SQLException {

        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);

        String userId = SessionManager.getInstance().getCurrentUser().getUserId();

        Patient patient = new Patient();
        patient.setPatientId(UUID.randomUUID().toString());
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setDob(dob);
        patient.setGender(gender);
        patient.setHealthCardNo(healthCardNo);
        patient.setContactInfo(contactInfo);
        patient.setCreatedBy(userId);
        patient.setCreatedAt(LocalDateTime.now().toString());

        patientDAO.insert(patient);

        auditLogDAO.write(userId, "PATIENT_CREATE", patient.getPatientId(),
                null, patient.getFullName());

        return patient;
    }

    public void updatePatient(Patient patient) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);

        String userId = SessionManager.getInstance().getCurrentUser().getUserId();

        // Get old values for audit
        Patient oldPatient = patientDAO.findById(patient.getPatientId());
        if (oldPatient == null || oldPatient.isVoided()) {
            throw new SQLException("Patient not found or has been voided.");
        }

        String oldValue = oldPatient.getFullName() + ", " + oldPatient.getHealthCardNo();
        String newValue = patient.getFullName() + ", " + patient.getHealthCardNo();

        patientDAO.update(patient);

        auditLogDAO.write(userId, "PATIENT_UPDATE", patient.getPatientId(),
                oldValue, newValue);
    }

    public void voidPatient(String patientId) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN);

        String userId = SessionManager.getInstance().getCurrentUser().getUserId();

        Patient patient = patientDAO.findById(patientId);
        if (patient == null) {
            throw new SQLException("Patient not found.");
        }

        patientDAO.voidPatient(patientId);

        auditLogDAO.write(userId, "PATIENT_VOID", patientId,
                patient.getFullName(), "VOIDED");
    }

    public List<Patient> searchPatients(String keyword) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);
        return patientDAO.search(keyword);
    }

    public List<Patient> getAllPatients() throws SQLException {
        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);
        return patientDAO.findAll();
    }
}
