package com.hms.model;

public class Appointment {

    private String appointmentId;
    private String patientId;
    private String doctorId;
    private String date;
    private String timeSlot;
    private String status; // SCHEDULED, CANCELLED, COMPLETED
    private boolean isVoided;
    private String createdBy;
    private String createdAt;

    // Display-only fields (not stored, populated by DAO joins)
    private String patientName;
    private String doctorName;

    public Appointment() {}

    public Appointment(String appointmentId, String patientId, String doctorId,
                       String date, String timeSlot, String status, boolean isVoided,
                       String createdBy, String createdAt) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.timeSlot = timeSlot;
        this.status = status;
        this.isVoided = isVoided;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isVoided() { return isVoided; }
    public void setVoided(boolean voided) { isVoided = voided; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
}
