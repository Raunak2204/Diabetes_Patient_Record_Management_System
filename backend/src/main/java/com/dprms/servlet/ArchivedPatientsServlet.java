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
 * Displays the list of archived patient records (Doctor only).
 * Nurses receive HTTP 403 Access Restricted.
 */
@WebServlet("/patients/archived")
public class ArchivedPatientsServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctor(request, response)) {
            return;
        }

        try {
            List<Patient> archivedPatients = patientDAO.findArchived();
            request.setAttribute("archivedPatients", archivedPatients);
            request.getRequestDispatcher("/WEB-INF/views/archived-patients.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load archived patient records", e);
        }
    }
}
