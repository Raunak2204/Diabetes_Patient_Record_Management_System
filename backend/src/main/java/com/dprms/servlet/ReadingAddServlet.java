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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

/**
 * Allows both Doctors and Nurses to record blood sugar readings and optional HbA1c values.
 * Performs server-side numeric and range validation and writes an ADD audit entry.
 */
@WebServlet("/readings/add")
public class ReadingAddServlet extends HttpServlet {

    private static final Set<String> VALID_TYPES = Set.of("Fasting", "After meal", "Random");
    private static final BigDecimal MIN_SUGAR = new BigDecimal("20.0");
    private static final BigDecimal MAX_SUGAR = new BigDecimal("1000.0");
    private static final BigDecimal MIN_HBA1C = new BigDecimal("3.0");
    private static final BigDecimal MAX_HBA1C = new BigDecimal("20.0");
    private static final DateTimeFormatter INPUT_DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final PatientDAO patientDAO = new PatientDAO();
    private final ReadingDAO readingDAO = new ReadingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctorOrNurse(request, response)) {
            return;
        }

        try {
            Integer patientId = PatientFormHelper.parseId(request.getParameter("patientId"));
            populateFormOptions(request, patientId);
            request.setAttribute("dateTimeVal", LocalDateTime.now().format(INPUT_DT_FMT));
            request.getRequestDispatcher("/WEB-INF/views/reading-form.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load reading form", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleUtil.requireDoctorOrNurse(request, response)) {
            return;
        }

        String patientIdStr = request.getParameter("patientId");
        String valueStr = request.getParameter("value");
        String readingType = request.getParameter("readingType");
        String dateTimeStr = request.getParameter("dateTime");
        String hba1cStr = request.getParameter("hba1c");

        Integer patientId = PatientFormHelper.parseId(patientIdStr);

        request.setAttribute("selectedPatientId", patientId);
        request.setAttribute("valueVal", valueStr != null ? valueStr.trim() : "");
        request.setAttribute("readingTypeVal", readingType != null ? readingType.trim() : "");
        request.setAttribute("dateTimeVal", dateTimeStr != null ? dateTimeStr.trim() : "");
        request.setAttribute("hba1cVal", hba1cStr != null ? hba1cStr.trim() : "");

        try {
            String error = null;
            Patient patient = patientId != null ? patientDAO.findById(patientId) : null;
            BigDecimal sugarValue = null;
            LocalDateTime dateTime = null;
            BigDecimal hba1c = null;

            if (patient == null) {
                error = "Please select a valid patient.";
            } else if (patient.isArchived()) {
                error = "Cannot add readings to an archived patient.";
            } else if (valueStr == null || valueStr.isBlank()) {
                error = "Blood sugar value (mg/dL) is required.";
            } else {
                try {
                    sugarValue = new BigDecimal(valueStr.trim());
                    if (sugarValue.compareTo(MIN_SUGAR) < 0 || sugarValue.compareTo(MAX_SUGAR) > 0) {
                        error = "Blood sugar value must be between 20 and 1000 mg/dL.";
                    }
                } catch (NumberFormatException e) {
                    error = "Blood sugar value must be a valid number.";
                }
            }

            if (error == null && (readingType == null || !VALID_TYPES.contains(readingType.trim()))) {
                error = "Please select a valid reading type (Fasting, After meal, or Random).";
            }

            if (error == null) {
                if (dateTimeStr == null || dateTimeStr.isBlank()) {
                    error = "Date and time are required.";
                } else {
                    try {
                        dateTime = LocalDateTime.parse(dateTimeStr.trim());
                    } catch (DateTimeParseException e) {
                        error = "Please enter a valid date and time.";
                    }
                }
            }

            if (error == null && hba1cStr != null && !hba1cStr.isBlank()) {
                try {
                    hba1c = new BigDecimal(hba1cStr.trim());
                    if (hba1c.compareTo(MIN_HBA1C) < 0 || hba1c.compareTo(MAX_HBA1C) > 0) {
                        error = "HbA1c must be between 3.0% and 20.0%.";
                    }
                } catch (NumberFormatException e) {
                    error = "HbA1c must be a valid percentage number.";
                }
            }

            if (error != null) {
                populateFormOptions(request, patientId);
                request.setAttribute("error", error);
                request.getRequestDispatcher("/WEB-INF/views/reading-form.jsp").forward(request, response);
                return;
            }

            int userId = RoleUtil.getSessionUserId(request);
            String role = RoleUtil.getSessionRole(request);

            Reading reading = new Reading();
            reading.setPatientId(patientId);
            reading.setValue(sugarValue);
            reading.setReadingType(readingType.trim());
            reading.setDateTime(dateTime);
            reading.setHba1c(hba1c);
            reading.setAddedBy(userId);

            readingDAO.insert(reading);
            AuditLogger.log(userId, role, patientId, "ADD");

            request.getSession().setAttribute("flashSuccess", "Blood sugar reading recorded successfully.");
            response.sendRedirect(request.getContextPath() + "/patients/view?id=" + patientId);
        } catch (SQLException e) {
            throw new ServletException("Unable to save blood sugar reading", e);
        }
    }

    private void populateFormOptions(HttpServletRequest request, Integer patientId) throws SQLException {
        List<Patient> activePatients = patientDAO.findAllActive();
        request.setAttribute("activePatients", activePatients);
        if (patientId != null) {
            Patient selectedPatient = patientDAO.findById(patientId);
            if (selectedPatient != null && !selectedPatient.isArchived()) {
                request.setAttribute("selectedPatient", selectedPatient);
                request.setAttribute("selectedPatientId", patientId);
            } else {
                request.setAttribute("selectedPatientId", null);
            }
        }
    }
}
