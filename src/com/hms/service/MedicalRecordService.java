package com.hms.service;

import com.hms.dao.AuditLogDAO;
import com.hms.dao.MedicalRecordDAO;
import com.hms.model.MedicalRecord;
import com.hms.model.Role;
import com.hms.security.RBACGuard;
import com.hms.session.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MedicalRecordService {

    private final MedicalRecordDAO medicalRecordDAO = new MedicalRecordDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public MedicalRecord addRecord(String patientId, String appointmentId,
                                    String diagnosis, String treatment,
                                    String clinicalNotes) throws SQLException {

        RBACGuard.requireRole(Role.DOCTOR);

        String doctorId = SessionManager.getInstance().getCurrentUser().getUserId();

        MedicalRecord record = new MedicalRecord();
        record.setRecordId(UUID.randomUUID().toString());
        record.setPatientId(patientId);
        record.setDoctorId(doctorId);
        record.setAppointmentId(appointmentId);
        record.setDiagnosis(diagnosis);
        record.setTreatment(treatment);
        record.setClinicalNotes(clinicalNotes);
        record.setDateRecorded(LocalDateTime.now().toString());

        medicalRecordDAO.insert(record);

        auditLogDAO.write(doctorId, "MEDICAL_RECORD_CREATE", record.getRecordId(),
                null, "Patient=" + patientId + " Diagnosis=" + diagnosis);

        return record;
    }

    public List<MedicalRecord> getHistoryForPatient(String patientId) throws SQLException {
        RBACGuard.requireRole(Role.DOCTOR, Role.NURSE);
        return medicalRecordDAO.findByPatientId(patientId);
    }
}
