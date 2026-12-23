package com.quiz.exception;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Centralized exception handler returning clean error pages for browser requests
 * and structured JSON error responses for AJAX calls.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ NoHandlerFoundException.class, NoResourceFoundException.class, ResourceNotFoundException.class })
    public Object handleNotFound(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        String message = ex instanceof ResourceNotFoundException
                ? ex.getMessage()
                : "The page you requested could not be found.";
        return buildResponse(HttpStatus.NOT_FOUND, "Page Not Found", message, request, response);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public Object handleUnauthorized(UnauthorizedException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Authentication Required", ex.getMessage(), request, response);
    }

    @ExceptionHandler(ForbiddenException.class)
    public Object handleForbidden(ForbiddenException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildResponse(HttpStatus.FORBIDDEN, "Access Denied", ex.getMessage(), request, response);
    }

    @ExceptionHandler(ValidationException.class)
    public Object handleValidation(ValidationException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid Request", ex.getMessage(), request, response);
    }

    @ExceptionHandler(Exception.class)
    public Object handleUnexpected(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        log.error("Unhandled error on {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage(), ex);
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected Error",
                "Something went wrong while processing your request. Please try again.",
                request,
                response
        );
    }

    private Object buildResponse(HttpStatus status, String title, String message,
                                 HttpServletRequest request, HttpServletResponse response) {
        if (isAjaxRequest(request)) {
            return ResponseEntity.status(status).body(Map.of(
                    "error", title,
                    "message", message,
                    "status", status.value()
            ));
        }

        response.setStatus(status.value());
        ModelAndView mav = new ModelAndView("common/error");
        mav.addObject("statusCode", status.value());
        mav.addObject("errorTitle", title);
        mav.addObject("errorMessage", message);
        return mav;
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || (accept != null && accept.contains("application/json"));
    }
}
