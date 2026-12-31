package com.aquaflow.customer.activities;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.adapters.OrderItemAdapter;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

public class OrderDetailsActivity extends AppCompatActivity {

    private RepositoryProvider provider;
    private Order order;
    private View rootView;
    private MaterialButton btnCancelOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);
        rootView = findViewById(R.id.orderDetailsRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        btnCancelOrder = findViewById(R.id.btnCancelOrder);
        btnCancelOrder.setOnClickListener(v -> confirmCancelOrder());
        findViewById(R.id.btnReorder).setOnClickListener(v -> reorderItems());

        String orderId = getIntent().getStringExtra(Constants.EXTRA_ORDER_ID);
        if (orderId == null) {
            UiUtils.showToast(this, "Order not found.");
            finish();
            return;
        }

        loadOrder(orderId);
    }

    private void loadOrder(String orderId) {
        provider.getOrderRepository().getOrderById(orderId, new DataCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                order = result;
                bindOrder(result);
            }

            @Override
            public void onError(String message) {
                UiUtils.showToast(OrderDetailsActivity.this, message);
                finish();
            }
        });
    }

    private void bindOrder(Order o) {
        ((TextView) findViewById(R.id.tvDetailOrderId)).setText(o.getOrderId());
        ((TextView) findViewById(R.id.tvDetailOrderDate)).setText(
                "Placed on " + FormatUtils.formatDateTime(o.getCreatedAt()));
        UiUtils.styleStatusBadge(findViewById(R.id.tvDetailOrderStatus), o.getOrderStatus());

        // Progress Indicator
        renderProgressSteps(o);

        // Rider Info (Future Admin/Rider integration)
        TextView tvRiderName = findViewById(R.id.tvRiderName);
        TextView tvRiderPhone = findViewById(R.id.tvRiderPhone);
        if (o.getAssignedRiderName() != null && !o.getAssignedRiderName().isEmpty()) {
            tvRiderName.setText(o.getAssignedRiderName());
            tvRiderPhone.setText(o.getAssignedRiderPhone() != null && !o.getAssignedRiderPhone().isEmpty()
                    ? "Contact: " + o.getAssignedRiderPhone()
                    : "Rider assigned");
        } else if (OrderStatus.CANCELLED.equals(o.getOrderStatus())) {
            tvRiderName.setText("No rider assigned");
            tvRiderPhone.setText("This order was cancelled before dispatch.");
        } else {
            tvRiderName.setText("Awaiting rider assignment");
            tvRiderPhone.setText("AquaFlow Admin will assign a delivery rider shortly.");
        }

        // Items
        RecyclerView rv = findViewById(R.id.rvDetailItems);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderItemAdapter adapter = new OrderItemAdapter();
        adapter.setItems(o.getItems());
        rv.setAdapter(adapter);

        // Delivery details
        ((TextView) findViewById(R.id.tvDetailRecipient)).setText(o.getCustomerName());
        ((TextView) findViewById(R.id.tvDetailPhone)).setText(o.getCustomerPhone());
        ((TextView) findViewById(R.id.tvDetailAddress)).setText(o.getDeliveryAddress());
        ((TextView) findViewById(R.id.tvDetailSlot)).setText("Delivery Slot: " + o.getDeliverySlot());

        TextView tvNotes = findViewById(R.id.tvDetailNotes);
        if (o.getDeliveryNotes() != null && !o.getDeliveryNotes().trim().isEmpty()) {
            tvNotes.setVisibility(View.VISIBLE);
            tvNotes.setText("Notes: " + o.getDeliveryNotes());
        } else {
            tvNotes.setVisibility(View.GONE);
        }

        // Payment summary
        ((TextView) findViewById(R.id.tvDetailPayMethod)).setText(o.getPaymentMethod());
        ((TextView) findViewById(R.id.tvDetailPayStatus)).setText(o.getPaymentStatus());
        ((TextView) findViewById(R.id.tvDetailSubtotal)).setText(FormatUtils.formatPkr(o.getSubtotalPkr()));
        TextView tvDeliv = findViewById(R.id.tvDetailDeliveryFee);
        tvDeliv.setText(o.getDeliveryFeePkr() == 0
                ? getString(R.string.free_label)
                : FormatUtils.formatPkr(o.getDeliveryFeePkr()));
        ((TextView) findViewById(R.id.tvDetailGrandTotal)).setText(FormatUtils.formatPkr(o.getTotalAmountPkr()));

        // Cancel button ONLY visible while Pending
        btnCancelOrder.setVisibility(OrderStatus.isCancellable(o.getOrderStatus()) ? View.VISIBLE : View.GONE);
    }

    private void renderProgressSteps(Order o) {
        TextView tvCancelled = findViewById(R.id.tvCancelledBanner);
        LinearLayout progressContainer = findViewById(R.id.progressStepsContainer);
        LinearProgressIndicator progressBar = findViewById(R.id.orderProgressBar);
        LinearLayout stepList = findViewById(R.id.stepListContainer);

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
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            icon.setLayoutParams(lp);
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

    private void confirmCancelOrder() {
        if (order == null || !OrderStatus.isCancellable(order.getOrderStatus())) return;

        new MaterialAlertDialogBuilder(this)
                .setTitle("Cancel Order?")
                .setMessage("Are you sure you want to cancel order " + order.getOrderId() + "?")
                .setNegativeButton("Keep Order", null)
                .setPositiveButton("Cancel Order", (dialog, which) -> {
                    String customerId = provider.getAuthRepository().getCurrentCustomerId();
                    provider.getOrderRepository().cancelOrder(
                            order.getOrderId(),
                            customerId,
                            "Cancelled by customer before confirmation",
                            new DataCallback<Order>() {
                                @Override
                                public void onSuccess(Order updated) {
                                    order = updated;
                                    bindOrder(updated);
                                    UiUtils.showSnackbar(rootView, "Order cancelled successfully.");
                                }

                                @Override
                                public void onError(String message) {
                                    UiUtils.showSnackbar(rootView, message);
                                }
                            });
                })
                .show();
    }

    private void reorderItems() {
        if (order == null || order.getItems() == null) return;
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;

        for (OrderItem oi : order.getItems()) {
            Product p = new Product();
            p.setProductId(oi.getProductId());
            p.setName(oi.getProductName());
            p.setVolumeLabel(oi.getVolumeLabel());
            p.setPricePkr(oi.getUnitPricePkr());
            p.setImageResName(oi.getImageResName());
            provider.getCartRepository().addToCart(customerId, p, oi.getQuantity());
        }

        UiUtils.showSnackbarWithAction(rootView,
                "Items added to your cart",
                "View Cart",
                v -> startActivity(new Intent(this, CartActivity.class)));
    }
}
