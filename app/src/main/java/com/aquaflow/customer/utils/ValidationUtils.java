package com.aquaflow.customer.utils;

import android.text.TextUtils;
import android.util.Patterns;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Please enter your full name.";
        }
        if (name.trim().length() < 3) {
            return "Name must be at least 3 characters.";
        }
        return null;
    }

    public static String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Please enter your email address.";
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return "Please enter a valid email address.";
        }
        return null;
    }

    public static String validatePassword(String password) {
        if (TextUtils.isEmpty(password)) {
            return "Please enter a password.";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters.";
        }
        return null;
    }

    public static String validateConfirmPassword(String password, String confirmPassword) {
        if (TextUtils.isEmpty(confirmPassword)) {
            return "Please confirm your password.";
        }
        if (!confirmPassword.equals(password)) {
            return "Passwords do not match.";
        }
        return null;
    }

    public static String validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Please enter your contact number.";
        }
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 10 || digitsOnly.length() > 13) {
            return "Enter a valid phone number (10–13 digits).";
        }
        return null;
    }

    public static String validateAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return "Please enter your delivery address.";
        }
        if (address.trim().length() < 10) {
            return "Please enter a complete delivery address.";
        }
        return null;
    }
}
