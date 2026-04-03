package com.hms.dao;

import com.hms.db.DatabaseManager;
import com.hms.model.Patient;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    public void insert(Patient p) throws SQLException {
        String sql = "INSERT INTO patients (patient_id, first_name, last_name, dob, gender, " +
                "health_card_no, contact_info, is_voided, created_by, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?, ?)";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, p.getPatientId());
        ps.setString(2, p.getFirstName());
        ps.setString(3, p.getLastName());
        ps.setString(4, p.getDob());
        ps.setString(5, p.getGender());
        ps.setString(6, p.getHealthCardNo());
        ps.setString(7, p.getContactInfo());
        ps.setString(8, p.getCreatedBy());
        ps.setString(9, p.getCreatedAt());
        ps.executeUpdate();
        ps.close();
    }

    public void update(Patient p) throws SQLException {
        String sql = "UPDATE patients SET first_name = ?, last_name = ?, dob = ?, gender = ?, " +
                "health_card_no = ?, contact_info = ? WHERE patient_id = ? AND is_voided = 0";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, p.getFirstName());
        ps.setString(2, p.getLastName());
        ps.setString(3, p.getDob());
        ps.setString(4, p.getGender());
        ps.setString(5, p.getHealthCardNo());
        ps.setString(6, p.getContactInfo());
        ps.setString(7, p.getPatientId());
        ps.executeUpdate();
        ps.close();
    }

    public void voidPatient(String patientId) throws SQLException {
        String sql = "UPDATE patients SET is_voided = 1 WHERE patient_id = ?";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, patientId);
        ps.executeUpdate();
        ps.close();
    }

    public Patient findById(String patientId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE patient_id = ?";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, patientId);
        ResultSet rs = ps.executeQuery();
        Patient patient = null;
        if (rs.next()) {
            patient = mapRow(rs);
        }
        rs.close();
        ps.close();
        return patient;
    }

    public Patient findByHealthCardNo(String healthCardNo) throws SQLException {
        String sql = "SELECT * FROM patients WHERE health_card_no = ? AND is_voided = 0";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, healthCardNo);
        ResultSet rs = ps.executeQuery();
        Patient patient = null;
        if (rs.next()) {
            patient = mapRow(rs);
        }
        rs.close();
        ps.close();
        return patient;
    }

    public List<Patient> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM patients WHERE is_voided = 0 AND " +
                "(LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ? OR LOWER(health_card_no) LIKE ?)";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        String like = "%" + keyword.toLowerCase() + "%";
        ps.setString(1, like);
        ps.setString(2, like);
        ps.setString(3, like);
        ResultSet rs = ps.executeQuery();
        List<Patient> results = new ArrayList<>();
        while (rs.next()) {
            results.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return results;
    }

    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT * FROM patients WHERE is_voided = 0 ORDER BY last_name, first_name";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        List<Patient> results = new ArrayList<>();
        while (rs.next()) {
            results.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return results;
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getString("patient_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("dob"),
                rs.getString("gender"),
                rs.getString("health_card_no"),
                rs.getString("contact_info"),
                rs.getInt("is_voided") == 1,
                rs.getString("created_by"),
                rs.getString("created_at")
        );
    }
}
