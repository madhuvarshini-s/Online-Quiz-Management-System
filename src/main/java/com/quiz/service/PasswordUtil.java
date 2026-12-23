package com.quiz.service;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Password hashing utility backed by BCrypt (adaptive work factor 12).
 * Plain-text passwords are never stored in MySQL.
 */
public final class PasswordUtil {

    private static final int WORK_FACTOR = 12;

    private PasswordUtil() {
    }

    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    public static boolean matches(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null || hashedPassword.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Optional CLI helper to generate a BCrypt hash for manual SQL admin setup.
     * Usage: java -cp ... com.quiz.service.PasswordUtil <password>
     */
    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.err.println("Usage: PasswordUtil <plain-password>");
            System.exit(1);
        }
        System.out.println(hash(args[0]));
    }
}
