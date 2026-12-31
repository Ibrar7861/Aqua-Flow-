package com.aquaflow.admin.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.admin.models.Admin;
import com.aquaflow.admin.repositories.AdminRepositoryProvider;
import com.aquaflow.customer.R;
import com.aquaflow.customer.activities.LoginActivity;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Role-verified Administrator authentication screen.
 * Rejects customer accounts and verifies active Admin privileges before granting dashboard access.
 */
public class AdminLoginActivity extends AppCompatActivity {

    private AdminRepositoryProvider adminProvider;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnFillDemo;
    private LinearProgressIndicator progressLogin;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);
        rootView = findViewById(R.id.adminLoginRoot);
        UiUtils.applySystemBarInsets(rootView);

        adminProvider = AdminRepositoryProvider.getInstance(this);

        if (adminProvider.getAuthRepository().isLoggedIn()) {
            openDashboard();
            return;
        }

        tilEmail = findViewById(R.id.tilAdminEmail);
        tilPassword = findViewById(R.id.tilAdminPassword);
        etEmail = findViewById(R.id.etAdminEmail);
        etPassword = findViewById(R.id.etAdminPassword);
        btnLogin = findViewById(R.id.btnAdminLogin);
        btnFillDemo = findViewById(R.id.btnFillAdminDemo);
        progressLogin = findViewById(R.id.progressAdminLogin);

        TextView tvModeBadge = findViewById(R.id.tvAdminModeBadge);
        TextView tvDemoHint = findViewById(R.id.tvAdminDemoHint);
        if (adminProvider.isDemoMode()) {
            tvModeBadge.setText(R.string.demo_mode_label);
            btnFillDemo.setVisibility(View.VISIBLE);
            tvDemoHint.setVisibility(View.VISIBLE);
        } else {
            tvModeBadge.setText(R.string.live_mode_label);
            tvModeBadge.setBackgroundResource(R.drawable.bg_status_pill);
            btnFillDemo.setVisibility(View.GONE);
            tvDemoHint.setVisibility(View.GONE);
        }

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnFillDemo.setOnClickListener(v -> {
            etEmail.setText(Constants.DEMO_ADMIN_EMAIL);
            etPassword.setText(Constants.DEMO_ADMIN_PASSWORD);
            tilEmail.setError(null);
            tilPassword.setError(null);
            UiUtils.showSnackbar(rootView, "Demo admin credentials filled. Tap Sign In to continue.");
        });

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        findViewById(R.id.tvBackToCustomerLogin).setOnClickListener(v -> {
            Intent intent = new Intent(AdminLoginActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        String emailError = ValidationUtils.validateEmail(email);
        String passwordError = ValidationUtils.validatePassword(password);

        if (emailError != null) {
            tilEmail.setError(emailError);
            etEmail.requestFocus();
            return;
        }
        if (passwordError != null) {
            tilPassword.setError(passwordError);
            etPassword.requestFocus();
            return;
        }

        setLoading(true);
        adminProvider.getAuthRepository().login(email, password, new DataCallback<Admin>() {
            @Override
            public void onSuccess(Admin result) {
                setLoading(false);
                openDashboard();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void openDashboard() {
        Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnFillDemo.setEnabled(!loading);
    }
}
