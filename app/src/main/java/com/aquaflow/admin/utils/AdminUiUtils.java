package com.aquaflow.admin.utils;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.aquaflow.admin.models.Rider;
import com.aquaflow.customer.R;
import com.aquaflow.customer.utils.UiUtils;

/**
 * Admin-specific UI styling helpers maintaining exact consistency with AquaFlow Customer UI.
 */
public final class AdminUiUtils {

    private AdminUiUtils() {
    }

    public static void styleRiderStatusBadge(TextView badge, String availabilityStatus) {
        Context ctx = badge.getContext();
        int bgColor;
        int fgColor;

        if (Rider.STATUS_AVAILABLE.equals(availabilityStatus)) {
            bgColor = ContextCompat.getColor(ctx, R.color.status_delivered_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_delivered_fg);
        } else if (Rider.STATUS_ON_DELIVERY.equals(availabilityStatus)) {
            bgColor = ContextCompat.getColor(ctx, R.color.status_ontheway_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_ontheway_fg);
        } else {
            bgColor = ContextCompat.getColor(ctx, R.color.status_cancelled_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_cancelled_fg);
        }

        applyPill(badge, availabilityStatus != null ? availabilityStatus : Rider.STATUS_AVAILABLE, bgColor, fgColor);
    }

    public static void styleAvailabilityBadge(TextView badge, boolean available) {
        Context ctx = badge.getContext();
        int bgColor = ContextCompat.getColor(ctx,
                available ? R.color.status_delivered_bg : R.color.status_cancelled_bg);
        int fgColor = ContextCompat.getColor(ctx,
                available ? R.color.status_delivered_fg : R.color.status_cancelled_fg);
        applyPill(badge, available ? "Available" : "Unavailable", bgColor, fgColor);
    }

    public static void applyPill(TextView badge, String text, int bgColor, int fgColor) {
        badge.setText(text);
        badge.setTextColor(fgColor);
        GradientDrawable drawable = new GradientDrawable();
        drawable.setCornerRadius(UiUtils.dpToPx(badge.getContext(), 20));
        drawable.setColor(bgColor);
        badge.setBackground(drawable);
    }
}
