package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private RepositoryProvider provider;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnFillDemo;
    private LinearProgressIndicator progressLogin;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        rootView = findViewById(R.id.loginRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnFillDemo = findViewById(R.id.btnFillDemo);
        progressLogin = findViewById(R.id.progressLogin);

        TextView tvModeBadge = findViewById(R.id.tvModeBadge);
        TextView tvDemoHint = findViewById(R.id.tvDemoCredentialsHint);
        if (provider.isDemoMode()) {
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
            etEmail.setText(Constants.DEMO_EMAIL);
            etPassword.setText(Constants.DEMO_PASSWORD);
            tilEmail.setError(null);
            tilPassword.setError(null);
            UiUtils.showSnackbar(rootView, "Demo credentials filled. Tap Sign In to continue.");
        });

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        findViewById(R.id.tvForgotPassword).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));

        findViewById(R.id.tvGoToRegister).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        findViewById(R.id.tvGoToAdminLogin).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this,
                        com.aquaflow.admin.activities.AdminLoginActivity.class)));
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
        provider.getAuthRepository().login(email, password, new DataCallback<Customer>() {
            @Override
            public void onSuccess(Customer result) {
                setLoading(false);
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }

    private void setLoading(boolean loading) {
        progressLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
        btnFillDemo.setEnabled(!loading);
    }
}
