package com.dprms.dao;

import com.dprms.model.Reading;
import com.dprms.util.DBUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the readings table (blood sugar and HbA1c).
 */
public class ReadingDAO {

    /**
     * Fetches the most recent readings for a patient (newest first), limited to N rows.
     */
    public List<Reading> findLatestByPatientId(int patientId, int limit) throws SQLException {
        String sql = "SELECT r.*, u.username AS added_by_username "
                + "FROM readings r JOIN users u ON r.added_by = u.id "
                + "WHERE r.patient_id = ? ORDER BY r.date_time DESC, r.id DESC LIMIT ?";
        List<Reading> readings = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    readings.add(mapRow(rs));
                }
            }
        }
        return readings;
    }

    /**
     * Fetches all readings for a patient ordered chronologically (oldest first) for charting.
     */
    public List<Reading> findAllByPatientIdAsc(int patientId) throws SQLException {
        String sql = "SELECT r.*, u.username AS added_by_username "
                + "FROM readings r JOIN users u ON r.added_by = u.id "
                + "WHERE r.patient_id = ? ORDER BY r.date_time ASC, r.id ASC";
        List<Reading> readings = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    readings.add(mapRow(rs));
                }
            }
        }
        return readings;
    }

    /**
     * Returns the most recent non-null HbA1c value for a patient, or null if none recorded.
     */
    public BigDecimal findLatestHbA1c(int patientId) throws SQLException {
        String sql = "SELECT hba1c FROM readings WHERE patient_id = ? AND hba1c IS NOT NULL "
                + "ORDER BY date_time DESC, id DESC LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("hba1c");
                }
            }
        }
        return null;
    }

    /**
     * Inserts a new blood sugar reading (with optional HbA1c).
     */
    public void insert(Reading reading) throws SQLException {
        String sql = "INSERT INTO readings (patient_id, value, reading_type, date_time, hba1c, added_by) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reading.getPatientId());
            ps.setBigDecimal(2, reading.getValue());
            ps.setString(3, reading.getReadingType());
            ps.setTimestamp(4, Timestamp.valueOf(reading.getDateTime()));
            if (reading.getHba1c() != null) {
                ps.setBigDecimal(5, reading.getHba1c());
            } else {
                ps.setNull(5, Types.DECIMAL);
            }
            ps.setInt(6, reading.getAddedBy());
            ps.executeUpdate();
        }
    }

    private Reading mapRow(ResultSet rs) throws SQLException {
        Reading r = new Reading();
        r.setId(rs.getInt("id"));
        r.setPatientId(rs.getInt("patient_id"));
        r.setValue(rs.getBigDecimal("value"));
        r.setReadingType(rs.getString("reading_type"));
        Timestamp ts = rs.getTimestamp("date_time");
        if (ts != null) {
            r.setDateTime(ts.toLocalDateTime());
        }
        r.setHba1c(rs.getBigDecimal("hba1c"));
        r.setAddedBy(rs.getInt("added_by"));
        r.setAddedByUsername(rs.getString("added_by_username"));
        return r;
    }
}
