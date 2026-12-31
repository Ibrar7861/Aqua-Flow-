package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.adapters.CartAdapter;
import com.aquaflow.customer.interfaces.OnCartActionListener;
import com.aquaflow.customer.models.CartItem;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.NavigationHelper;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class CartActivity extends AppCompatActivity implements OnCartActionListener {

    private RepositoryProvider provider;
    private BottomNavigationView bottomNav;
    private RecyclerView rvCart;
    private CartAdapter adapter;
    private View emptyView, summaryCard, freeDeliveryBanner, clearCartBtn, rootView;
    private TextView tvSubtotal, tvDeliveryFee, tvGrandTotal, tvFreeBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        rootView = findViewById(R.id.cartRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        bottomNav = findViewById(R.id.bottomNav);
        rvCart = findViewById(R.id.rvCartItems);
        emptyView = findViewById(R.id.emptyCartView);
        summaryCard = findViewById(R.id.cardCartSummary);
        freeDeliveryBanner = findViewById(R.id.tvFreeDeliveryBanner);
        tvFreeBanner = findViewById(R.id.tvFreeDeliveryBanner);
        clearCartBtn = findViewById(R.id.tvClearCart);
        tvSubtotal = findViewById(R.id.tvCartSubtotal);
        tvDeliveryFee = findViewById(R.id.tvCartDeliveryFee);
        tvGrandTotal = findViewById(R.id.tvCartGrandTotal);

        rvCart.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this);
        rvCart.setAdapter(adapter);

        findViewById(R.id.btnBrowseProducts).setOnClickListener(v ->
                startActivity(new Intent(this, ProductsActivity.class)));

        findViewById(R.id.btnProceedCheckout).setOnClickListener(v ->
                startActivity(new Intent(this, CheckoutActivity.class)));

        clearCartBtn.setOnClickListener(v -> confirmClearCart());
    }

    @Override
    protected void onResume() {
        super.onResume();
        NavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_cart);
        refreshCart();
    }

    private void refreshCart() {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;

        List<CartItem> items = provider.getCartRepository().getCartItems(customerId);
        adapter.setItems(items);
        NavigationHelper.updateCartBadge(this, bottomNav);

        boolean empty = items.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvCart.setVisibility(empty ? View.GONE : View.VISIBLE);
        summaryCard.setVisibility(empty ? View.GONE : View.VISIBLE);
        freeDeliveryBanner.setVisibility(empty ? View.GONE : View.VISIBLE);
        clearCartBtn.setVisibility(empty ? View.INVISIBLE : View.VISIBLE);

        if (!empty) {
            double subtotal = provider.getCartRepository().getSubtotal(customerId);
            double delivery = provider.getCartRepository().getDeliveryFee(subtotal);
            double grandTotal = provider.getCartRepository().getGrandTotal(subtotal);

            tvSubtotal.setText(FormatUtils.formatPkr(subtotal));
            if (delivery == 0) {
                tvDeliveryFee.setText(R.string.free_label);
                tvDeliveryFee.setTextColor(getColor(R.color.status_delivered_fg));
                tvFreeBanner.setText("You unlocked FREE delivery!");
                tvFreeBanner.setTextColor(getColor(R.color.status_delivered_fg));
            } else {
                tvDeliveryFee.setText(FormatUtils.formatPkr(delivery));
                tvDeliveryFee.setTextColor(getColor(R.color.text_primary));
                double remaining = Constants.FREE_DELIVERY_THRESHOLD_PKR - subtotal;
                tvFreeBanner.setText("Add " + FormatUtils.formatPkr(remaining) + " more for FREE delivery!");
                tvFreeBanner.setTextColor(getColor(R.color.aqua_primary_dark));
            }
            tvGrandTotal.setText(FormatUtils.formatPkr(grandTotal));
        }
    }

    private void confirmClearCart() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Clear Cart?")
                .setMessage("Remove all water products from your shopping cart?")
                .setNegativeButton("Keep", null)
                .setPositiveButton("Clear", (d, w) -> {
                    String customerId = provider.getAuthRepository().getCurrentCustomerId();
                    if (customerId != null) {
                        provider.getCartRepository().clearCart(customerId);
                        refreshCart();
                        UiUtils.showSnackbar(rootView, "Cart cleared.");
                    }
                })
                .show();
    }

    @Override
    public void onQuantityChanged(CartItem item, int newQuantity) {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;
        provider.getCartRepository().updateQuantity(customerId, item.getProductId(), newQuantity);
        refreshCart();
    }

    @Override
    public void onRemoveItem(CartItem item) {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;
        provider.getCartRepository().removeItem(customerId, item.getProductId());
        refreshCart();
        UiUtils.showSnackbar(rootView, item.getProductName() + " removed from cart.");
    }
}
