package com.hms.service;

import com.hms.dao.AppointmentDAO;
import com.hms.dao.AuditLogDAO;
import com.hms.model.Appointment;
import com.hms.model.Role;
import com.hms.security.RBACGuard;
import com.hms.session.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class AppointmentService {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public Appointment scheduleAppointment(String patientId, String doctorId,
                                            String date, String timeSlot)
            throws SQLException {

        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);

        // Check for double-booking (exclude voided and cancelled)
        if (appointmentDAO.isSlotTaken(doctorId, date, timeSlot)) {
            throw new SQLException("This doctor already has an appointment at that date/time.");
        }

        String userId = SessionManager.getInstance().getCurrentUser().getUserId();

        Appointment appt = new Appointment();
        appt.setAppointmentId(UUID.randomUUID().toString());
        appt.setPatientId(patientId);
        appt.setDoctorId(doctorId);
        appt.setDate(date);
        appt.setTimeSlot(timeSlot);
        appt.setStatus("SCHEDULED");
        appt.setCreatedBy(userId);
        appt.setCreatedAt(LocalDateTime.now().toString());

        appointmentDAO.insert(appt);

        auditLogDAO.write(userId, "APPOINTMENT_CREATE", appt.getAppointmentId(),
                null, "Patient=" + patientId + " Doctor=" + doctorId + " " + date + " " + timeSlot);

        return appt;
    }

    public void cancelAppointment(String appointmentId) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);

        Appointment appt = appointmentDAO.findById(appointmentId);
        if (appt == null || appt.isVoided()) {
            throw new SQLException("Appointment not found.");
        }
        if ("CANCELLED".equals(appt.getStatus())) {
            throw new SQLException("Appointment is already cancelled.");
        }

        String oldStatus = appt.getStatus();
        appointmentDAO.updateStatus(appointmentId, "CANCELLED");

        String userId = SessionManager.getInstance().getCurrentUser().getUserId();
        auditLogDAO.write(userId, "APPOINTMENT_CANCEL", appointmentId,
                oldStatus, "CANCELLED");
    }

    public void rescheduleAppointment(String appointmentId, String newDate, String newTimeSlot)
            throws SQLException {

        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);

        Appointment appt = appointmentDAO.findById(appointmentId);
        if (appt == null || appt.isVoided()) {
            throw new SQLException("Appointment not found.");
        }
        if ("CANCELLED".equals(appt.getStatus())) {
            throw new SQLException("Cannot reschedule a cancelled appointment.");
        }

        // Check new slot is free (excluding this appointment itself)
        if (appointmentDAO.isSlotTakenExcluding(appt.getDoctorId(), newDate, newTimeSlot, appointmentId)) {
            throw new SQLException("This doctor already has an appointment at that date/time.");
        }

        String oldValue = appt.getDate() + " " + appt.getTimeSlot();
        appointmentDAO.reschedule(appointmentId, newDate, newTimeSlot);

        String userId = SessionManager.getInstance().getCurrentUser().getUserId();
        auditLogDAO.write(userId, "APPOINTMENT_RESCHEDULE", appointmentId,
                oldValue, newDate + " " + newTimeSlot);
    }

    public void voidAppointment(String appointmentId) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN);

        Appointment appt = appointmentDAO.findById(appointmentId);
        if (appt == null) {
            throw new SQLException("Appointment not found.");
        }

        appointmentDAO.voidAppointment(appointmentId);

        String userId = SessionManager.getInstance().getCurrentUser().getUserId();
        auditLogDAO.write(userId, "APPOINTMENT_VOID", appointmentId,
                appt.getDate() + " " + appt.getTimeSlot(), "VOIDED");
    }

    public List<Appointment> searchAppointments(String keyword) throws SQLException {
        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);
        return appointmentDAO.search(keyword);
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        RBACGuard.requireRole(Role.ADMIN, Role.RECEPTIONIST);
        return appointmentDAO.findAll();
    }
}
