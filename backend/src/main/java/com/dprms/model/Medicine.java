package com.dprms.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Represents a prescribed medicine for a diabetes patient.
 */
public class Medicine {

    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private int id;
    private int patientId;
    private String name;
    private String dose;
    private LocalDate startDate;

    public Medicine() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDose() {
        return dose;
    }

    public void setDose(String dose) {
        this.dose = dose;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getFormattedStartDate() {
        return startDate != null ? startDate.format(DISPLAY_FMT) : "";
    }
}
