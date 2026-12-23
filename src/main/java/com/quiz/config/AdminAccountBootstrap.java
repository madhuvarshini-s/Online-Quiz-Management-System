package com.quiz.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import com.quiz.dao.UserDao;
import com.quiz.model.User;
import com.quiz.model.UserRole;
import com.quiz.service.PasswordUtil;

/**
 * Safely creates the initial ADMIN account at startup ONLY when provided via
 * environment variables or JVM system properties—no credentials are hardcoded.
 *
 * Environment variables:
 *   QUIZ_ADMIN_NAME     (optional, defaults to "System Administrator")
 *   QUIZ_ADMIN_EMAIL    (required to bootstrap)
 *   QUIZ_ADMIN_PASSWORD (required to bootstrap, min 8 characters)
 */
@Component
public class AdminAccountBootstrap implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger log = LoggerFactory.getLogger(AdminAccountBootstrap.class);

    private final UserDao userDao;

    public AdminAccountBootstrap(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // Run only once for the root context, never for child web contexts
        if (event.getApplicationContext().getParent() != null) {
            return;
        }

        String email = firstNonBlank(System.getenv("QUIZ_ADMIN_EMAIL"), System.getProperty("quiz.admin.email"));
        String password = firstNonBlank(System.getenv("QUIZ_ADMIN_PASSWORD"), System.getProperty("quiz.admin.password"));
        String name = firstNonBlank(System.getenv("QUIZ_ADMIN_NAME"), System.getProperty("quiz.admin.name"), "System Administrator");

        if (email == null || password == null) {
            return;
        }
        if (password.length() < 8) {
            log.warn("Skipping initial admin bootstrap: QUIZ_ADMIN_PASSWORD must be at least 8 characters.");
            return;
        }

        try {
            String normalizedEmail = email.trim().toLowerCase();
            if (userDao.findByEmail(normalizedEmail).isPresent()) {
                log.info("Admin bootstrap account already exists for email: {}", normalizedEmail);
                return;
            }

            User admin = new User();
            admin.setName(name.trim());
            admin.setEmail(normalizedEmail);
            admin.setPassword(PasswordUtil.hash(password));
            admin.setRole(UserRole.ADMIN);
            userDao.create(admin);
            log.info("Initial ADMIN account created successfully for email: {}", normalizedEmail);
        } catch (Exception ex) {
            log.warn("Admin bootstrap could not run (database may not be initialized yet): {}", ex.getMessage());
        }
    }

    private String firstNonBlank(String... candidates) {
        for (String value : candidates) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
}
