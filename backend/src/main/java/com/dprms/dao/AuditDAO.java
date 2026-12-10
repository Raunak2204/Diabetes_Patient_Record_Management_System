package com.dprms.dao;

import com.dprms.model.AuditEntry;
import com.dprms.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the audit_log table.
 * Audit entries are append-only and never modified or deleted.
 */
public class AuditDAO {

    /**
     * Inserts a new audit log entry with the current timestamp.
     */
    public void insert(int userId, String role, Integer patientId, String action) throws SQLException {
        String sql = "INSERT INTO audit_log (timestamp, user_id, role, patient_id, action) "
                + "VALUES (NOW(), ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, role);
            if (patientId != null) {
                ps.setInt(3, patientId);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, action);
            ps.executeUpdate();
        }
    }

    /**
     * Queries audit log entries newest-first with optional filters for userId, patientId, and action.
     */
    public List<AuditEntry> findFiltered(Integer userId, Integer patientId, String action) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT a.id, a.timestamp, a.user_id, u.username, a.role, a.patient_id, "
                        + "p.name AS patient_name, a.action "
                        + "FROM audit_log a "
                        + "JOIN users u ON a.user_id = u.id "
                        + "LEFT JOIN patients p ON a.patient_id = p.id "
                        + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (userId != null) {
            sql.append(" AND a.user_id = ?");
            params.add(userId);
        }
        if (patientId != null) {
            sql.append(" AND a.patient_id = ?");
            params.add(patientId);
        }
        if (action != null && !action.isBlank()) {
            sql.append(" AND a.action = ?");
            params.add(action.trim().toUpperCase());
        }

        sql.append(" ORDER BY a.timestamp DESC, a.id DESC");

        List<AuditEntry> entries = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditEntry entry = new AuditEntry();
                    entry.setId(rs.getInt("id"));
                    Timestamp ts = rs.getTimestamp("timestamp");
                    if (ts != null) {
                        entry.setTimestamp(ts.toLocalDateTime());
                    }
                    entry.setUserId(rs.getInt("user_id"));
                    entry.setUsername(rs.getString("username"));
                    entry.setRole(rs.getString("role"));
                    int pid = rs.getInt("patient_id");
                    if (!rs.wasNull()) {
                        entry.setPatientId(pid);
                    }
                    entry.setPatientName(rs.getString("patient_name"));
                    entry.setAction(rs.getString("action"));
                    entries.add(entry);
                }
            }
        }
        return entries;
    }
}
