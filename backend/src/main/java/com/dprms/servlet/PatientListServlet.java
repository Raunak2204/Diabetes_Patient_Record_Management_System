package com.dprms.servlet;

import com.dprms.dao.PatientDAO;
import com.dprms.model.Patient;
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
 * Displays the patient directory (home page for both Doctor and Nurse)
 * with search by name or ID and a status filter that includes archived patients.
 */
@WebServlet("/patients")
public class PatientListServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctorOrNurse(request, response)) {
            return;
        }

        String role = RoleUtil.getSessionRole(request);
        String query = request.getParameter("q");
        String status = request.getParameter("status");
        if (!"Doctor".equals(role)) {
            // Nurses only see ACTIVE patients in the directory
            status = "ACTIVE";
        } else if (status == null || status.isBlank()) {
            status = "ALL";
        }

        try {
            List<Patient> patients = patientDAO.search(query, status);
            request.setAttribute("patients", patients);
            request.setAttribute("query", query != null ? query.trim() : "");
            request.setAttribute("status", status.toUpperCase());
            request.getRequestDispatcher("/WEB-INF/views/patients.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load patient records", e);
        }
    }
}
