package com.hms.dao;

import com.hms.db.DatabaseManager;
import com.hms.model.Appointment;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    public void insert(Appointment a) throws SQLException {
        String sql = "INSERT INTO appointments (appointment_id, patient_id, doctor_id, date, " +
                "time_slot, status, is_voided, created_by, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, 0, ?, ?)";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, a.getAppointmentId());
        ps.setString(2, a.getPatientId());
        ps.setString(3, a.getDoctorId());
        ps.setString(4, a.getDate());
        ps.setString(5, a.getTimeSlot());
        ps.setString(6, a.getStatus());
        ps.setString(7, a.getCreatedBy());
        ps.setString(8, a.getCreatedAt());
        ps.executeUpdate();
        ps.close();
    }

    public Appointment findById(String appointmentId) throws SQLException {
        String sql = "SELECT a.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) AS patient_name, " +
                "u.full_name AS doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN users u ON a.doctor_id = u.user_id " +
                "WHERE a.appointment_id = ?";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, appointmentId);
        ResultSet rs = ps.executeQuery();
        Appointment appt = null;
        if (rs.next()) {
            appt = mapRow(rs);
        }
        rs.close();
        ps.close();
        return appt;
    }

    // Check if a doctor already has a non-voided, non-cancelled appointment at that slot
    public boolean isSlotTaken(String doctorId, String date, String timeSlot) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments " +
                "WHERE doctor_id = ? AND date = ? AND time_slot = ? " +
                "AND is_voided = 0 AND status != 'CANCELLED'";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, doctorId);
        ps.setString(2, date);
        ps.setString(3, timeSlot);
        ResultSet rs = ps.executeQuery();
        rs.next();
        int count = rs.getInt(1);
        rs.close();
        ps.close();
        return count > 0;
    }

    // Also check excluding a specific appointment (for reschedule)
    public boolean isSlotTakenExcluding(String doctorId, String date, String timeSlot,
                                         String excludeAppointmentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments " +
                "WHERE doctor_id = ? AND date = ? AND time_slot = ? " +
                "AND is_voided = 0 AND status != 'CANCELLED' " +
                "AND appointment_id != ?";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, doctorId);
        ps.setString(2, date);
        ps.setString(3, timeSlot);
        ps.setString(4, excludeAppointmentId);
        ResultSet rs = ps.executeQuery();
        rs.next();
        int count = rs.getInt(1);
        rs.close();
        ps.close();
        return count > 0;
    }

    public void updateStatus(String appointmentId, String newStatus) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, newStatus);
        ps.setString(2, appointmentId);
        ps.executeUpdate();
        ps.close();
    }

    public void reschedule(String appointmentId, String newDate, String newTimeSlot) throws SQLException {
        String sql = "UPDATE appointments SET date = ?, time_slot = ? WHERE appointment_id = ?";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, newDate);
        ps.setString(2, newTimeSlot);
        ps.setString(3, appointmentId);
        ps.executeUpdate();
        ps.close();
    }

    public void voidAppointment(String appointmentId) throws SQLException {
        String sql = "UPDATE appointments SET is_voided = 1 WHERE appointment_id = ?";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, appointmentId);
        ps.executeUpdate();
        ps.close();
    }

    // Search by patient name, doctor name, or date
    public List<Appointment> search(String keyword) throws SQLException {
        String sql = "SELECT a.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) AS patient_name, " +
                "u.full_name AS doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN users u ON a.doctor_id = u.user_id " +
                "WHERE a.is_voided = 0 AND (" +
                "LOWER(p.first_name) LIKE ? OR LOWER(p.last_name) LIKE ? " +
                "OR LOWER(u.full_name) LIKE ? OR a.date LIKE ?) " +
                "ORDER BY a.date, a.time_slot";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        String like = "%" + keyword.toLowerCase() + "%";
        ps.setString(1, like);
        ps.setString(2, like);
        ps.setString(3, like);
        ps.setString(4, like);
        ResultSet rs = ps.executeQuery();
        List<Appointment> results = new ArrayList<>();
        while (rs.next()) {
            results.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return results;
    }

    public List<Appointment> findAll() throws SQLException {
        String sql = "SELECT a.*, " +
                "CONCAT(p.first_name, ' ', p.last_name) AS patient_name, " +
                "u.full_name AS doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN users u ON a.doctor_id = u.user_id " +
                "WHERE a.is_voided = 0 " +
                "ORDER BY a.date, a.time_slot";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        List<Appointment> results = new ArrayList<>();
        while (rs.next()) {
            results.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return results;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment(
                rs.getString("appointment_id"),
                rs.getString("patient_id"),
                rs.getString("doctor_id"),
                rs.getString("date"),
                rs.getString("time_slot"),
                rs.getString("status"),
                rs.getInt("is_voided") == 1,
                rs.getString("created_by"),
                rs.getString("created_at")
        );
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        return a;
    }
}
