package com.aquaflow.admin.utils;

import android.app.Activity;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import com.aquaflow.admin.activities.AdminDashboardActivity;
import com.aquaflow.admin.activities.AdminOrdersActivity;
import com.aquaflow.admin.activities.AdminProductsActivity;
import com.aquaflow.admin.activities.AdminReportsActivity;
import com.aquaflow.admin.activities.AdminRidersActivity;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

/**
 * Shared BottomNavigationView wiring across the 5 top-level Admin screens.
 * Displays a live badge count for Pending orders awaiting Admin confirmation.
 */
public final class AdminNavigationHelper {

    private AdminNavigationHelper() {
    }

    public static void setupBottomNav(Activity activity, BottomNavigationView bottomNav, int selectedItemId) {
        if (bottomNav == null) return;

        bottomNav.setSelectedItemId(selectedItemId);
        updatePendingOrdersBadge(activity, bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItemId) {
                return true;
            }

            Intent intent = null;
            if (id == R.id.nav_admin_dashboard) {
                intent = new Intent(activity, AdminDashboardActivity.class);
            } else if (id == R.id.nav_admin_orders) {
                intent = new Intent(activity, AdminOrdersActivity.class);
            } else if (id == R.id.nav_admin_products) {
                intent = new Intent(activity, AdminProductsActivity.class);
            } else if (id == R.id.nav_admin_riders) {
                intent = new Intent(activity, AdminRidersActivity.class);
            } else if (id == R.id.nav_admin_reports) {
                intent = new Intent(activity, AdminReportsActivity.class);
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

    public static void updatePendingOrdersBadge(Activity activity, BottomNavigationView bottomNav) {
        if (bottomNav == null) return;
        AdminRepositoryProvider.getInstance(activity).getOrderRepository()
                .getAllOrders(new DataCallback<List<Order>>() {
                    @Override
                    public void onSuccess(List<Order> result) {
                        int pending = 0;
                        if (result != null) {
                            for (Order o : result) {
                                if (OrderStatus.PENDING.equals(o.getOrderStatus())) {
                                    pending++;
                                }
                            }
                        }
                        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_admin_orders);
                        badge.setBackgroundColor(ContextCompat.getColor(activity, R.color.status_pending_fg));
                        badge.setBadgeTextColor(ContextCompat.getColor(activity, R.color.white));
                        if (pending > 0) {
                            badge.setVisible(true);
                            badge.setNumber(pending);
                        } else {
                            badge.setVisible(false);
                            badge.clearNumber();
                        }
                    }

                    @Override
                    public void onError(String message) {
                    }
                });
    }
}
