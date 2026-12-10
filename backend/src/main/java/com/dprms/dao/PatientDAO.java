package com.dprms.dao;

import com.dprms.model.Patient;
import com.dprms.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the patients table.
 * Supports searching (including archived records), creating, editing, and archiving.
 * No delete method exists by clinic policy.
 */
public class PatientDAO {

    /**
     * Searches patients by name or ID, optionally filtered by status (ALL, ACTIVE, ARCHIVED).
     * Results include archived patients unless filtered out.
     */
    public List<Patient> search(String query, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, u.username AS archived_by_username "
                        + "FROM patients p LEFT JOIN users u ON p.archived_by = u.id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            String trimmed = query.trim();
            sql.append(" AND (CAST(p.id AS CHAR) = ? OR LOWER(p.name) LIKE ?)");
            params.add(trimmed);
            params.add("%" + trimmed.toLowerCase() + "%");
        }

        if ("ACTIVE".equalsIgnoreCase(statusFilter) || "ARCHIVED".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND p.status = ?");
            params.add(statusFilter.toUpperCase());
        }

        sql.append(" ORDER BY p.status ASC, p.id ASC");

        List<Patient> patients = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    patients.add(mapRow(rs));
                }
            }
        }
        return patients;
    }

    /**
     * Finds a single patient record by ID (whether active or archived).
     */
    public Patient findById(int id) throws SQLException {
        String sql = "SELECT p.*, u.username AS archived_by_username "
                + "FROM patients p LEFT JOIN users u ON p.archived_by = u.id WHERE p.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Returns all ACTIVE patients ordered by name (used in the Add Reading dropdown).
     */
    public List<Patient> findAllActive() throws SQLException {
        String sql = "SELECT p.*, NULL AS archived_by_username FROM patients p "
                + "WHERE p.status = 'ACTIVE' ORDER BY p.name ASC";
        List<Patient> patients = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                patients.add(mapRow(rs));
            }
        }
        return patients;
    }

    /**
     * Returns all ARCHIVED patients ordered by most recently archived first.
     */
    public List<Patient> findArchived() throws SQLException {
        String sql = "SELECT p.*, u.username AS archived_by_username "
                + "FROM patients p LEFT JOIN users u ON p.archived_by = u.id "
                + "WHERE p.status = 'ARCHIVED' ORDER BY p.archived_on DESC, p.id DESC";
        List<Patient> patients = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                patients.add(mapRow(rs));
            }
        }
        return patients;
    }

    /**
     * Inserts a new patient with status='ACTIVE' and returns the generated patient ID.
     */
    public int insert(Patient patient) throws SQLException {
        String sql = "INSERT INTO patients (name, age, gender, phone, diabetes_type, status) "
                + "VALUES (?, ?, ?, ?, ?, 'ACTIVE')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, patient.getName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getDiabetesType());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    /**
     * Updates demographic and diabetes type fields for an existing patient.
     */
    public boolean update(Patient patient) throws SQLException {
        String sql = "UPDATE patients SET name = ?, age = ?, gender = ?, phone = ?, diabetes_type = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getDiabetesType());
            ps.setInt(6, patient.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates allergies and doctor's clinical notes for a patient.
     */
    public boolean updateAllergiesAndNotes(int patientId, String allergies, String doctorNotes) throws SQLException {
        String sql = "UPDATE patients SET allergies = ?, doctor_notes = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, allergies);
            ps.setString(2, doctorNotes);
            ps.setInt(3, patientId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Marks a patient as ARCHIVED without deleting any data.
     */
    public boolean archive(int patientId, int archivedByUserId) throws SQLException {
        String sql = "UPDATE patients SET status = 'ARCHIVED', archived_by = ?, archived_on = NOW() "
                + "WHERE id = ? AND status = 'ACTIVE'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, archivedByUserId);
            ps.setInt(2, patientId);
            return ps.executeUpdate() > 0;
        }
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setAge(rs.getInt("age"));
        p.setGender(rs.getString("gender"));
        p.setPhone(rs.getString("phone"));
        p.setDiabetesType(rs.getString("diabetes_type"));
        p.setAllergies(rs.getString("allergies"));
        p.setDoctorNotes(rs.getString("doctor_notes"));
        p.setStatus(rs.getString("status"));

        int archivedByVal = rs.getInt("archived_by");
        if (!rs.wasNull()) {
            p.setArchivedBy(archivedByVal);
        }
        p.setArchivedByUsername(rs.getString("archived_by_username"));

        Timestamp archivedOnTs = rs.getTimestamp("archived_on");
        if (archivedOnTs != null) {
            p.setArchivedOn(archivedOnTs.toLocalDateTime());
        }
        return p;
    }
}
