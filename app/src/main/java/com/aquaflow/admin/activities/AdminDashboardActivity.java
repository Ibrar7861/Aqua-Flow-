package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aquaflow.admin.adapters.AdminOrderAdapter;
import com.aquaflow.admin.models.Admin;
import com.aquaflow.admin.models.DashboardStats;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.admin.utils.AdminNavigationHelper;
import com.aquaflow.admin.utils.AdminReportCalculator;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

/**
 * Main AquaFlow Admin Control Center showing revenue summary, live order/rider KPIs,
 * quick management modules, and recent customer orders.
 */
public class AdminDashboardActivity extends AppCompatActivity implements AdminOrderAdapter.OnAdminOrderActionListener {

    private AdminRepositoryProvider adminProvider;
    private BottomNavigationView bottomNav;
    private SwipeRefreshLayout swipeRefresh;
    private View rootView;

    private TextView tvGreeting, tvSubtitle, tvAvatar;
    private TextView tvHeroRevenue, tvHeroPipeline, tvHeroCompletionRate;
    private TextView tvKpiTotalOrders, tvKpiTotalOrdersSub, tvKpiPendingOrders, tvKpiPendingSub;
    private TextView tvKpiActiveDeliveries, tvKpiInTransitSub, tvKpiRiders, tvKpiRidersSub;
    private TextView tvQaProductsLabel, tvQaCustomersLabel, tvNoRecentOrders;
    private RecyclerView rvRecentOrders;
    private AdminOrderAdapter recentAdapter;

    private List<Order> cachedOrders = new ArrayList<>();
    private List<Rider> cachedRiders = new ArrayList<>();
    private List<Product> cachedProducts = new ArrayList<>();
    private List<Customer> cachedCustomers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        rootView = findViewById(R.id.adminDashboardRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        bindViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }
        AdminNavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_admin_dashboard);
        refreshAdminHeader();
        loadDashboardData();
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.adminBottomNav);
        swipeRefresh = findViewById(R.id.swipeAdminDashboard);
        swipeRefresh.setColorSchemeResources(R.color.aqua_primary, R.color.aqua_accent);

        tvGreeting = findViewById(R.id.tvAdminGreeting);
        tvSubtitle = findViewById(R.id.tvAdminDashboardSubtitle);
        tvAvatar = findViewById(R.id.tvAdminAvatar);

        tvHeroRevenue = findViewById(R.id.tvHeroRevenue);
        tvHeroPipeline = findViewById(R.id.tvHeroPipeline);
        tvHeroCompletionRate = findViewById(R.id.tvHeroCompletionRate);

        tvKpiTotalOrders = findViewById(R.id.tvKpiTotalOrders);
        tvKpiTotalOrdersSub = findViewById(R.id.tvKpiTotalOrdersSub);
        tvKpiPendingOrders = findViewById(R.id.tvKpiPendingOrders);
        tvKpiPendingSub = findViewById(R.id.tvKpiPendingSub);
        tvKpiActiveDeliveries = findViewById(R.id.tvKpiActiveDeliveries);
        tvKpiInTransitSub = findViewById(R.id.tvKpiInTransitSub);
        tvKpiRiders = findViewById(R.id.tvKpiRiders);
        tvKpiRidersSub = findViewById(R.id.tvKpiRidersSub);

        tvQaProductsLabel = findViewById(R.id.tvQaProductsLabel);
        tvQaCustomersLabel = findViewById(R.id.tvQaCustomersLabel);
        tvNoRecentOrders = findViewById(R.id.tvNoRecentOrders);

        rvRecentOrders = findViewById(R.id.rvRecentOrders);
        rvRecentOrders.setLayoutManager(new LinearLayoutManager(this));
        recentAdapter = new AdminOrderAdapter(this, true);
        rvRecentOrders.setAdapter(recentAdapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadDashboardData);

        tvAvatar.setOnClickListener(v -> startActivity(new Intent(this, AdminProfileActivity.class)));
        findViewById(R.id.qaAdminProfile).setOnClickListener(v -> startActivity(new Intent(this, AdminProfileActivity.class)));
        findViewById(R.id.qaAdminOrders).setOnClickListener(v -> openOrdersWithFilter(null));
        findViewById(R.id.qaAdminRiders).setOnClickListener(v -> startActivity(new Intent(this, AdminRidersActivity.class)));
        findViewById(R.id.qaAdminProducts).setOnClickListener(v -> startActivity(new Intent(this, AdminProductsActivity.class)));
        findViewById(R.id.qaAdminCustomers).setOnClickListener(v -> startActivity(new Intent(this, AdminCustomersActivity.class)));
        findViewById(R.id.qaAdminReports).setOnClickListener(v -> startActivity(new Intent(this, AdminReportsActivity.class)));

        findViewById(R.id.btnHeroPending).setOnClickListener(v -> openOrdersWithFilter(OrderStatus.PENDING));
        findViewById(R.id.btnHeroReports).setOnClickListener(v -> startActivity(new Intent(this, AdminReportsActivity.class)));
        findViewById(R.id.tvSeeAllOrders).setOnClickListener(v -> openOrdersWithFilter(null));

        findViewById(R.id.cardKpiTotalOrders).setOnClickListener(v -> openOrdersWithFilter(null));
        findViewById(R.id.cardKpiPending).setOnClickListener(v -> openOrdersWithFilter(OrderStatus.PENDING));
        findViewById(R.id.cardKpiInTransit).setOnClickListener(v -> openOrdersWithFilter(OrderStatus.ON_THE_WAY));
        findViewById(R.id.cardKpiRiders).setOnClickListener(v -> startActivity(new Intent(this, AdminRidersActivity.class)));
    }

    private void refreshAdminHeader() {
        Admin admin = adminProvider.getAuthRepository().getCurrentAdmin();
        if (admin != null) {
            tvGreeting.setText(FormatUtils.getGreeting() + ", " + FormatUtils.getFirstName(admin.getFullName()));
            tvAvatar.setText(FormatUtils.getInitials(admin.getFullName()));
            String mode = adminProvider.isDemoMode() ? getString(R.string.demo_mode_label) : getString(R.string.live_mode_label);
            tvSubtitle.setText(admin.getTitle() + " • " + mode);
        }
    }

    private void loadDashboardData() {
        adminProvider.getOrderRepository().getAllOrders(new DataCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> result) {
                cachedOrders = result != null ? result : new ArrayList<>();
                loadRidersProductsCustomers();
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void loadRidersProductsCustomers() {
        adminProvider.getRiderRepository().getAllRiders(new DataCallback<List<Rider>>() {
            @Override
            public void onSuccess(List<Rider> riders) {
                cachedRiders = riders != null ? riders : new ArrayList<>();
                adminProvider.getProductRepository().getAllProducts(new DataCallback<List<Product>>() {
                    @Override
                    public void onSuccess(List<Product> products) {
                        cachedProducts = products != null ? products : new ArrayList<>();
                        adminProvider.getCustomerRepository().getAllCustomers(new DataCallback<List<Customer>>() {
                            @Override
                            public void onSuccess(List<Customer> customers) {
                                cachedCustomers = customers != null ? customers : new ArrayList<>();
                                swipeRefresh.setRefreshing(false);
                                renderDashboard();
                            }

                            @Override
                            public void onError(String message) {
                                swipeRefresh.setRefreshing(false);
                                renderDashboard();
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        swipeRefresh.setRefreshing(false);
                        renderDashboard();
                    }
                });
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                renderDashboard();
            }
        });
    }

    private void renderDashboard() {
        DashboardStats stats = AdminReportCalculator.buildDashboardStats(
                cachedOrders, cachedRiders, cachedProducts, cachedCustomers);

        tvHeroRevenue.setText(FormatUtils.formatPkr(stats.getTotalDeliveredRevenuePkr()));
        tvHeroPipeline.setText("Delivered revenue • "
                + FormatUtils.formatPkr(stats.getPendingPipelineRevenuePkr()) + " active pipeline");
        tvHeroCompletionRate.setText(stats.getCompletionRatePercent() + "% Completion");

        tvKpiTotalOrders.setText(String.valueOf(stats.getTotalOrders()));
        tvKpiTotalOrdersSub.setText(stats.getDeliveredOrders() + " delivered • " + stats.getCancelledOrders() + " cancelled");

        tvKpiPendingOrders.setText(String.valueOf(stats.getPendingOrders()));
        tvKpiPendingSub.setText(stats.getPendingOrders() == 1 ? "Needs confirmation" : "Awaiting confirmation");

        tvKpiActiveDeliveries.setText(String.valueOf(stats.getInTransitCount()));
        tvKpiInTransitSub.setText(stats.getConfirmedOrders() + " need rider • " + stats.getOnTheWayOrders() + " on way");

        tvKpiRiders.setText(String.valueOf(stats.getAvailableRiders()));
        tvKpiRidersSub.setText(stats.getTotalRiders() + " registered riders");

        tvQaProductsLabel.setText("Products (" + stats.getTotalProducts() + ")");
        tvQaCustomersLabel.setText("Customers (" + stats.getTotalCustomers() + ")");

        List<Order> recent = cachedOrders.size() > 4 ? cachedOrders.subList(0, 4) : cachedOrders;
        recentAdapter.setOrders(recent);
        boolean empty = recent.isEmpty();
        tvNoRecentOrders.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvRecentOrders.setVisibility(empty ? View.GONE : View.VISIBLE);

        AdminNavigationHelper.updatePendingOrdersBadge(this, bottomNav);
    }

    private void openOrdersWithFilter(String status) {
        Intent intent = new Intent(this, AdminOrdersActivity.class);
        if (status != null) {
            intent.putExtra(Constants.EXTRA_ORDER_FILTER_STATUS, status);
        }
        startActivity(intent);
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
                loadDashboardData();
            }

            @Override
            public void onError(String message) {
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    @Override
    public void onQuickAssignRider(Order order) {
        Intent intent = new Intent(this, AdminOrderDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_ORDER_ID, order.getOrderId());
        startActivity(intent);
    }

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
