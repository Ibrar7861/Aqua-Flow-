package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aquaflow.admin.adapters.AdminRiderAdapter;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.admin.utils.AdminNavigationHelper;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Admin Delivery Rider Management screen displaying registered riders,
 * live order assignments, availability status updates, and rider registry management.
 */
public class AdminRidersActivity extends AppCompatActivity implements AdminRiderAdapter.OnRiderActionListener {

    private static final String FILTER_ALL = "All";

    private AdminRepositoryProvider adminProvider;
    private BottomNavigationView bottomNav;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvRiders;
    private AdminRiderAdapter adapter;
    private View emptyView, rootView;
    private TextView tvTotal, tvAvail, tvBusy;
    private EditText etSearch;
    private ChipGroup chipGroupFilter;

    private final List<Rider> allRiders = new ArrayList<>();
    private final List<Order> allOrders = new ArrayList<>();
    private String selectedStatus = FILTER_ALL;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_riders);
        rootView = findViewById(R.id.adminRidersRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);
        if (!adminProvider.getAuthRepository().isLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        bindViews();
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
        AdminNavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_admin_riders);
        loadData();
    }

    private void bindViews() {
        bottomNav = findViewById(R.id.adminBottomNav);
        swipeRefresh = findViewById(R.id.swipeAdminRiders);
        swipeRefresh.setColorSchemeResources(R.color.aqua_primary, R.color.aqua_accent);
        rvRiders = findViewById(R.id.rvAdminRiders);
        emptyView = findViewById(R.id.emptyAdminRidersView);
        tvTotal = findViewById(R.id.tvRidersStatTotal);
        tvAvail = findViewById(R.id.tvRidersStatAvail);
        tvBusy = findViewById(R.id.tvRidersStatBusy);
        etSearch = findViewById(R.id.etAdminRiderSearch);
        chipGroupFilter = findViewById(R.id.chipGroupRiderFilter);

        rvRiders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminRiderAdapter(this);
        rvRiders.setAdapter(adapter);
    }

    private void setupFilterChips() {
        chipGroupFilter.removeAllViews();
        List<String> filters = Arrays.asList(
                FILTER_ALL,
                Rider.STATUS_AVAILABLE,
                Rider.STATUS_ON_DELIVERY,
                Rider.STATUS_OFF_DUTY
        );
        for (String f : filters) {
            Chip chip = new Chip(this);
            chip.setText(f);
            chip.setCheckable(true);
            chip.setChecked(f.equals(selectedStatus));
            chip.setChipBackgroundColorResource(R.color.chip_bg_selector);
            chip.setChipStrokeColorResource(R.color.chip_stroke_selector);
            chip.setChipStrokeWidth(UiUtils.dpToPx(this, 1));
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text_selector, getTheme()));
            chip.setCheckedIconVisible(false);
            chip.setOnClickListener(v -> {
                selectedStatus = f;
                applyFilters();
            });
            chipGroupFilter.addView(chip);
        }
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadData);
        findViewById(R.id.fabAddRider).setOnClickListener(v -> showRiderDialog(null));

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

    private void loadData() {
        adminProvider.getRiderRepository().getAllRiders(new DataCallback<List<Rider>>() {
            @Override
            public void onSuccess(List<Rider> riders) {
                allRiders.clear();
                if (riders != null) allRiders.addAll(riders);
                adminProvider.getOrderRepository().getAllOrders(new DataCallback<List<Order>>() {
                    @Override
                    public void onSuccess(List<Order> orders) {
                        swipeRefresh.setRefreshing(false);
                        allOrders.clear();
                        if (orders != null) allOrders.addAll(orders);
                        updateStats();
                        applyFilters();
                    }

                    @Override
                    public void onError(String message) {
                        swipeRefresh.setRefreshing(false);
                        updateStats();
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

    private void updateStats() {
        int avail = 0, busy = 0;
        for (Rider r : allRiders) {
            if (Rider.STATUS_AVAILABLE.equals(r.getAvailabilityStatus())) avail++;
            else if (Rider.STATUS_ON_DELIVERY.equals(r.getAvailabilityStatus())) busy++;
        }
        tvTotal.setText(String.valueOf(allRiders.size()));
        tvAvail.setText(String.valueOf(avail));
        tvBusy.setText(String.valueOf(busy));
    }

    private void applyFilters() {
        List<Rider> filtered = new ArrayList<>();
        String q = searchQuery.toLowerCase(Locale.US);

        for (Rider r : allRiders) {
            boolean matchesStatus = FILTER_ALL.equals(selectedStatus)
                    || selectedStatus.equals(r.getAvailabilityStatus());
            boolean matchesQuery = q.isEmpty()
                    || safeLower(r.getFullName()).contains(q)
                    || safeLower(r.getZone()).contains(q)
                    || safeLower(r.getVehicleSummary()).contains(q)
                    || safeLower(r.getPhone()).contains(q);
            if (matchesStatus && matchesQuery) {
                filtered.add(r);
            }
        }

        adapter.setData(filtered, allOrders);
        boolean empty = filtered.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvRiders.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private String safeLower(String val) {
        return val != null ? val.toLowerCase(Locale.US) : "";
    }

    @Override
    public void onRiderClick(Rider rider) {
        showRiderDialog(rider);
    }

    @Override
    public void onChangeStatusClick(Rider rider) {
        String[] options = {Rider.STATUS_AVAILABLE, Rider.STATUS_ON_DELIVERY, Rider.STATUS_OFF_DUTY};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Update Status: " + rider.getFullName())
                .setItems(options, (dialog, which) -> {
                    String newStatus = options[which];
                    adminProvider.getRiderRepository().updateAvailability(
                            rider.getRiderId(), newStatus, new DataCallback<Rider>() {
                                @Override
                                public void onSuccess(Rider updated) {
                                    UiUtils.showSnackbar(rootView,
                                            updated.getFullName() + " marked as " + updated.getAvailabilityStatus());
                                    loadData();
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

    private void showRiderDialog(Rider existing) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_rider, null);
        TextInputLayout tilName = dialogView.findViewById(R.id.tilRiderName);
        TextInputLayout tilPhone = dialogView.findViewById(R.id.tilRiderPhone);
        TextInputLayout tilZone = dialogView.findViewById(R.id.tilRiderZone);
        TextInputEditText etName = dialogView.findViewById(R.id.etRiderName);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etRiderPhone);
        TextInputEditText etZone = dialogView.findViewById(R.id.etRiderZone);
        TextInputEditText etVehicleType = dialogView.findViewById(R.id.etRiderVehicleType);
        TextInputEditText etVehicleNo = dialogView.findViewById(R.id.etRiderVehicleNumber);

        boolean isEdit = existing != null;
        if (isEdit) {
            etName.setText(existing.getFullName());
            etPhone.setText(existing.getPhone());
            etZone.setText(existing.getZone());
            etVehicleType.setText(existing.getVehicleType());
            etVehicleNo.setText(existing.getVehicleNumber());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? "Edit Rider Details" : "Register Delivery Rider")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(isEdit ? "Save Changes" : "Add Rider", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilName.setError(null);
            tilPhone.setError(null);
            tilZone.setError(null);

            String name = getText(etName);
            String phone = getText(etPhone);
            String zone = getText(etZone);
            String vType = getText(etVehicleType);
            String vNo = getText(etVehicleNo);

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
            if (zone.isEmpty()) {
                tilZone.setError("Enter delivery zone.");
                valid = false;
            }
            if (!valid) return;

            Rider rider = isEdit ? existing : new Rider();
            rider.setFullName(name);
            rider.setPhone(phone);
            rider.setZone(zone);
            rider.setVehicleType(vType.isEmpty() ? "Delivery Van" : vType);
            rider.setVehicleNumber(vNo);
            if (!isEdit) {
                rider.setAvailabilityStatus(Rider.STATUS_AVAILABLE);
                rider.setActive(true);
            }

            adminProvider.getRiderRepository().saveRider(rider, new DataCallback<Rider>() {
                @Override
                public void onSuccess(Rider saved) {
                    dialog.dismiss();
                    UiUtils.showSnackbar(rootView, (isEdit ? "Updated " : "Added ") + saved.getFullName());
                    loadData();
                }

                @Override
                public void onError(String message) {
                    UiUtils.showSnackbar(rootView, message);
                }
            });
        }));

        dialog.show();
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
