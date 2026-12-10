package com.dprms.servlet;

import com.dprms.dao.PatientDAO;
import com.dprms.util.AuditLogger;
import com.dprms.util.RoleUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Archives an active patient record (Doctor only).
 * Records are never deleted; archived records remain searchable.
 */
@WebServlet("/patients/archive")
public class PatientArchiveServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }
        response.sendRedirect(request.getContextPath() + "/patients/archived");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }

        Integer patientId = PatientFormHelper.parseId(request.getParameter("patientId"));
        if (patientId == null) {
            response.sendRedirect(request.getContextPath() + "/patients");
            return;
        }

        try {
            int userId = RoleUtil.getSessionUserId(request);
            String role = RoleUtil.getSessionRole(request);
            boolean archived = patientDAO.archive(patientId, userId);
            if (archived) {
                AuditLogger.log(userId, role, patientId, "ARCHIVE");
                request.getSession().setAttribute("flashSuccess",
                        "Patient archived. Nothing has been deleted; the record remains searchable.");
            }
            response.sendRedirect(request.getContextPath() + "/patients/archived");
        } catch (SQLException e) {
            throw new ServletException("Unable to archive patient record", e);
        }
    }
}
