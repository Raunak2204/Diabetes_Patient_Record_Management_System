package com.dprms.servlet;

import com.dprms.dao.PatientDAO;
import com.dprms.dao.ReadingDAO;
import com.dprms.model.Patient;
import com.dprms.model.Reading;
import com.dprms.util.AuditLogger;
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
 * Loads chronologically ordered blood sugar readings for Chart.js trend visualization
 * and highlights abnormal readings in red. Accessible to both Doctor and Nurse.
 */
@WebServlet("/readings/graph")
public class ReadingGraphServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();
    private final ReadingDAO readingDAO = new ReadingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctorOrNurse(request, response)) {
            return;
        }

        Integer patientId = PatientFormHelper.parseId(request.getParameter("patientId"));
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
            if (patient.isArchived() && !RoleUtil.requireDoctor(request, response)) {
                return;
            }

            List<Reading> readings = readingDAO.findAllByPatientIdAsc(patientId);

            int userId = RoleUtil.getSessionUserId(request);
            String role = RoleUtil.getSessionRole(request);
            AuditLogger.log(userId, role, patientId, "VIEW");

            request.setAttribute("patient", patient);
            request.setAttribute("readings", readings);
            request.getRequestDispatcher("/WEB-INF/views/reading-graph.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load blood sugar trend graph", e);
        }
    }
}
