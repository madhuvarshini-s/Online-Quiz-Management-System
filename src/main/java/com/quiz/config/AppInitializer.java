package com.quiz.config;

import java.util.EnumSet;

import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import com.quiz.filter.AuthFilter;
import com.quiz.filter.CsrfFilter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterRegistration;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRegistration;
import jakarta.servlet.SessionCookieConfig;

/**
 * Replaces web.xml in Spring MVC 6 / Jakarta Servlet 6.0 applications.
 * Tomcat 10.1 discovers this class automatically on startup and registers
 * DispatcherServlet, Spring contexts, security filters, and session settings.
 */
public class AppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { RootConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] { WebMvcConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        registration.setInitParameter("throwExceptionIfNoHandlerFound", "true");
    }

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        super.onStartup(servletContext);

        // Configure 30-minute session timeout and hardened session cookie
        servletContext.setSessionTimeout(30);
        SessionCookieConfig cookieConfig = servletContext.getSessionCookieConfig();
        cookieConfig.setHttpOnly(true);
        cookieConfig.setName("QUIZ_SESSION");

        EnumSet<DispatcherType> dispatchTypes = EnumSet.of(DispatcherType.REQUEST);

        // 1. Force UTF-8 encoding before reading any request parameters
        CharacterEncodingFilter encodingFilter = new CharacterEncodingFilter();
        encodingFilter.setEncoding("UTF-8");
        encodingFilter.setForceEncoding(true);
        FilterRegistration.Dynamic encodingReg = servletContext.addFilter("characterEncodingFilter", encodingFilter);
        encodingReg.addMappingForUrlPatterns(dispatchTypes, false, "/*");

        // 2. Enforce authentication and role-based access control
        FilterRegistration.Dynamic authReg = servletContext.addFilter("authFilter", new AuthFilter());
        authReg.addMappingForUrlPatterns(dispatchTypes, false, "/*");

        // 3. Issue and validate CSRF tokens for all state-changing requests
        FilterRegistration.Dynamic csrfReg = servletContext.addFilter("csrfFilter", new CsrfFilter());
        csrfReg.addMappingForUrlPatterns(dispatchTypes, false, "/*");
    }
}
