package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aquaflow.admin.adapters.AdminOrderAdapter;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.admin.utils.AdminNavigationHelper;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Full Admin Order Management screen with live search, status filter chips,
 * sorting, pull-to-refresh, and quick Confirm / Assign Rider actions.
 */
public class AdminOrdersActivity extends AppCompatActivity implements AdminOrderAdapter.OnAdminOrderActionListener {

    private static final String FILTER_ALL = "All";
    private static final int SORT_NEWEST = 0;
    private static final int SORT_OLDEST = 1;
    private static final int SORT_TOTAL_HIGH = 2;
    private static final int SORT_TOTAL_LOW = 3;

    private AdminRepositoryProvider adminProvider;
    private BottomNavigationView bottomNav;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvOrders;
    private AdminOrderAdapter adapter;
    private View emptyView, rootView;
    private EditText etSearch;
    private ImageButton btnClearSearch;
    private TextView tvOrdersCount;
    private ChipGroup chipGroupStatus;

    private final List<Order> allOrders = new ArrayList<>();
    private String selectedStatus = FILTER_ALL;
    private String searchQuery = "";
    private int sortMode = SORT_NEWEST;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);
        rootView = findViewById(R.id.adminOrdersRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        readIncomingFilter(getIntent());
        bindViews();
        setupFilterChips();
        setupSearchAndSort();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readIncomingFilter(intent);
        setupFilterChips();
        applyFilters();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }
        AdminNavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_admin_orders);
        loadOrders();
    }

    private void readIncomingFilter(Intent intent) {
        if (intent == null) return;
        String filter = intent.getStringExtra(Constants.EXTRA_ORDER_FILTER_STATUS);
        if (filter != null && !filter.isEmpty()) {
            selectedStatus = filter;
        }
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.adminBottomNav);
        swipeRefresh = findViewById(R.id.swipeAdminOrders);
        swipeRefresh.setColorSchemeResources(R.color.aqua_primary, R.color.aqua_accent);
        rvOrders = findViewById(R.id.rvAdminOrders);
        emptyView = findViewById(R.id.emptyAdminOrdersView);
        etSearch = findViewById(R.id.etAdminOrderSearch);
        btnClearSearch = findViewById(R.id.btnClearAdminOrderSearch);
        tvOrdersCount = findViewById(R.id.tvAdminOrdersCount);
        chipGroupStatus = findViewById(R.id.chipGroupAdminOrderStatus);

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminOrderAdapter(this, true);
        rvOrders.setAdapter(adapter);
    }

    private void setupFilterChips() {
        chipGroupStatus.removeAllViews();
        List<String> statuses = Arrays.asList(
                FILTER_ALL,
                OrderStatus.PENDING,
                OrderStatus.CONFIRMED,
                OrderStatus.ASSIGNED_TO_RIDER,
                OrderStatus.ON_THE_WAY,
                OrderStatus.DELIVERED,
                OrderStatus.CANCELLED
        );

        for (String status : statuses) {
            Chip chip = new Chip(this);
            chip.setText(status);
            chip.setCheckable(true);
            chip.setChecked(status.equals(selectedStatus));
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> {
                selectedStatus = status;
                applyFilters();
            });
            chipGroupStatus.addView(chip);
        }
    }

    private void setupSearchAndSort() {
        swipeRefresh.setOnRefreshListener(this::loadOrders);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));

        findViewById(R.id.btnResetAdminOrderFilters).setOnClickListener(v -> {
            selectedStatus = FILTER_ALL;
            searchQuery = "";
            sortMode = SORT_NEWEST;
            etSearch.setText("");
            setupFilterChips();
            applyFilters();
        });

        findViewById(R.id.btnSortAdminOrders).setOnClickListener(this::showSortMenu);
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, SORT_NEWEST, 0, "Newest First");
        menu.getMenu().add(0, SORT_OLDEST, 1, "Oldest First");
        menu.getMenu().add(0, SORT_TOTAL_HIGH, 2, "Amount: High to Low");
        menu.getMenu().add(0, SORT_TOTAL_LOW, 3, "Amount: Low to High");
        menu.setOnMenuItemClickListener(item -> {
            sortMode = item.getItemId();
            applyFilters();
            return true;
        });
        menu.show();
    }

    private void loadOrders() {
        adminProvider.getOrderRepository().getAllOrders(new DataCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                swipeRefresh.setRefreshing(false);
                allOrders.clear();
                if (result != null) allOrders.addAll(result);
                applyFilters();
                AdminNavigationHelper.updatePendingOrdersBadge(AdminOrdersActivity.this, bottomNav);
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void applyFilters() {
        List<Order> filtered = new ArrayList<>();
        String qLower = searchQuery.toLowerCase(Locale.US);

        for (Order o : allOrders) {
            boolean matchesStatus = FILTER_ALL.equals(selectedStatus)
                    || selectedStatus.equals(o.getOrderStatus());
            boolean matchesQuery = qLower.isEmpty()
                    || safeLower(o.getOrderId()).contains(qLower)
                    || safeLower(o.getCustomerName()).contains(qLower)
                    || safeLower(o.getCustomerPhone()).contains(qLower)
                    || safeLower(o.getDeliveryAddress()).contains(qLower)
                    || safeLower(o.getAssignedRiderName()).contains(qLower);

            if (matchesStatus && matchesQuery) {
                filtered.add(o);
            }
        }

        if (sortMode == SORT_OLDEST) {
            Collections.sort(filtered, Comparator.comparingLong(Order::getCreatedAt));
        } else if (sortMode == SORT_TOTAL_HIGH) {
            Collections.sort(filtered, (a, b) -> Double.compare(b.getTotalAmountPkr(), a.getTotalAmountPkr()));
        } else if (sortMode == SORT_TOTAL_LOW) {
            Collections.sort(filtered, Comparator.comparingDouble(Order::getTotalAmountPkr));
        } else {
            Collections.sort(filtered, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        }

        adapter.setOrders(filtered);
        int count = filtered.size();
        tvOrdersCount.setText(count + (count == 1 ? " order" : " orders") + " shown");

        boolean empty = filtered.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvOrders.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private String safeLower(String val) {
        return val != null ? val.toLowerCase(Locale.US) : "";
    }

    @Override
    public void onOrderClick(Order order) {
        Intent intent = new Intent(this, AdminOrderDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_ORDER_ID, order.getOrderId());
        startActivity(intent);
    }

    @Override
    public void onQuickConfirm(Order order) {
        String adminId = adminProvider.getAuthRepository().getCurrentAdminId();
        adminProvider.getOrderRepository().confirmOrder(order.getOrderId(), adminId, new DataCallback<Order>() {
            @Override
            public void onSuccess(Order updated) {
                UiUtils.showSnackbar(rootView, "Order " + updated.getOrderId() + " confirmed.");
                loadOrders();
            }

            @Override
            public void onError(String message) {
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    @Override
    public void onQuickAssignRider(Order order) {
        adminProvider.getRiderRepository().getAvailableRiders(new DataCallback<List<Rider>>() {
            @Override
            public void onSuccess(List<Rider> availableRiders) {
                if (availableRiders == null || availableRiders.isEmpty()) {
                    UiUtils.showSnackbar(rootView, "No available riders right now. Update rider availability in Riders tab.");
                    return;
                }
                String[] labels = new String[availableRiders.size()];
                for (int i = 0; i < availableRiders.size(); i++) {
                    Rider r = availableRiders.get(i);
                    labels[i] = r.getFullName() + " (" + r.getZone() + " • " + r.getVehicleSummary() + ")";
                }
                new MaterialAlertDialogBuilder(AdminOrdersActivity.this)
                        .setTitle("Assign Rider to " + order.getOrderId())
                        .setItems(labels, (dialog, which) -> {
                            Rider chosen = availableRiders.get(which);
                            String adminId = adminProvider.getAuthRepository().getCurrentAdminId();
                            adminProvider.getOrderRepository().assignRider(
                                    order.getOrderId(), chosen, adminId, new DataCallback<Order>() {
                                        @Override
                                        public void onSuccess(Order updated) {
                                            UiUtils.showSnackbar(rootView,
                                                    "Assigned " + chosen.getFullName() + " to " + updated.getOrderId());
                                            loadOrders();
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

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
