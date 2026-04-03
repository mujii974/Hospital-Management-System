package com.hms.dao;

import com.hms.db.DatabaseManager;
import com.hms.model.MedicalRecord;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDAO {

    // INSERT ONLY — no update() or delete() methods (immutable medical records)

    public void insert(MedicalRecord r) throws SQLException {
        String sql = "INSERT INTO medical_records (record_id, patient_id, doctor_id, " +
                "appointment_id, diagnosis, treatment, clinical_notes, date_recorded, is_voided) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0)";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, r.getRecordId());
        ps.setString(2, r.getPatientId());
        ps.setString(3, r.getDoctorId());
        ps.setString(4, r.getAppointmentId());
        ps.setString(5, r.getDiagnosis());
        ps.setString(6, r.getTreatment());
        ps.setString(7, r.getClinicalNotes());
        ps.setString(8, r.getDateRecorded());
        ps.executeUpdate();
        ps.close();
    }

    public List<MedicalRecord> findByPatientId(String patientId) throws SQLException {
        String sql = "SELECT mr.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) AS patient_name, " +
                "u.full_name AS doctor_name " +
                "FROM medical_records mr " +
                "JOIN patients p ON mr.patient_id = p.patient_id " +
                "JOIN users u ON mr.doctor_id = u.user_id " +
                "WHERE mr.patient_id = ? AND mr.is_voided = 0 " +
                "ORDER BY mr.date_recorded DESC";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, patientId);
        ResultSet rs = ps.executeQuery();
        List<MedicalRecord> results = new ArrayList<>();
        while (rs.next()) {
            results.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return results;
    }

    private MedicalRecord mapRow(ResultSet rs) throws SQLException {
        MedicalRecord r = new MedicalRecord(
                rs.getString("record_id"),
                rs.getString("patient_id"),
                rs.getString("doctor_id"),
                rs.getString("appointment_id"),
                rs.getString("diagnosis"),
                rs.getString("treatment"),
                rs.getString("clinical_notes"),
                rs.getString("date_recorded"),
                rs.getInt("is_voided") == 1
        );
        r.setPatientName(rs.getString("patient_name"));
        r.setDoctorName(rs.getString("doctor_name"));
        return r;
    }
}
