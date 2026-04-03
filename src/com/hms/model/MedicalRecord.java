package com.hms.model;

public class MedicalRecord {

    private String recordId;
    private String patientId;
    private String doctorId;
    private String appointmentId;
    private String diagnosis;
    private String treatment;
    private String clinicalNotes;
    private String dateRecorded;
    private boolean isVoided;

    // Display-only fields (populated by DAO joins)
    private String patientName;
    private String doctorName;

    public MedicalRecord() {}

    public MedicalRecord(String recordId, String patientId, String doctorId,
                         String appointmentId, String diagnosis, String treatment,
                         String clinicalNotes, String dateRecorded, boolean isVoided) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentId = appointmentId;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.clinicalNotes = clinicalNotes;
        this.dateRecorded = dateRecorded;
        this.isVoided = isVoided;
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String getClinicalNotes() { return clinicalNotes; }
    public void setClinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; }

    public String getDateRecorded() { return dateRecorded; }
    public void setDateRecorded(String dateRecorded) { this.dateRecorded = dateRecorded; }

    public boolean isVoided() { return isVoided; }
    public void setVoided(boolean voided) { isVoided = voided; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
}
