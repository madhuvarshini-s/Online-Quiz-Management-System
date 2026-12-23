package com.quiz.filter;

import java.io.IOException;

import com.quiz.model.User;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Enforces session-based authentication and role-based access control (RBAC)
 * before requests reach Spring MVC controllers.
 */
public class AuthFilter implements Filter {

    public static final String SESSION_USER_KEY = "loggedInUser";

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Static assets do not require authentication
        if (path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        boolean isAdminRoute = path.startsWith("/admin/") || path.equals("/admin");
        boolean isAdminLogin = path.equals("/admin/login");
        boolean isStudentRoute = path.startsWith("/student/") || path.equals("/student");
        boolean isAuthPage = path.equals("/login") || path.equals("/register") || isAdminLogin;

        if (isAuthPage) {
            preventCaching(response);
        }

        if (isAdminRoute && !isAdminLogin) {
            preventCaching(response);
            User user = getSessionUser(request);
            if (user == null) {
                handleUnauthenticated(request, response, contextPath + "/admin/login");
                return;
            }
            if (!user.isAdmin()) {
                handleForbidden(request, response, "Administrator access is required to view this page.");
                return;
            }
        } else if (isStudentRoute) {
            preventCaching(response);
            User user = getSessionUser(request);
            if (user == null) {
                handleUnauthenticated(request, response, contextPath + "/login");
                return;
            }
            if (!user.isStudent()) {
                handleForbidden(request, response, "This section is restricted to registered students.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private User getSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute(SESSION_USER_KEY);
        return attr instanceof User user ? user : null;
    }

    private void handleUnauthenticated(HttpServletRequest request, HttpServletResponse response, String loginUrl)
            throws IOException {
        if (isAjaxRequest(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Your session has expired. Please log in again.\"}");
            return;
        }
        response.sendRedirect(loginUrl);
    }

    private void handleForbidden(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException, ServletException {
        if (isAjaxRequest(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"" + message + "\"}");
            return;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("statusCode", 403);
        request.setAttribute("errorTitle", "Access Denied");
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(request, response);
    }

    private void preventCaching(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || (accept != null && accept.contains("application/json"));
    }
}
