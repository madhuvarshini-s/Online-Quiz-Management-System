package com.quiz.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Synchronizer-token CSRF protection filter.
 * Issues a cryptographically random token per session and validates it
 * on every state-changing HTTP request (POST, PUT, DELETE, PATCH).
 */
public class CsrfFilter implements Filter {

    public static final String SESSION_TOKEN_KEY = "csrfToken";
    public static final String PARAM_NAME = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private static final Set<String> STATE_CHANGING_METHODS = Set.of("POST", "PUT", "DELETE", "PATCH");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        String method = request.getMethod().toUpperCase();
        if (STATE_CHANGING_METHODS.contains(method)) {
            HttpSession session = request.getSession(false);
            String expectedToken = session != null ? (String) session.getAttribute(SESSION_TOKEN_KEY) : null;
            String providedToken = request.getHeader(HEADER_NAME);
            if (providedToken == null || providedToken.isBlank()) {
                providedToken = request.getParameter(PARAM_NAME);
            }

            if (!tokensMatch(expectedToken, providedToken)) {
                rejectRequest(request, response);
                return;
            }
            request.setAttribute(SESSION_TOKEN_KEY, expectedToken);
        } else {
            HttpSession session = request.getSession(true);
            String token = (String) session.getAttribute(SESSION_TOKEN_KEY);
            if (token == null || token.isBlank()) {
                token = generateToken();
                session.setAttribute(SESSION_TOKEN_KEY, token);
            }
            request.setAttribute(SESSION_TOKEN_KEY, token);
        }

        chain.doFilter(request, response);
    }

    public static String generateToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    private boolean tokensMatch(String expected, String provided) {
        if (expected == null || provided == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8)
        );
    }

    private void rejectRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (isAjaxRequest(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"Invalid CSRF Token\",\"message\":\"Security token missing or expired. Please refresh the page.\"}");
            return;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("statusCode", 403);
        request.setAttribute("errorTitle", "Security Validation Failed");
        request.setAttribute("errorMessage", "Your security token (CSRF) was missing or expired. Please go back, refresh the page, and try again.");
        request.getRequestDispatcher("/WEB-INF/views/common/error.jsp").forward(request, response);
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || (accept != null && accept.contains("application/json"));
    }
}
