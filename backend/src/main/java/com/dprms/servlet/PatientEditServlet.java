package com.dprms.servlet;

import com.dprms.dao.PatientDAO;
import com.dprms.model.Patient;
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
 * Allows a Doctor to edit an existing patient's demographic and diabetes type details.
 * Nurses receive HTTP 403 Access Restricted.
 */
@WebServlet("/patients/edit")
public class PatientEditServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }

        Integer patientId = PatientFormHelper.parseId(request.getParameter("id"));
        if (patientId == null) {
            response.sendRedirect(request.getContextPath() + "/patients");
            return;
        }

        try {
            Patient patient = patientDAO.findById(patientId);
            if (patient == null) {
                response.sendRedirect(request.getContextPath() + "/patients");
                return;
            }
            if (patient.isArchived()) {
                request.getSession().setAttribute("flashError", "Archived patient records are read-only and cannot be edited.");
                response.sendRedirect(request.getContextPath() + "/patients/view?id=" + patientId);
                return;
            }
            request.setAttribute("mode", "edit");
            request.setAttribute("patient", patient);
            request.getRequestDispatcher("/WEB-INF/views/patient-form.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load patient for editing", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }

        Integer patientId = PatientFormHelper.parseId(request.getParameter("id"));
        if (patientId == null) {
            response.sendRedirect(request.getContextPath() + "/patients");
            return;
        }

        Patient patient = new Patient();
        patient.setId(patientId);
        String validationError = PatientFormHelper.populateAndValidate(request, patient);
        if (validationError != null) {
            request.setAttribute("mode", "edit");
            request.setAttribute("patient", patient);
            request.setAttribute("error", validationError);
            request.getRequestDispatcher("/WEB-INF/views/patient-form.jsp").forward(request, response);
            return;
        }

        try {
            Patient existing = patientDAO.findById(patientId);
            if (existing == null) {
                response.sendRedirect(request.getContextPath() + "/patients");
                return;
            }
            if (existing.isArchived()) {
                request.getSession().setAttribute("flashError", "Archived patient records are read-only and cannot be edited.");
                response.sendRedirect(request.getContextPath() + "/patients/view?id=" + patientId);
                return;
            }

            boolean updated = patientDAO.update(patient);
            if (!updated) {
                response.sendRedirect(request.getContextPath() + "/patients");
                return;
            }
            int userId = RoleUtil.getSessionUserId(request);
            String role = RoleUtil.getSessionRole(request);
            AuditLogger.log(userId, role, patientId, "EDIT");

            request.getSession().setAttribute("flashSuccess", "Patient record updated successfully.");
            response.sendRedirect(request.getContextPath() + "/patients/view?id=" + patientId);
        } catch (SQLException e) {
            throw new ServletException("Unable to update patient record", e);
        }
    }
}
