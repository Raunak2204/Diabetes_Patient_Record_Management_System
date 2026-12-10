package com.dprms.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a diabetes patient record in the clinic.
 * Patients are never deleted; inactive records are marked ARCHIVED.
 */
public class Patient {

    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private int id;
    private String name;
    private int age;
    private String gender;
    private String phone;
    private String diabetesType;
    private String allergies;
    private String doctorNotes;
    private String status;
    private Integer archivedBy;
    private String archivedByUsername;
    private LocalDateTime archivedOn;

    public Patient() {
        this.status = "ACTIVE";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDiabetesType() {
        return diabetesType;
    }

    public void setDiabetesType(String diabetesType) {
        this.diabetesType = diabetesType;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getArchivedBy() {
        return archivedBy;
    }

    public void setArchivedBy(Integer archivedBy) {
        this.archivedBy = archivedBy;
    }

    public String getArchivedByUsername() {
        return archivedByUsername;
    }

    public void setArchivedByUsername(String archivedByUsername) {
        this.archivedByUsername = archivedByUsername;
    }

    public LocalDateTime getArchivedOn() {
        return archivedOn;
    }

    public void setArchivedOn(LocalDateTime archivedOn) {
        this.archivedOn = archivedOn;
    }

    public boolean isArchived() {
        return "ARCHIVED".equalsIgnoreCase(status);
    }

    public String getFormattedArchivedOn() {
        return archivedOn != null ? archivedOn.format(DISPLAY_FMT) : "";
    }
}
