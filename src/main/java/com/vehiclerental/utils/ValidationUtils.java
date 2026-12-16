package com.vehiclerental.utils;

import com.vehiclerental.exceptions.ValidationException;

import java.time.LocalDate;
import java.util.regex.Pattern;

public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^[+0-9\\-\\s()]{7,22}$");

    private ValidationUtils() {
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static double requirePositive(double value, String fieldName) {
        if (Double.isNaN(value) || value <= 0.0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
        return value;
    }

    public static int requirePositiveInt(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
        return value;
    }

    public static double requireNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || value < 0.0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
        return value;
    }

    public static int requireNonNegativeInt(int value, String fieldName) {
        if (value < 0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
        return value;
    }

    public static String requireValidEmail(String email) {
        String clean = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("Invalid email format: " + clean);
        }
        return clean.toLowerCase();
    }

    public static String requireValidPhone(String phone) {
        String clean = requireNonBlank(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(clean).matches()) {
            throw new ValidationException("Invalid phone number format: " + clean);
        }
        return clean;
    }

    public static int requireValidYear(int year) {
        if (year < 1990 || year > 2027) {
            throw new ValidationException("Manufacturing year must be between 1990 and 2027.");
        }
        return year;
    }

    public static void requireValidDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new ValidationException("Start date and end date are required.");
        }
        if (endDate.isBefore(startDate)) {
            throw new ValidationException("Due/End date cannot be earlier than start date.");
        }
    }

    public static int requireRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be between 1 and 5 stars.");
        }
        return rating;
    }
}