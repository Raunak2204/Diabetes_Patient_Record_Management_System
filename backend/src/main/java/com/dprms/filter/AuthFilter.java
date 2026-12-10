package com.dprms.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Authentication filter protecting all application routes except /login and static assets.
 * Redirects unauthenticated visitors to the login page.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        boolean isStaticAsset = path.startsWith("/assets/") || path.equals("/favicon.ico");
        boolean isLoginPath = path.equals("/login");

        HttpSession session = request.getSession(false);
        boolean isLoggedIn = session != null && session.getAttribute("userId") != null;

        if (isStaticAsset) {
            chain.doFilter(request, response);
            return;
        }

        if (path.isEmpty() || path.equals("/") || path.equals("/index.jsp")) {
            response.sendRedirect(contextPath + (isLoggedIn ? "/patients" : "/login"));
            return;
        }

        if (isLoginPath) {
            if (isLoggedIn && "GET".equalsIgnoreCase(request.getMethod())) {
                response.sendRedirect(contextPath + "/patients");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        if (!isLoggedIn) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // Prevent browser caching of sensitive patient records after logout
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }
}
