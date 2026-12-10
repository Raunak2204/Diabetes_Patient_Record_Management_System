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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Displays a patient's profile, latest HbA1c, allergies, notes, and last 5 blood sugar readings.
 * Writes a VIEW audit log entry whenever accessed.
 */
@WebServlet("/patients/view")
public class PatientViewServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();
    private final ReadingDAO readingDAO = new ReadingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctorOrNurse(request, response)) {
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
            if (patient.isArchived() && !RoleUtil.requireDoctor(request, response)) {
                return;
            }

            List<Reading> recentReadings = readingDAO.findLatestByPatientId(patientId, 5);
            BigDecimal latestHba1c = readingDAO.findLatestHbA1c(patientId);

            int userId = RoleUtil.getSessionUserId(request);
            String role = RoleUtil.getSessionRole(request);
            AuditLogger.log(userId, role, patientId, "VIEW");

            request.setAttribute("patient", patient);
            request.setAttribute("recentReadings", recentReadings);
            request.setAttribute("latestHba1c", latestHba1c);
            request.getRequestDispatcher("/WEB-INF/views/patient-view.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load patient profile", e);
        }
    }
}
