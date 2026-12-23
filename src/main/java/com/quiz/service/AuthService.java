package com.quiz.service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.quiz.dao.UserDao;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.exception.ValidationException;
import com.quiz.model.User;
import com.quiz.model.UserRole;

@Service
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User registerStudent(String name, String email, String password, String confirmPassword) {
        String cleanName = name != null ? name.trim() : "";
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";

        if (cleanName.length() < 2 || cleanName.length() > 100) {
            throw new ValidationException("Full name must be between 2 and 100 characters.");
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches() || cleanEmail.length() > 150) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
        if (password.length() > 72) {
            throw new ValidationException("Password cannot exceed 72 characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new ValidationException("Password and confirm password do not match.");
        }
        if (userDao.existsByEmail(cleanEmail)) {
            throw new ValidationException("An account with this email already exists.");
        }

        User user = new User();
        user.setName(cleanName);
        user.setEmail(cleanEmail);
        user.setPassword(PasswordUtil.hash(password));
        user.setRole(UserRole.STUDENT);

        Long id = userDao.create(user);
        user.setUserId(id);
        user.setPassword(null);
        return user;
    }

    /**
     * Authenticates a user for the expected role and returns a sanitized User (password cleared).
     */
    public Optional<User> authenticate(String email, String password, UserRole expectedRole) {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }
        String cleanEmail = email.trim().toLowerCase();
        Optional<User> userOpt = userDao.findByEmail(cleanEmail);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        User user = userOpt.get();
        if (user.getRole() != expectedRole) {
            return Optional.empty();
        }
        if (!PasswordUtil.matches(password, user.getPassword())) {
            return Optional.empty();
        }
        user.setPassword(null);
        return Optional.of(user);
    }

    public List<User> getAllStudents() {
        return userDao.findAllStudents();
    }

    public User getStudentById(Long studentId) {
        User user = userDao.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
        if (user.getRole() != UserRole.STUDENT) {
            throw new ResourceNotFoundException("Student not found.");
        }
        user.setPassword(null);
        return user;
    }

    public int countStudents() {
        return userDao.countStudents();
    }
}
