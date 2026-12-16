package com.vehiclerental.utils;

import com.vehiclerental.exceptions.ValidationException;
import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtils {

    private static final int BCRYPT_WORK_FACTOR = 10;

    private PasswordUtils() {
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.length() < 4) {
            throw new ValidationException("Password must be at least 4 characters long.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_WORK_FACTOR));
    }

    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}