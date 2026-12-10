package com.dprms.model;

import com.dprms.util.ReadingClassifier;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single blood sugar reading (and optional HbA1c) for a patient.
 */
public class Reading {

    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private static final DateTimeFormatter CHART_FMT = DateTimeFormatter.ofPattern("dd MMM HH:mm");

    private int id;
    private int patientId;
    private BigDecimal value;
    private String readingType;
    private LocalDateTime dateTime;
    private BigDecimal hba1c;
    private int addedBy;
    private String addedByUsername;

    public Reading() {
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

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public String getReadingType() {
        return readingType;
    }

    public void setReadingType(String readingType) {
        this.readingType = readingType;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public BigDecimal getHba1c() {
        return hba1c;
    }

    public void setHba1c(BigDecimal hba1c) {
        this.hba1c = hba1c;
    }

    public int getAddedBy() {
        return addedBy;
    }

    public void setAddedBy(int addedBy) {
        this.addedBy = addedBy;
    }

    public String getAddedByUsername() {
        return addedByUsername;
    }

    public void setAddedByUsername(String addedByUsername) {
        this.addedByUsername = addedByUsername;
    }

    public boolean isAbnormal() {
        return ReadingClassifier.isAbnormal(this);
    }

    public String getClassification() {
        return ReadingClassifier.classify(value, readingType);
    }

    public String getFormattedDateTime() {
        return dateTime != null ? dateTime.format(DISPLAY_FMT) : "";
    }

    public String getChartLabel() {
        return dateTime != null ? dateTime.format(CHART_FMT) : "";
    }
}
