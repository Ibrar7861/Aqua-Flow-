package com.aquaflow.customer.utils;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public final class FormatUtils {

    private static final Random RANDOM = new Random();

    private FormatUtils() {
    }

    public static String formatPkr(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMaximumFractionDigits(0);
        return Constants.CURRENCY + " " + nf.format(Math.round(amount));
    }

    public static String formatDateTime(long timestampMillis) {
        if (timestampMillis <= 0) return "—";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US);
        return sdf.format(new Date(timestampMillis));
    }

    public static String formatShortDate(long timestampMillis) {
        if (timestampMillis <= 0) return "—";
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.US);
        return sdf.format(new Date(timestampMillis));
    }

    /**
     * Generates a human-friendly unique Order ID such as AQF-20261230-4821.
     */
    public static String generateOrderId() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.US);
        String datePart = sdf.format(new Date());
        int randomPart = 1000 + RANDOM.nextInt(9000);
        return "AQF-" + datePart + "-" + randomPart;
    }

    public static String getFirstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "Customer";
        String trimmed = fullName.trim();
        int spaceIdx = trimmed.indexOf(' ');
        return spaceIdx > 0 ? trimmed.substring(0, spaceIdx) : trimmed;
    }

    public static String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "AF";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.US);
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase(Locale.US);
    }

    public static String getGreeting() {
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }
}
