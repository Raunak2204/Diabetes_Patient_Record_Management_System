package com.dprms.servlet;

import com.dprms.dao.AuditDAO;
import com.dprms.dao.UserDAO;
import com.dprms.model.AuditEntry;
import com.dprms.model.User;
import com.dprms.util.RoleUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Displays the clinic audit trail newest-first with filters for user, patient ID, and action.
 * Accessible to Doctors only; Nurses receive HTTP 403 Access Restricted.
 */
@WebServlet("/audit")
public class AuditLogServlet extends HttpServlet {

    private final AuditDAO auditDAO = new AuditDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }

        Integer filterUserId = PatientFormHelper.parseId(request.getParameter("userId"));
        Integer filterPatientId = PatientFormHelper.parseId(request.getParameter("patientId"));
        String filterAction = request.getParameter("action");
        if (filterAction != null) {
            filterAction = filterAction.trim().toUpperCase();
        }

        try {
            List<AuditEntry> entries = auditDAO.findFiltered(filterUserId, filterPatientId, filterAction);
            List<User> users = userDAO.findAll();

            request.setAttribute("entries", entries);
            request.setAttribute("users", users);
            request.setAttribute("filterUserId", filterUserId);
            request.setAttribute("filterPatientId", filterPatientId != null ? filterPatientId.toString() : "");
            request.setAttribute("filterAction", filterAction != null ? filterAction : "");
            request.getRequestDispatcher("/WEB-INF/views/audit-log.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load audit log", e);
        }
    }
}
