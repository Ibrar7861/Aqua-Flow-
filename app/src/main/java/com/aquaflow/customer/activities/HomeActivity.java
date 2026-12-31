package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aquaflow.customer.R;
import com.aquaflow.customer.adapters.ProductAdapter;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.interfaces.OnProductActionListener;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.NavigationHelper;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/**
 * Customer Home Dashboard: greeting, current delivery address, product search,
 * promotional banner, active order card, quick access actions, categories, and popular products.
 */
public class HomeActivity extends AppCompatActivity implements OnProductActionListener {

    private RepositoryProvider provider;
    private BottomNavigationView bottomNav;
    private TextView tvGreeting, tvAddress, tvInitials, tvModeBadge, tvQaCartLabel;
    private MaterialCardView cardActiveOrder;
    private TextView tvActiveOrderTitle, tvActiveOrderSubtitle, tvActiveOrderStatus;
    private EditText etSearch;
    private ProductAdapter popularAdapter;
    private View rootView;
    private Order latestActiveOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        rootView = findViewById(R.id.homeRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);
        if (!provider.getAuthRepository().isLoggedIn()) {
            redirectToLogin();
            return;
        }

        bindViews();
        setupCategories();
        setupPopularProducts();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!provider.getAuthRepository().isLoggedIn()) {
            redirectToLogin();
            return;
        }
        NavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_home);
        refreshCustomerInfo();
        refreshActiveOrderBanner();
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.bottomNav);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvAddress = findViewById(R.id.tvDeliveryAddress);
        tvInitials = findViewById(R.id.tvAvatarInitials);
        tvModeBadge = findViewById(R.id.tvHomeModeBadge);
        tvQaCartLabel = findViewById(R.id.tvQaCartLabel);
        cardActiveOrder = findViewById(R.id.cardActiveOrder);
        tvActiveOrderTitle = findViewById(R.id.tvActiveOrderTitle);
        tvActiveOrderSubtitle = findViewById(R.id.tvActiveOrderSubtitle);
        tvActiveOrderStatus = findViewById(R.id.tvActiveOrderStatus);
        etSearch = findViewById(R.id.etHomeSearch);

        tvModeBadge.setText(provider.isDemoMode() ? R.string.demo_mode_label : R.string.live_mode_label);
    }

    private void setupCategories() {
        ChipGroup chipGroup = findViewById(R.id.chipGroupCategories);
        chipGroup.removeAllViews();
        List<String> categories = provider.getProductRepository().getCategories();

        for (int i = 0; i < categories.size(); i++) {
            String category = categories.get(i);
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> openProductsScreen(category, null));
            chipGroup.addView(chip);
        }
    }

    private void setupPopularProducts() {
        RecyclerView rv = findViewById(R.id.rvPopularProducts);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        popularAdapter = new ProductAdapter(ProductAdapter.MODE_HORIZONTAL, this);
        rv.setAdapter(popularAdapter);

        provider.getProductRepository().getPopularProducts(new DataCallback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> result) {
                popularAdapter.setProducts(result);
            }

            @Override
            public void onError(String message) {
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void setupListeners() {
        findViewById(R.id.cardAddress).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        tvInitials.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.btnPromoOrder).setOnClickListener(v ->
                openProductsScreen(Constants.CAT_ALL, null));

        findViewById(R.id.tvSeeAllProducts).setOnClickListener(v ->
                openProductsScreen(Constants.CAT_ALL, null));

        findViewById(R.id.qaBrowse).setOnClickListener(v ->
                openProductsScreen(Constants.CAT_ALL, null));

        findViewById(R.id.qaOrders).setOnClickListener(v ->
                startActivity(new Intent(this, MyOrdersActivity.class)));

        findViewById(R.id.qaCart).setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));

        cardActiveOrder.setOnClickListener(v -> {
            if (latestActiveOrder != null) {
                Intent intent = new Intent(this, OrderDetailsActivity.class);
                intent.putExtra(Constants.EXTRA_ORDER_ID, latestActiveOrder.getOrderId());
                startActivity(intent);
            }
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
                openProductsScreen(Constants.CAT_ALL, query);
                return true;
            }
            return false;
        });
    }

    private void refreshCustomerInfo() {
        Customer customer = provider.getAuthRepository().getCurrentCustomer();
        if (customer != null) {
            tvGreeting.setText(FormatUtils.getGreeting() + ", "
                    + FormatUtils.getFirstName(customer.getFullName()));
            tvAddress.setText(customer.getAddress());
            tvInitials.setText(FormatUtils.getInitials(customer.getFullName()));

            int cartCount = provider.getCartRepository().getTotalItemCount(customer.getCustomerId());
            tvQaCartLabel.setText(cartCount > 0 ? "Cart (" + cartCount + ")" : "My Cart");
        }
    }

    private void refreshActiveOrderBanner() {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;

        provider.getOrderRepository().getOrdersForCustomer(customerId, new DataCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                latestActiveOrder = null;
                for (Order o : result) {
                    if (OrderStatus.isActive(o.getOrderStatus())) {
                        latestActiveOrder = o;
                        break;
                    }
                }
                if (latestActiveOrder != null) {
                    cardActiveOrder.setVisibility(View.VISIBLE);
                    tvActiveOrderTitle.setText("Active • " + latestActiveOrder.getOrderId());
                    tvActiveOrderSubtitle.setText(latestActiveOrder.getItemsSummary() + " • "
                            + FormatUtils.formatPkr(latestActiveOrder.getTotalAmountPkr()));
                    UiUtils.styleStatusBadge(tvActiveOrderStatus, latestActiveOrder.getOrderStatus());
                } else {
                    cardActiveOrder.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String message) {
                cardActiveOrder.setVisibility(View.GONE);
            }
        });
    }

    private void openProductsScreen(String category, String query) {
        Intent intent = new Intent(this, ProductsActivity.class);
        if (category != null) {
            intent.putExtra(Constants.EXTRA_CATEGORY, category);
        }
        if (query != null && !query.isEmpty()) {
            intent.putExtra(Constants.EXTRA_SEARCH_QUERY, query);
        }
        startActivity(intent);
    }

    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(this, ProductDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_PRODUCT_ID, product.getProductId());
        startActivity(intent);
    }

    @Override
    public void onAddToCart(Product product, int quantity) {
        String customerId = provider.getAuthRepository().getCurrentCustomerId();
        if (customerId == null) return;
        provider.getCartRepository().addToCart(customerId, product, quantity);
        NavigationHelper.updateCartBadge(this, bottomNav);
        refreshCustomerInfo();
        UiUtils.showSnackbarWithAction(rootView,
                product.getName() + " added to cart",
                "View Cart",
                v -> startActivity(new Intent(this, CartActivity.class)));
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
