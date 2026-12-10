package com.dprms.servlet;

import com.dprms.dao.MedicineDAO;
import com.dprms.dao.PatientDAO;
import com.dprms.model.Medicine;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Manages prescribed medicines, allergies, and doctor's clinical notes for a patient (Doctor only).
 * Nurses receive HTTP 403 Access Restricted.
 */
@WebServlet("/medicines")
public class MedicineServlet extends HttpServlet {

    private final PatientDAO patientDAO = new PatientDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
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
            Patient patient = patientDAO.findById(patientId);
            if (patient == null) {
                response.sendRedirect(request.getContextPath() + "/patients");
                return;
            }
            List<Medicine> medicines = medicineDAO.findByPatientId(patientId);
            request.setAttribute("patient", patient);
            request.setAttribute("medicines", medicines);
            request.setAttribute("todayDate", LocalDate.now().toString());
            request.getRequestDispatcher("/WEB-INF/views/medicines.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load medicines and allergies", e);
        }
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

        String formAction = request.getParameter("formAction");
        int userId = RoleUtil.getSessionUserId(request);
        String role = RoleUtil.getSessionRole(request);

        try {
            Patient patient = patientDAO.findById(patientId);
            if (patient == null) {
                response.sendRedirect(request.getContextPath() + "/patients");
                return;
            }
            if (patient.isArchived()) {
                request.getSession().setAttribute("flashError", "Archived patient records are read-only and cannot be modified.");
                response.sendRedirect(request.getContextPath() + "/medicines?patientId=" + patientId);
                return;
            }

            if ("addMedicine".equals(formAction)) {
                handleAddMedicine(request, response, patient, userId, role);
            } else if ("updateClinical".equals(formAction)) {
                handleUpdateClinical(request, response, patientId, userId, role);
            } else {
                response.sendRedirect(request.getContextPath() + "/medicines?patientId=" + patientId);
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to update medicines or clinical notes", e);
        }
    }

    private void handleAddMedicine(HttpServletRequest request, HttpServletResponse response,
                                   Patient patient, int userId, String role)
            throws SQLException, ServletException, IOException {
        String name = request.getParameter("name");
        String dose = request.getParameter("dose");
        String startDateStr = request.getParameter("startDate");

        String trimmedName = name != null ? name.trim() : "";
        String trimmedDose = dose != null ? dose.trim() : "";
        LocalDate startDate = null;
        String error = null;

        if (trimmedName.isEmpty() || trimmedName.length() > 100) {
            error = "Medicine name is required (maximum 100 characters).";
        } else if (trimmedDose.isEmpty() || trimmedDose.length() > 100) {
            error = "Dose is required (maximum 100 characters).";
        } else if (startDateStr == null || startDateStr.isBlank()) {
            error = "Start date is required.";
        } else {
            try {
                startDate = LocalDate.parse(startDateStr.trim());
            } catch (DateTimeParseException e) {
                error = "Please enter a valid start date.";
            }
        }

        if (error != null) {
            List<Medicine> medicines = medicineDAO.findByPatientId(patient.getId());
            request.setAttribute("patient", patient);
            request.setAttribute("medicines", medicines);
            request.setAttribute("medNameVal", trimmedName);
            request.setAttribute("medDoseVal", trimmedDose);
            request.setAttribute("todayDate", startDateStr != null ? startDateStr.trim() : LocalDate.now().toString());
            request.setAttribute("error", error);
            request.getRequestDispatcher("/WEB-INF/views/medicines.jsp").forward(request, response);
            return;
        }

        Medicine medicine = new Medicine();
        medicine.setPatientId(patient.getId());
        medicine.setName(trimmedName);
        medicine.setDose(trimmedDose);
        medicine.setStartDate(startDate);
        medicineDAO.insert(medicine);

        AuditLogger.log(userId, role, patient.getId(), "ADD");
        request.getSession().setAttribute("flashSuccess", "Medicine '" + trimmedName + "' added.");
        response.sendRedirect(request.getContextPath() + "/medicines?patientId=" + patient.getId());
    }

    private void handleUpdateClinical(HttpServletRequest request, HttpServletResponse response,
                                      int patientId, int userId, String role)
            throws SQLException, IOException {
        String allergies = request.getParameter("allergies");
        String doctorNotes = request.getParameter("doctorNotes");

        String cleanAllergies = allergies != null ? allergies.trim() : "";
        String cleanNotes = doctorNotes != null ? doctorNotes.trim() : "";

        patientDAO.updateAllergiesAndNotes(
                patientId,
                cleanAllergies.isEmpty() ? null : cleanAllergies,
                cleanNotes.isEmpty() ? null : cleanNotes
        );

        AuditLogger.log(userId, role, patientId, "EDIT");
        request.getSession().setAttribute("flashSuccess", "Allergies and doctor's notes updated.");
        response.sendRedirect(request.getContextPath() + "/medicines?patientId=" + patientId);
    }
}
