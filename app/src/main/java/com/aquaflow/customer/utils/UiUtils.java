package com.aquaflow.customer.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.aquaflow.customer.R;
import com.aquaflow.customer.models.OrderStatus;
import com.google.android.material.snackbar.Snackbar;

public final class UiUtils {

    private UiUtils() {
    }

    public static void showSnackbar(View anchor, String message) {
        if (anchor == null || message == null) return;
        Snackbar.make(anchor, message, Snackbar.LENGTH_SHORT)
                .setBackgroundTint(ContextCompat.getColor(anchor.getContext(), R.color.text_primary))
                .setTextColor(ContextCompat.getColor(anchor.getContext(), R.color.white))
                .show();
    }

    public static void showSnackbarWithAction(View anchor, String message, String actionLabel,
                                              View.OnClickListener listener) {
        if (anchor == null || message == null) return;
        Snackbar.make(anchor, message, Snackbar.LENGTH_LONG)
                .setBackgroundTint(ContextCompat.getColor(anchor.getContext(), R.color.text_primary))
                .setTextColor(ContextCompat.getColor(anchor.getContext(), R.color.white))
                .setActionTextColor(ContextCompat.getColor(anchor.getContext(), R.color.aqua_accent_soft))
                .setAction(actionLabel, listener)
                .show();
    }

    public static void showToast(Context context, String message) {
        if (context == null || message == null) return;
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static int resolveProductDrawable(Context context, String imageResName) {
        if (imageResName != null && !imageResName.isEmpty()) {
            int id = context.getResources().getIdentifier(
                    imageResName, "drawable", context.getPackageName());
            if (id != 0) return id;
        }
        return R.drawable.img_bottle_19l;
    }

    public static void bindProductImage(ImageView imageView, String imageResName) {
        imageView.setImageResource(resolveProductDrawable(imageView.getContext(), imageResName));
    }

    /**
     * Styles an order status pill TextView with consistent semantic colors.
     */
    public static void styleStatusBadge(TextView badge, String status) {
        Context ctx = badge.getContext();
        int bgColor;
        int fgColor;

        if (OrderStatus.CONFIRMED.equals(status)) {
            bgColor = ContextCompat.getColor(ctx, R.color.status_confirmed_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_confirmed_fg);
        } else if (OrderStatus.ASSIGNED_TO_RIDER.equals(status)) {
            bgColor = ContextCompat.getColor(ctx, R.color.status_assigned_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_assigned_fg);
        } else if (OrderStatus.ON_THE_WAY.equals(status)) {
            bgColor = ContextCompat.getColor(ctx, R.color.status_ontheway_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_ontheway_fg);
        } else if (OrderStatus.DELIVERED.equals(status)) {
            bgColor = ContextCompat.getColor(ctx, R.color.status_delivered_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_delivered_fg);
        } else if (OrderStatus.CANCELLED.equals(status)) {
            bgColor = ContextCompat.getColor(ctx, R.color.status_cancelled_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_cancelled_fg);
        } else {
            bgColor = ContextCompat.getColor(ctx, R.color.status_pending_bg);
            fgColor = ContextCompat.getColor(ctx, R.color.status_pending_fg);
        }

        badge.setText(status != null ? status : OrderStatus.PENDING);
        badge.setTextColor(fgColor);
        GradientDrawable drawable = new GradientDrawable();
        drawable.setCornerRadius(dpToPx(ctx, 20));
        drawable.setColor(bgColor);
        badge.setBackground(drawable);
    }

    public static void applyStatusTint(View view, int colorRes) {
        int color = ContextCompat.getColor(view.getContext(), colorRes);
        ViewCompat.setBackgroundTintList(view, ColorStateList.valueOf(color));
    }

    public static int dpToPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    /**
     * Ensures proper system-bar padding on Android 15/16/17 edge-to-edge devices.
     */
    public static void applySystemBarInsets(View rootView) {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });
    }

    public static void applyTopInsetOnly(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), insets.top, v.getPaddingRight(), v.getPaddingBottom());
            return windowInsets;
        });
    }
}
