package com.aquaflow.customer.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Lightweight SHA-256 hashing helper so local demo accounts never store plain-text passwords.
 * Production authentication uses Firebase Authentication.
 */
public final class PasswordUtils {

    private static final String SALT = "AquaFlow_Local_Demo_Salt_v1::";

    private PasswordUtils() {
    }

    public static String hashPassword(String email, String plainPassword) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        String input = SALT + normalizedEmail + ":" + plainPassword;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(input.hashCode());
        }
    }

    public static boolean matches(String email, String plainPassword, String storedHash) {
        if (storedHash == null || storedHash.isEmpty()) return false;
        return hashPassword(email, plainPassword).equals(storedHash);
    }
}
