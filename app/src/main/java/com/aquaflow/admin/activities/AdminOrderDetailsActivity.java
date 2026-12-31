package com.aquaflow.admin.activities;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.admin.models.Rider;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.customer.R;
import com.aquaflow.customer.adapters.OrderItemAdapter;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

/**
 * Complete Order Details and Fulfillment Control screen for Admins:
 * Confirm pending orders, reject/cancel with reason, and assign available delivery riders
 * directly on the existing order record (no duplicate orders ever created).
 */
public class AdminOrderDetailsActivity extends AppCompatActivity {

    private AdminRepositoryProvider adminProvider;
    private Order order;
    private View rootView;
    private MaterialButton btnConfirm, btnReject, btnAssignRider;
    private TextView tvActionHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_details);
        rootView = findViewById(R.id.adminOrderDetailsRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.adminOrderToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        btnConfirm = findViewById(R.id.btnAdminConfirmOrder);
        btnReject = findViewById(R.id.btnAdminRejectOrder);
        btnAssignRider = findViewById(R.id.btnAdminAssignRider);
        tvActionHint = findViewById(R.id.tvAdminActionHint);

        btnConfirm.setOnClickListener(v -> confirmPendingOrder());
        btnReject.setOnClickListener(v -> promptRejectOrder());
        btnAssignRider.setOnClickListener(v -> openRiderSelectionDialog());

        String orderId = getIntent().getStringExtra(Constants.EXTRA_ORDER_ID);
        if (orderId == null || orderId.isEmpty()) {
            UiUtils.showToast(this, "Order not found.");
            finish();
            return;
        }
        loadOrder(orderId);
    }

    private void loadOrder(String orderId) {
        adminProvider.getOrderRepository().getOrderById(orderId, new DataCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                order = result;
                bindOrder(result);
            }

            @Override
            public void onError(String message) {
                UiUtils.showToast(AdminOrderDetailsActivity.this, message);
                finish();
            }
        });
    }

    private void bindOrder(Order o) {
        ((TextView) findViewById(R.id.tvAdminDetailOrderId)).setText(o.getOrderId());
        ((TextView) findViewById(R.id.tvAdminDetailDate)).setText(
                "Placed on " + FormatUtils.formatDateTime(o.getCreatedAt()));
        UiUtils.styleStatusBadge(findViewById(R.id.tvAdminDetailStatus), o.getOrderStatus());

        bindAdminActions(o);
        renderProgressSteps(o);

        TextView tvRiderName = findViewById(R.id.tvAdminDetailRiderName);
        TextView tvRiderPhone = findViewById(R.id.tvAdminDetailRiderPhone);
        if (o.getAssignedRiderName() != null && !o.getAssignedRiderName().isEmpty()) {
            tvRiderName.setText(o.getAssignedRiderName());
            String phone = o.getAssignedRiderPhone() != null ? o.getAssignedRiderPhone() : "";
            String assignedAt = o.getAssignedAt() > 0 ? " • Assigned " + FormatUtils.formatDateTime(o.getAssignedAt()) : "";
            tvRiderPhone.setText(phone + assignedAt);
        } else if (OrderStatus.CANCELLED.equals(o.getOrderStatus())) {
            tvRiderName.setText("No rider assigned");
            tvRiderPhone.setText("Order was cancelled before dispatch.");
        } else {
            tvRiderName.setText("Unassigned");
            tvRiderPhone.setText("Confirm order and assign an available delivery rider.");
        }

        RecyclerView rv = findViewById(R.id.rvAdminDetailItems);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderItemAdapter adapter = new OrderItemAdapter();
        adapter.setItems(o.getItems());
        rv.setAdapter(adapter);

        ((TextView) findViewById(R.id.tvAdminDetailRecipient)).setText(o.getCustomerName());
        ((TextView) findViewById(R.id.tvAdminDetailPhone)).setText(o.getCustomerPhone());
        ((TextView) findViewById(R.id.tvAdminDetailAddress)).setText(o.getDeliveryAddress());
        ((TextView) findViewById(R.id.tvAdminDetailSlot)).setText("Delivery Slot: " + o.getDeliverySlot());

        TextView tvNotes = findViewById(R.id.tvAdminDetailNotes);
        if (o.getDeliveryNotes() != null && !o.getDeliveryNotes().trim().isEmpty()) {
            tvNotes.setVisibility(View.VISIBLE);
            tvNotes.setText("Notes: " + o.getDeliveryNotes());
        } else {
            tvNotes.setVisibility(View.GONE);
        }

        ((TextView) findViewById(R.id.tvAdminDetailPayMethod)).setText(o.getPaymentMethod());
        ((TextView) findViewById(R.id.tvAdminDetailPayStatus)).setText(o.getPaymentStatus());
        ((TextView) findViewById(R.id.tvAdminDetailSubtotal)).setText(FormatUtils.formatPkr(o.getSubtotalPkr()));
        TextView tvDeliv = findViewById(R.id.tvAdminDetailDeliveryFee);
        tvDeliv.setText(o.getDeliveryFeePkr() == 0
                ? getString(R.string.free_label)
                : FormatUtils.formatPkr(o.getDeliveryFeePkr()));
        ((TextView) findViewById(R.id.tvAdminDetailGrandTotal)).setText(FormatUtils.formatPkr(o.getTotalAmountPkr()));
    }

    private void bindAdminActions(Order o) {
        String status = o.getOrderStatus();
        btnConfirm.setVisibility(View.GONE);
        btnAssignRider.setVisibility(View.GONE);
        btnReject.setVisibility(View.GONE);

        if (OrderStatus.PENDING.equals(status)) {
            tvActionHint.setText("This order is awaiting admin verification. Confirm to prepare for rider assignment, or reject if unserviceable.");
            btnConfirm.setVisibility(View.VISIBLE);
            btnReject.setVisibility(View.VISIBLE);
        } else if (OrderStatus.CONFIRMED.equals(status)) {
            tvActionHint.setText("Order confirmed. Assign an available delivery rider to dispatch this order.");
            btnAssignRider.setText(R.string.admin_assign_rider);
            btnAssignRider.setVisibility(View.VISIBLE);
            btnReject.setVisibility(View.VISIBLE);
        } else if (OrderStatus.ASSIGNED_TO_RIDER.equals(status)) {
            tvActionHint.setText("Rider assigned (" + o.getAssignedRiderName() + "). You can reassign another available rider before dispatch if needed.");
            btnAssignRider.setText(R.string.admin_reassign_rider);
            btnAssignRider.setVisibility(View.VISIBLE);
        } else if (OrderStatus.ON_THE_WAY.equals(status)) {
            tvActionHint.setText("Delivery rider " + o.getAssignedRiderName() + " is currently on the way to the customer.");
        } else if (OrderStatus.DELIVERED.equals(status)) {
            tvActionHint.setText("Order delivered successfully on " + FormatUtils.formatDateTime(o.getDeliveredAt()) + ".");
        } else {
            tvActionHint.setText("This order is closed (Cancelled).");
        }
    }

    private void renderProgressSteps(Order o) {
        TextView tvCancelled = findViewById(R.id.tvAdminCancelledBanner);
        LinearLayout progressContainer = findViewById(R.id.adminProgressContainer);
        LinearProgressIndicator progressBar = findViewById(R.id.adminOrderProgressBar);
        LinearLayout stepList = findViewById(R.id.adminStepListContainer);

        if (OrderStatus.CANCELLED.equals(o.getOrderStatus())) {
            tvCancelled.setVisibility(View.VISIBLE);
            String reason = o.getCancellationReason() != null && !o.getCancellationReason().isEmpty()
                    ? "\nReason: " + o.getCancellationReason() : "";
            tvCancelled.setText("This order was cancelled." + reason);
            progressContainer.setVisibility(View.GONE);
            return;
        }

        tvCancelled.setVisibility(View.GONE);
        progressContainer.setVisibility(View.VISIBLE);

        int currentStep = OrderStatus.getStepIndex(o.getOrderStatus());
        int totalSteps = OrderStatus.PROGRESS_STEPS.size();
        int percent = Math.round(((currentStep + 1f) / totalSteps) * 100f);
        progressBar.setProgressCompat(percent, true);

        stepList.removeAllViews();
        for (int i = 0; i < totalSteps; i++) {
            String stepLabel = OrderStatus.PROGRESS_STEPS.get(i);
            boolean reached = i <= currentStep;
            boolean isCurrent = i == currentStep;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, UiUtils.dpToPx(this, 6), 0, UiUtils.dpToPx(this, 6));

            ImageView icon = new ImageView(this);
            int size = UiUtils.dpToPx(this, 20);
            icon.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            icon.setImageResource(R.drawable.ic_check_circle);
            icon.setColorFilter(ContextCompat.getColor(this,
                    reached ? R.color.aqua_primary : R.color.aqua_outline_strong));

            TextView label = new TextView(this);
            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            textLp.setMarginStart(UiUtils.dpToPx(this, 10));
            label.setLayoutParams(textLp);
            label.setText(stepLabel);
            label.setTextSize(13f);
            label.setTextColor(ContextCompat.getColor(this,
                    reached ? R.color.text_primary : R.color.text_muted));
            label.setTypeface(null, isCurrent ? Typeface.BOLD : Typeface.NORMAL);

            TextView stateTag = new TextView(this);
            stateTag.setTextSize(11f);
            if (isCurrent) {
                stateTag.setText("Current");
                stateTag.setTextColor(ContextCompat.getColor(this, R.color.aqua_primary));
                stateTag.setTypeface(null, Typeface.BOLD);
            } else if (reached) {
                stateTag.setText("Done");
                stateTag.setTextColor(ContextCompat.getColor(this, R.color.status_delivered_fg));
            } else {
                stateTag.setText("Upcoming");
                stateTag.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            }

            row.addView(icon);
            row.addView(label);
            row.addView(stateTag);
            stepList.addView(row);
        }
    }

    private void confirmPendingOrder() {
        if (order == null) return;
        String adminId = adminProvider.getAuthRepository().getCurrentAdminId();
        adminProvider.getOrderRepository().confirmOrder(order.getOrderId(), adminId, new DataCallback<Order>() {
            @Override
            public void onSuccess(Order updated) {
                order = updated;
                bindOrder(updated);
                UiUtils.showSnackbar(rootView, "Order confirmed. You can now assign a delivery rider.");
            }

            @Override
            public void onError(String message) {
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void promptRejectOrder() {
        if (order == null) return;
        final EditText input = new EditText(this);
        input.setHint("Reason (e.g., Out of delivery zone / Stock unavailable)");
        int pad = UiUtils.dpToPx(this, 16);
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setPadding(pad, UiUtils.dpToPx(this, 8), pad, 0);
        wrapper.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        new MaterialAlertDialogBuilder(this)
                .setTitle("Reject Order " + order.getOrderId() + "?")
                .setMessage("The customer will immediately see the Cancelled status and reason.")
                .setView(wrapper)
                .setNegativeButton("Keep Order", null)
                .setPositiveButton("Reject Order", (dialog, which) -> {
                    String reason = input.getText() != null ? input.getText().toString().trim() : "";
                    if (reason.isEmpty()) reason = "Rejected by AquaFlow Admin";
                    String adminId = adminProvider.getAuthRepository().getCurrentAdminId();
                    adminProvider.getOrderRepository().rejectOrder(
                            order.getOrderId(), adminId, reason, new DataCallback<Order>() {
                                @Override
                                public void onSuccess(Order updated) {
                                    order = updated;
                                    bindOrder(updated);
                                    UiUtils.showSnackbar(rootView, "Order rejected and updated.");
                                }

                                @Override
                                public void onError(String message) {
                                    UiUtils.showSnackbar(rootView, message);
                                }
                            });
                })
                .show();
    }

    private void openRiderSelectionDialog() {
        if (order == null) return;
        adminProvider.getRiderRepository().getAllRiders(new DataCallback<List<Rider>>() {
            @Override
            public void onSuccess(List<Rider> allRiders) {
                if (allRiders == null || allRiders.isEmpty()) {
                    UiUtils.showSnackbar(rootView, "No registered delivery riders found.");
                    return;
                }
                List<Rider> selectable = new java.util.ArrayList<>();
                for (Rider r : allRiders) {
                    if (r.isAvailableForAssignment()) {
                        selectable.add(r);
                    }
                }
                if (selectable.isEmpty()) {
                    UiUtils.showSnackbar(rootView, "No Available riders right now. Mark a rider Available in Riders.");
                    return;
                }

                String[] labels = new String[selectable.size()];
                for (int i = 0; i < selectable.size(); i++) {
                    Rider r = selectable.get(i);
                    labels[i] = r.getFullName() + "\n" + r.getZone() + " • " + r.getVehicleSummary();
                }

                new MaterialAlertDialogBuilder(AdminOrderDetailsActivity.this)
                        .setTitle("Select Delivery Rider")
                        .setItems(labels, (dialog, which) -> {
                            Rider chosen = selectable.get(which);
                            String adminId = adminProvider.getAuthRepository().getCurrentAdminId();
                            adminProvider.getOrderRepository().assignRider(
                                    order.getOrderId(), chosen, adminId, new DataCallback<Order>() {
                                        @Override
                                        public void onSuccess(Order updated) {
                                            order = updated;
                                            bindOrder(updated);
                                            UiUtils.showSnackbar(rootView,
                                                    "Rider " + chosen.getFullName() + " assigned to order.");
                                        }

                                        @Override
                                        public void onError(String message) {
                                            UiUtils.showSnackbar(rootView, message);
                                        }
                                    });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }

            @Override
            public void onError(String message) {
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }
}
