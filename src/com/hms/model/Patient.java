package com.hms.model;

public class Patient {

    private String patientId;
    private String firstName;
    private String lastName;
    private String dob;
    private String gender;
    private String healthCardNo;
    private String contactInfo;
    private boolean isVoided;
    private String createdBy;
    private String createdAt;

    public Patient() {}

    public Patient(String patientId, String firstName, String lastName, String dob,
                   String gender, String healthCardNo, String contactInfo,
                   boolean isVoided, String createdBy, String createdAt) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dob = dob;
        this.gender = gender;
        this.healthCardNo = healthCardNo;
        this.contactInfo = contactInfo;
        this.isVoided = isVoided;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    // Getters and setters

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getHealthCardNo() { return healthCardNo; }
    public void setHealthCardNo(String healthCardNo) { this.healthCardNo = healthCardNo; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public boolean isVoided() { return isVoided; }
    public void setVoided(boolean voided) { isVoided = voided; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
