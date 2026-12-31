package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.admin.models.Admin;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Admin Profile screen showing role verification details, storage mode, edit profile, and logout.
 */
public class AdminProfileActivity extends AppCompatActivity {

    private AdminRepositoryProvider adminProvider;
    private View rootView;
    private TextView tvInitials, tvName, tvEmail, tvRole, tvId, tvPhone;
    private Admin currentAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);
        rootView = findViewById(R.id.adminProfileRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.adminProfileToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvInitials = findViewById(R.id.tvAdminProfileInitials);
        tvName = findViewById(R.id.tvAdminProfileName);
        tvEmail = findViewById(R.id.tvAdminProfileEmail);
        tvRole = findViewById(R.id.tvAdminProfileRole);
        tvId = findViewById(R.id.tvAdminProfileId);
        tvPhone = findViewById(R.id.tvAdminProfilePhone);

        TextView tvBackend = findViewById(R.id.tvAdminBackendStatus);
        TextView tvBackendHint = findViewById(R.id.tvAdminBackendHint);
        if (adminProvider.isDemoMode()) {
            tvBackend.setText(R.string.demo_mode_label);
            tvBackendHint.setText("Shared local persistence with Customer Module. Firebase Security Rules ready in database.rules.json.");
        } else {
            tvBackend.setText(R.string.live_mode_label);
            tvBackendHint.setText("Connected to Firebase Authentication & Realtime Database.");
        }

        findViewById(R.id.btnAdminEditProfile).setOnClickListener(v -> showEditDialog());
        findViewById(R.id.btnAdminLogout).setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAdminProfile();
    }

    private void loadAdminProfile() {
        currentAdmin = adminProvider.getAuthRepository().getCurrentAdmin();
        if (currentAdmin == null) {
            redirectToAdminLogin();
            return;
        }
        tvInitials.setText(FormatUtils.getInitials(currentAdmin.getFullName()));
        tvName.setText(currentAdmin.getFullName());
        tvEmail.setText(currentAdmin.getEmail());
        tvRole.setText(currentAdmin.getTitle() != null ? currentAdmin.getTitle() : "Administrator");
        tvId.setText(currentAdmin.getAdminId());
        tvPhone.setText(currentAdmin.getPhone());
    }

    private void showEditDialog() {
        if (currentAdmin == null) return;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_admin_profile, null);
        TextInputLayout tilName = dialogView.findViewById(R.id.tilEditAdminName);
        TextInputLayout tilPhone = dialogView.findViewById(R.id.tilEditAdminPhone);
        TextInputEditText etName = dialogView.findViewById(R.id.etEditAdminName);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etEditAdminPhone);

        etName.setText(currentAdmin.getFullName());
        etPhone.setText(currentAdmin.getPhone());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Admin Profile")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Changes", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilName.setError(null);
            tilPhone.setError(null);

            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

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
            if (!valid) return;

            currentAdmin.setFullName(name);
            currentAdmin.setPhone(phone);

            adminProvider.getAuthRepository().updateAdminProfile(currentAdmin, new DataCallback<Admin>() {
                @Override
                public void onSuccess(Admin updated) {
                    dialog.dismiss();
                    loadAdminProfile();
                    UiUtils.showSnackbar(rootView, "Admin profile updated.");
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
                .setTitle("Log Out of Admin Portal?")
                .setMessage("Are you sure you want to sign out from AquaFlow Admin?")
                .setNegativeButton("Stay", null)
                .setPositiveButton("Log Out", (d, w) -> {
                    adminProvider.getAuthRepository().logout();
                    redirectToAdminLogin();
                })
                .show();
    }

    private void redirectToAdminLogin() {
        Intent intent = new Intent(this, AdminLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
