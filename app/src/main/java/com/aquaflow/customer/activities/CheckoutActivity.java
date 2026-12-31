package com.aquaflow.customer.activities;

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
import com.aquaflow.customer.models.CartItem;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Checkout flow with pre-filled customer info, delivery slot selection,
 * Cash on Delivery confirmation, strict validation, and duplicate order prevention.
 */
public class CheckoutActivity extends AppCompatActivity {

    private RepositoryProvider provider;
    private TextInputLayout tilName, tilPhone, tilAddress;
    private TextInputEditText etName, etPhone, etAddress, etNotes;
    private MaterialButton btnPlaceOrder;
    private LinearProgressIndicator progressCheckout;
    private View rootView;

    private List<CartItem> cartItems = new ArrayList<>();
    private double subtotal = 0;
    private double deliveryFee = 0;
    private double grandTotal = 0;
    private String selectedSlot = Constants.SLOT_ASAP;
    private boolean isSubmitting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        rootView = findViewById(R.id.checkoutRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilName = findViewById(R.id.tilCustomerName);
        tilPhone = findViewById(R.id.tilCustomerPhone);
        tilAddress = findViewById(R.id.tilDeliveryAddress);
        etName = findViewById(R.id.etCustomerName);
        etPhone = findViewById(R.id.etCustomerPhone);
        etAddress = findViewById(R.id.etDeliveryAddress);
        etNotes = findViewById(R.id.etDeliveryNotes);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        progressCheckout = findViewById(R.id.progressCheckout);

        if (!loadCartAndSummary()) {
            UiUtils.showToast(this, "Your cart is empty.");
            finish();
            return;
        }

        prefillCustomerDetails();
        setupDeliverySlots();

        btnPlaceOrder.setOnClickListener(v -> attemptPlaceOrder());
    }

    private boolean loadCartAndSummary() {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return false;

        cartItems = provider.getCartRepository().getCartItems(customerId);
        if (cartItems.isEmpty()) return false;

        List<OrderItem> previewItems = new ArrayList<>();
        for (CartItem ci : cartItems) {
            previewItems.add(OrderItem.fromCartItem(ci));
        }

        RecyclerView rv = findViewById(R.id.rvCheckoutItems);
        rv.setLayoutManager(new LinearLayoutManager(this));
        OrderItemAdapter adapter = new OrderItemAdapter();
        adapter.setItems(previewItems);
        rv.setAdapter(adapter);

        subtotal = provider.getCartRepository().getSubtotal(customerId);
        deliveryFee = provider.getCartRepository().getDeliveryFee(subtotal);
        grandTotal = provider.getCartRepository().getGrandTotal(subtotal);

        ((TextView) findViewById(R.id.tvCheckoutSubtotal)).setText(FormatUtils.formatPkr(subtotal));
        TextView tvDelivery = findViewById(R.id.tvCheckoutDelivery);
        if (deliveryFee == 0) {
            tvDelivery.setText(R.string.free_label);
            tvDelivery.setTextColor(getColor(R.color.status_delivered_fg));
        } else {
            tvDelivery.setText(FormatUtils.formatPkr(deliveryFee));
        }
        ((TextView) findViewById(R.id.tvCheckoutTotal)).setText(FormatUtils.formatPkr(grandTotal));
        btnPlaceOrder.setText("Place Order • " + FormatUtils.formatPkr(grandTotal));
        return true;
    }

    private void prefillCustomerDetails() {
        Customer customer = provider.getAuthRepository().getCurrentCustomer();
        if (customer != null) {
            etName.setText(customer.getFullName());
            etPhone.setText(customer.getPhone());
            etAddress.setText(customer.getAddress());
        }
    }

    private void setupDeliverySlots() {
        ChipGroup group = findViewById(R.id.chipGroupSlots);
        List<String> slots = Arrays.asList(
                Constants.SLOT_ASAP,
                Constants.SLOT_MORNING,
                Constants.SLOT_AFTERNOON,
                Constants.SLOT_EVENING
        );

        for (int i = 0; i < slots.size(); i++) {
            String slot = slots.get(i);
            Chip chip = new Chip(this);
            chip.setText(slot);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> selectedSlot = slot);
            group.addView(chip);
        }
    }

    private void attemptPlaceOrder() {
        if (isSubmitting) return;

        tilName.setError(null);
        tilPhone.setError(null);
        tilAddress.setError(null);

        String name = getText(etName);
        String phone = getText(etPhone);
        String address = getText(etAddress);
        String notes = getText(etNotes);

        boolean valid = true;
        String err;
        if ((err = ValidationUtils.validateName(name)) != null) {
            tilName.setError(err);
            valid = false;
        }
        if ((err = ValidationUtils.validatePhone(phone)) != null) {
            tilPhone.setError(err);
            valid = false;
        }
        if ((err = ValidationUtils.validateAddress(address)) != null) {
            tilAddress.setError(err);
            valid = false;
        }
        if (!valid) return;

        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setCustomerName(name);
        order.setCustomerPhone(phone);
        order.setDeliveryAddress(address);
        order.setDeliverySlot(selectedSlot);
        order.setDeliveryNotes(notes);
        order.setPaymentMethod(Constants.PAYMENT_COD);
        order.setSubtotalPkr(subtotal);
        order.setDeliveryFeePkr(deliveryFee);
        order.setTotalAmountPkr(grandTotal);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : cartItems) {
            orderItems.add(OrderItem.fromCartItem(ci));
        }
        order.setItems(orderItems);

        isSubmitting = true;
        btnPlaceOrder.setEnabled(false);
        btnPlaceOrder.setText(R.string.placing_order);
        progressCheckout.setVisibility(View.VISIBLE);

        provider.getOrderRepository().placeOrder(order, new DataCallback<Order>() {
            @Override
            public void onSuccess(Order placedOrder) {
                provider.getCartRepository().clearCart(customerId);
                isSubmitting = false;

                Intent intent = new Intent(CheckoutActivity.this, OrderConfirmationActivity.class);
                intent.putExtra(Constants.EXTRA_ORDER_ID, placedOrder.getOrderId());
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                isSubmitting = false;
                btnPlaceOrder.setEnabled(true);
                btnPlaceOrder.setText("Place Order • " + FormatUtils.formatPkr(grandTotal));
                progressCheckout.setVisibility(View.GONE);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
