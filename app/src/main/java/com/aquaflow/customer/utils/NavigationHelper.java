package com.aquaflow.customer.utils;

import android.app.Activity;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import com.aquaflow.customer.R;
import com.aquaflow.customer.activities.CartActivity;
import com.aquaflow.customer.activities.HomeActivity;
import com.aquaflow.customer.activities.MyOrdersActivity;
import com.aquaflow.customer.activities.ProductsActivity;
import com.aquaflow.customer.activities.ProfileActivity;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Shared BottomNavigationView wiring across all 5 top-level Customer screens.
 */
public final class NavigationHelper {

    private NavigationHelper() {
    }

    public static void setupBottomNav(Activity activity, BottomNavigationView bottomNav, int selectedItemId) {
        if (bottomNav == null) return;

        bottomNav.setSelectedItemId(selectedItemId);
        updateCartBadge(activity, bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItemId) {
                return true;
            }

            Intent intent = null;
            if (id == R.id.nav_home) {
                intent = new Intent(activity, HomeActivity.class);
            } else if (id == R.id.nav_products) {
                intent = new Intent(activity, ProductsActivity.class);
            } else if (id == R.id.nav_cart) {
                intent = new Intent(activity, CartActivity.class);
            } else if (id == R.id.nav_orders) {
                intent = new Intent(activity, MyOrdersActivity.class);
            } else if (id == R.id.nav_profile) {
                intent = new Intent(activity, ProfileActivity.class);
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    public static void updateCartBadge(Activity activity, BottomNavigationView bottomNav) {
        if (bottomNav == null) return;
        RepositoryProvider provider = RepositoryProvider.getInstance(activity);
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        int count = 0;
        if (customerId != null && !customerId.isEmpty()) {
            count = provider.getCartRepository().getTotalItemCount(customerId);
        }

        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_cart);
        badge.setBackgroundColor(ContextCompat.getColor(activity, R.color.aqua_accent));
        badge.setBadgeTextColor(ContextCompat.getColor(activity, R.color.white));
        if (count > 0) {
            badge.setVisible(true);
            badge.setNumber(count);
        } else {
            badge.setVisible(false);
            badge.clearNumber();
        }
    }
}
