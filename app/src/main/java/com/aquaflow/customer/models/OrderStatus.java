package com.aquaflow.customer.models;

import java.util.Arrays;
import java.util.List;

/**
 * Centralized order status constants and workflow helpers.
 * Shared contract for Customer, future Admin, and future Delivery Rider modules.
 */
public final class OrderStatus {

    public static final String PENDING = "Pending";
    public static final String CONFIRMED = "Confirmed";
    public static final String ASSIGNED_TO_RIDER = "Assigned to Rider";
    public static final String ON_THE_WAY = "On the Way";
    public static final String DELIVERED = "Delivered";
    public static final String CANCELLED = "Cancelled";

    public static final List<String> PROGRESS_STEPS = Arrays.asList(
            PENDING,
            CONFIRMED,
            ASSIGNED_TO_RIDER,
            ON_THE_WAY,
            DELIVERED
    );

    private OrderStatus() {
    }

    public static boolean isActive(String status) {
        return PENDING.equals(status)
                || CONFIRMED.equals(status)
                || ASSIGNED_TO_RIDER.equals(status)
                || ON_THE_WAY.equals(status);
    }

    public static boolean isCancellable(String status) {
        return PENDING.equals(status);
    }

    /**
     * Returns 0..4 step index for active/delivered statuses, or -1 if Cancelled.
     */
    public static int getStepIndex(String status) {
        if (CANCELLED.equals(status)) {
            return -1;
        }
        int idx = PROGRESS_STEPS.indexOf(status);
        return Math.max(idx, 0);
    }
}
