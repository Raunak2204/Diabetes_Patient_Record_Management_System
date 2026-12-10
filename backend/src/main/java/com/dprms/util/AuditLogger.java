package com.dprms.util;

import com.dprms.dao.AuditDAO;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Single entry point for recording audit trail events (VIEW, ADD, EDIT, ARCHIVE).
 * Every servlet that views, adds, edits, or archives a record calls AuditLogger.log(...).
 */
public final class AuditLogger {

    private static final Logger LOGGER = Logger.getLogger(AuditLogger.class.getName());
    private static final AuditDAO AUDIT_DAO = new AuditDAO();

    private AuditLogger() {
    }

    /**
     * Writes an audit entry to the audit_log table.
     *
     * @param userId    ID of the logged-in user performing the action
     * @param role      role of the user ("Doctor" or "Nurse")
     * @param patientId affected patient ID, or null if not specific to one patient
     * @param action    one of VIEW, ADD, EDIT, ARCHIVE
     */
    public static void log(int userId, String role, Integer patientId, String action) {
        try {
            AUDIT_DAO.insert(userId, role, patientId, action);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to write audit log entry", e);
        }
    }
}
