package com.dprms.util;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Helper used by servlets to verify session authentication and role permissions.
 * When a user lacks the required role, responds with HTTP 403 and forwards to access-restricted.jsp.
 */
public final class RoleUtil {

    private RoleUtil() {
    }

    /**
     * Checks that the current session belongs to a Doctor.
     * If not, sends HTTP 403 and forwards to the Access Restricted page.
     *
     * @return true if the user is a Doctor; false if access was denied
     */
    public static boolean requireDoctor(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String role = getSessionRole(request);
        if (!"Doctor".equals(role)) {
            denyAccess(request, response);
            return false;
        }
        return true;
    }

    /**
     * Checks that the current session belongs to either a Doctor or a Nurse.
     */
    public static boolean requireDoctorOrNurse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String role = getSessionRole(request);
        if (!"Doctor".equals(role) && !"Nurse".equals(role)) {
            denyAccess(request, response);
            return false;
        }
        return true;
    }

    public static int getSessionUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object val = session != null ? session.getAttribute("userId") : null;
        return val instanceof Integer ? (Integer) val : -1;
    }

    public static String getSessionRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object val = session != null ? session.getAttribute("role") : null;
        return val instanceof String ? (String) val : null;
    }

    private static void denyAccess(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/WEB-INF/views/access-restricted.jsp").forward(request, response);
    }
}
