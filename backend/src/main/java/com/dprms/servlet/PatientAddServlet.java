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
 * Allows a Doctor to register a new patient record (status defaults to ACTIVE).
 * Nurses receive HTTP 403 Access Restricted.
 */
@WebServlet("/patients/add")
public class PatientAddServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }
        request.setAttribute("mode", "add");
        request.setAttribute("patient", new Patient());
        request.getRequestDispatcher("/WEB-INF/views/patient-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }

        Patient patient = new Patient();
        String validationError = PatientFormHelper.populateAndValidate(request, patient);
        if (validationError != null) {
            request.setAttribute("mode", "add");
            request.setAttribute("patient", patient);
            request.setAttribute("error", validationError);
            request.getRequestDispatcher("/WEB-INF/views/patient-form.jsp").forward(request, response);
            return;
        }

        try {
            int newPatientId = patientDAO.insert(patient);
            int userId = RoleUtil.getSessionUserId(request);
            String role = RoleUtil.getSessionRole(request);
            AuditLogger.log(userId, role, newPatientId, "ADD");

            request.getSession().setAttribute("flashSuccess", "Patient record #" + newPatientId + " created successfully.");
            response.sendRedirect(request.getContextPath() + "/patients/view?id=" + newPatientId);
        } catch (SQLException e) {
            throw new ServletException("Unable to add patient record", e);
        }
    }
}
