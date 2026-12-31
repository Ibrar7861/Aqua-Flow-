package com.aquaflow.customer.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.adapters.OrderItemAdapter;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;

public class OrderConfirmationActivity extends AppCompatActivity {

    private Order order;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);
        rootView = findViewById(R.id.confirmationRoot);
        UiUtils.applySystemBarInsets(rootView);

        RepositoryProvider provider = RepositoryProvider.getInstance(this);
        String orderId = getIntent().getStringExtra(Constants.EXTRA_ORDER_ID);

        findViewById(R.id.tvConfirmDemoNote).setVisibility(
                provider.isDemoMode() ? View.VISIBLE : View.GONE);

        if (orderId != null) {
            provider.getOrderRepository().getOrderById(orderId, new DataCallback<Order>() {
                @Override
                public void onSuccess(Order result) {
                    order = result;
                    bindOrder(result);
                }

                @Override
                public void onError(String message) {
                    UiUtils.showToast(OrderConfirmationActivity.this, message);
                }
            });
        }

        findViewById(R.id.btnCopyOrderId).setOnClickListener(v -> {
            if (order == null) return;
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Order ID", order.getOrderId()));
                UiUtils.showSnackbar(rootView, "Order ID copied: " + order.getOrderId());
            }
        });

        findViewById(R.id.btnViewMyOrders).setOnClickListener(v -> {
            Intent intent = new Intent(this, MyOrdersActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnBackHome).setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void bindOrder(Order o) {
        ((TextView) findViewById(R.id.tvConfirmOrderId)).setText(o.getOrderId());
        UiUtils.styleStatusBadge(findViewById(R.id.tvConfirmStatus), o.getOrderStatus());
        ((TextView) findViewById(R.id.tvConfirmAddress)).setText("Deliver to: " + o.getDeliveryAddress());
        ((TextView) findViewById(R.id.tvConfirmSlot)).setText("Slot: " + o.getDeliverySlot());
        ((TextView) findViewById(R.id.tvConfirmPayment)).setText("Payment: " + o.getPaymentMethod());
        ((TextView) findViewById(R.id.tvConfirmTotal)).setText(FormatUtils.formatPkr(o.getTotalAmountPkr()));

        RecyclerView rv = findViewById(R.id.rvConfirmItems);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderItemAdapter adapter = new OrderItemAdapter();
        adapter.setItems(o.getItems());
        rv.setAdapter(adapter);
    }
}
