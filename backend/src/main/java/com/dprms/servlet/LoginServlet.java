package com.dprms.servlet;

import com.dprms.dao.UserDAO;
import com.dprms.model.User;
import com.dprms.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles clinic staff login using PreparedStatement user lookup and jBCrypt password verification.
 * Tracks failed login attempts in the database.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String LOGIN_ERROR = "Invalid username or password. This attempt has been recorded.";
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            request.setAttribute("error", LOGIN_ERROR);
            request.setAttribute("username", username != null ? username.trim() : "");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        String trimmedUsername = username.trim();
        try {
            User user = userDAO.findByUsername(trimmedUsername);
            if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                if (user != null) {
                    userDAO.incrementFailedAttempts(user.getId());
                }
                request.setAttribute("error", LOGIN_ERROR);
                request.setAttribute("username", trimmedUsername);
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            userDAO.resetFailedAttempts(user.getId());

            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());

            response.sendRedirect(request.getContextPath() + "/patients");
        } catch (SQLException e) {
            throw new ServletException("Database error during authentication", e);
        }
    }
}
