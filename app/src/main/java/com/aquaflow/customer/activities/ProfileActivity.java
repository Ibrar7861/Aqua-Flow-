package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.NavigationHelper;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private RepositoryProvider provider;
    private BottomNavigationView bottomNav;
    private View rootView;
    private TextView tvInitials, tvName, tvEmail, tvPhone, tvAddress;
    private TextView tvStatTotal, tvStatActive, tvStatDelivered;
    private Customer currentCustomer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        rootView = findViewById(R.id.profileRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);
        bottomNav = findViewById(R.id.bottomNav);

        tvInitials = findViewById(R.id.tvProfileInitials);
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvPhone = findViewById(R.id.tvProfilePhone);
        tvAddress = findViewById(R.id.tvProfileAddress);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatActive = findViewById(R.id.tvStatActive);
        tvStatDelivered = findViewById(R.id.tvStatDelivered);

        TextView tvBackend = findViewById(R.id.tvProfileBackendStatus);
        TextView tvBackendHint = findViewById(R.id.tvProfileBackendHint);
        if (provider.isDemoMode()) {
            tvBackend.setText(R.string.demo_mode_label);
            tvBackendHint.setText("Data persists locally on this device. Add google-services.json to enable Firebase sync.");
        } else {
            tvBackend.setText(R.string.live_mode_label);
            tvBackendHint.setText("Connected to Firebase Authentication & Realtime Database.");
        }

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditProfileDialog());
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        NavigationHelper.setupBottomNav(this, bottomNav, R.id.nav_profile);
        loadProfileAndStats();
    }

    private void loadProfileAndStats() {
        currentCustomer = provider.getAuthRepository().getCurrentCustomer();
        if (currentCustomer == null) {
            redirectToLogin();
            return;
        }

        tvInitials.setText(FormatUtils.getInitials(currentCustomer.getFullName()));
        tvName.setText(currentCustomer.getFullName());
        tvEmail.setText(currentCustomer.getEmail());
        tvPhone.setText(currentCustomer.getPhone());
        tvAddress.setText(currentCustomer.getAddress());

        provider.getOrderRepository().getOrdersForCustomer(currentCustomer.getCustomerId(),
                new DataCallback<List<Order>>() {
                    @Override
                    public void onSuccess(List<Order> result) {
                        int total = result.size();
                        int active = 0;
                        int delivered = 0;
                        for (Order o : result) {
                            if (OrderStatus.isActive(o.getOrderStatus())) {
                                active++;
                            } else if (OrderStatus.DELIVERED.equals(o.getOrderStatus())) {
                                delivered++;
                            }
                        }
                        tvStatTotal.setText(String.valueOf(total));
                        tvStatActive.setText(String.valueOf(active));
                        tvStatDelivered.setText(String.valueOf(delivered));
                    }

                    @Override
                    public void onError(String message) {
                    }
                });
    }

    private void showEditProfileDialog() {
        if (currentCustomer == null) return;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        TextInputLayout tilName = dialogView.findViewById(R.id.tilEditName);
        TextInputLayout tilPhone = dialogView.findViewById(R.id.tilEditPhone);
        TextInputLayout tilAddress = dialogView.findViewById(R.id.tilEditAddress);
        TextInputEditText etName = dialogView.findViewById(R.id.etEditName);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etEditPhone);
        TextInputEditText etAddress = dialogView.findViewById(R.id.etEditAddress);

        etName.setText(currentCustomer.getFullName());
        etPhone.setText(currentCustomer.getPhone());
        etAddress.setText(currentCustomer.getAddress());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Profile")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Changes", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilName.setError(null);
            tilPhone.setError(null);
            tilAddress.setError(null);

            String newName = etName.getText() != null ? etName.getText().toString().trim() : "";
            String newPhone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
            String newAddress = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";

            boolean valid = true;
            String err;
            if ((err = ValidationUtils.validateName(newName)) != null) {
                tilName.setError(err);
                valid = false;
            }
            if ((err = ValidationUtils.validatePhone(newPhone)) != null) {
                tilPhone.setError(err);
                valid = false;
            }
            if ((err = ValidationUtils.validateAddress(newAddress)) != null) {
                tilAddress.setError(err);
                valid = false;
            }
            if (!valid) return;

            currentCustomer.setFullName(newName);
            currentCustomer.setPhone(newPhone);
            currentCustomer.setAddress(newAddress);

            provider.getCustomerRepository().updateCustomer(currentCustomer, new DataCallback<Customer>() {
                @Override
                public void onSuccess(Customer updated) {
                    dialog.dismiss();
                    loadProfileAndStats();
                    UiUtils.showSnackbar(rootView, "Profile updated successfully.");
                }

                @Override
                public void onError(String message) {
                    UiUtils.showSnackbar(rootView, message);
                }
            });
        }));

        dialog.show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Log Out?")
                .setMessage("Are you sure you want to sign out of AquaFlow?")
                .setNegativeButton("Stay", null)
                .setPositiveButton("Log Out", (d, w) -> {
                    provider.getAuthRepository().logout();
                    redirectToLogin();
                })
                .show();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
