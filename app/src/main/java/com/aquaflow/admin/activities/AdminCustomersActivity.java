package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aquaflow.admin.adapters.AdminCustomerAdapter;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.admin.utils.AdminReportCalculator;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Admin Customer Management screen for inspecting registered customers,
 * viewing order activity, and toggling active status.
 */
public class AdminCustomersActivity extends AppCompatActivity implements AdminCustomerAdapter.OnCustomerClickListener {

    private static final String FILTER_ALL = "All";
    private static final String FILTER_ACTIVE = "Active";
    private static final String FILTER_WITH_ORDERS = "With Orders";

    private AdminRepositoryProvider adminProvider;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvCustomers;
    private AdminCustomerAdapter adapter;
    private View emptyView, rootView;
    private TextView tvSummary;
    private EditText etSearch;
    private ChipGroup chipGroupFilter;

    private final List<Customer> allCustomers = new ArrayList<>();
    private final List<Order> allOrders = new ArrayList<>();
    private String selectedFilter = FILTER_ALL;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_customers);
        rootView = findViewById(R.id.adminCustomersRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.adminCustomersToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        swipeRefresh = findViewById(R.id.swipeAdminCustomers);
        swipeRefresh.setColorSchemeResources(R.color.aqua_primary, R.color.aqua_accent);
        rvCustomers = findViewById(R.id.rvAdminCustomers);
        emptyView = findViewById(R.id.emptyAdminCustomersView);
        tvSummary = findViewById(R.id.tvAdminCustomersSummary);
        etSearch = findViewById(R.id.etAdminCustomerSearch);
        chipGroupFilter = findViewById(R.id.chipGroupCustomerFilter);

        rvCustomers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminCustomerAdapter(this);
        rvCustomers.setAdapter(adapter);

        setupFilterChips();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }
        loadCustomers();
    }

    private void setupFilterChips() {
        chipGroupFilter.removeAllViews();
        for (String f : Arrays.asList(FILTER_ALL, FILTER_ACTIVE, FILTER_WITH_ORDERS)) {
            Chip chip = new Chip(this);
            chip.setText(f);
            chip.setCheckable(true);
            chip.setChecked(f.equals(selectedFilter));
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> {
                selectedFilter = f;
                applyFilters();
            });
            chipGroupFilter.addView(chip);
        }
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadCustomers);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadCustomers() {
        adminProvider.getCustomerRepository().getAllCustomers(new DataCallback<List<Customer>>() {
            @Override
            public void onSuccess(List<Customer> customers) {
                allCustomers.clear();
                if (customers != null) allCustomers.addAll(customers);
                adminProvider.getOrderRepository().getAllOrders(new DataCallback<List<Order>>() {
                    @Override
                    public void onSuccess(List<Order> orders) {
                        swipeRefresh.setRefreshing(false);
                        allOrders.clear();
                        if (orders != null) allOrders.addAll(orders);
                        updateSummary();
                        applyFilters();
                    }

                    @Override
                    public void onError(String message) {
                        swipeRefresh.setRefreshing(false);
                        updateSummary();
                        applyFilters();
                    }
                });
            }

            @Override
            public void onError(String message) {
                swipeRefresh.setRefreshing(false);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void updateSummary() {
        int active = 0;
        for (Customer c : allCustomers) {
            if (c.isActive()) active++;
        }
        tvSummary.setText(allCustomers.size() + " registered customers • " + active + " active");
    }

    private void applyFilters() {
        List<Customer> filtered = new ArrayList<>();
        String q = searchQuery.toLowerCase(Locale.US);

        for (Customer c : allCustomers) {
            boolean matchesFilter = true;
            if (FILTER_ACTIVE.equals(selectedFilter)) {
                matchesFilter = c.isActive();
            } else if (FILTER_WITH_ORDERS.equals(selectedFilter)) {
                matchesFilter = AdminReportCalculator.countOrdersForCustomer(allOrders, c.getCustomerId()) > 0;
            }

            boolean matchesQuery = q.isEmpty()
                    || safeLower(c.getFullName()).contains(q)
                    || safeLower(c.getEmail()).contains(q)
                    || safeLower(c.getPhone()).contains(q)
                    || safeLower(c.getAddress()).contains(q);

            if (matchesFilter && matchesQuery) {
                filtered.add(c);
            }
        }

        adapter.setData(filtered, allOrders);
        boolean empty = filtered.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvCustomers.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private String safeLower(String val) {
        return val != null ? val.toLowerCase(Locale.US) : "";
    }

    @Override
    public void onCustomerClick(Customer customer, int orderCount, double totalSpend) {
        String message = "Email: " + customer.getEmail()
                + "\nPhone: " + customer.getPhone()
                + "\nAddress: " + customer.getAddress()
                + "\nJoined: " + FormatUtils.formatShortDate(customer.getCreatedAt())
                + "\nOrders: " + orderCount + " (" + FormatUtils.formatPkr(totalSpend) + " spent)"
                + "\nAccount Status: " + (customer.isActive() ? "Active" : "Inactive");

        String toggleLabel = customer.isActive() ? "Deactivate" : "Activate";
        new MaterialAlertDialogBuilder(this)
                .setTitle(customer.getFullName())
                .setMessage(message)
                .setNegativeButton("Close", null)
                .setPositiveButton(toggleLabel, (d, w) ->
                        adminProvider.getCustomerRepository().updateCustomerActiveStatus(
                                customer.getCustomerId(), !customer.isActive(), new DataCallback<Customer>() {
                                    @Override
                                    public void onSuccess(Customer updated) {
                                        UiUtils.showSnackbar(rootView, updated.getFullName()
                                                + (updated.isActive() ? " activated." : " deactivated."));
                                        loadCustomers();
                                    }

                                    @Override
                                    public void onError(String message) {
                                        UiUtils.showSnackbar(rootView, message);
                                    }
                                }))
                .show();
    }

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
