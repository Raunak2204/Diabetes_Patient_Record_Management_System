package com.dprms.servlet;

import com.dprms.model.Patient;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;

/**
 * Shared form parsing and server-side validation helper for Add and Edit Patient servlets.
 */
final class PatientFormHelper {

    private static final Set<String> VALID_GENDERS = Set.of("Male", "Female", "Other");
    private static final Set<String> VALID_DIABETES_TYPES = Set.of(
            "Type 1", "Type 2", "Gestational", "Prediabetes"
    );

    private PatientFormHelper() {
    }

    /**
     * Parses patient fields from the HTTP request and returns an error message if invalid, or null if valid.
     */
    static String populateAndValidate(HttpServletRequest request, Patient patient) {
        String name = trimParam(request.getParameter("name"));
        String ageStr = trimParam(request.getParameter("age"));
        String gender = trimParam(request.getParameter("gender"));
        String phone = trimParam(request.getParameter("phone"));
        String diabetesType = trimParam(request.getParameter("diabetesType"));

        patient.setName(name);
        patient.setGender(gender);
        patient.setPhone(phone);
        patient.setDiabetesType(diabetesType);

        if (name.isEmpty() || name.length() > 100) {
            return "Patient name is required (maximum 100 characters).";
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            return "Age must be a valid whole number.";
        }
        if (age < 1 || age > 120) {
            return "Age must be between 1 and 120.";
        }
        patient.setAge(age);

        if (!VALID_GENDERS.contains(gender)) {
            return "Please select a valid gender.";
        }
        if (phone.isEmpty() || phone.length() > 20) {
            return "Phone number is required (maximum 20 characters).";
        }
        if (!VALID_DIABETES_TYPES.contains(diabetesType)) {
            return "Please select a valid diabetes type.";
        }
        return null;
    }

    static Integer parseId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String trimParam(String value) {
        return value == null ? "" : value.trim();
    }
}
