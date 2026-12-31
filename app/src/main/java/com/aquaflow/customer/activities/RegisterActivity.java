package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private RepositoryProvider provider;
    private TextInputLayout tilName, tilEmail, tilPhone, tilAddress, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPhone, etAddress, etPassword, etConfirm;
    private MaterialButton btnRegister;
    private LinearProgressIndicator progressRegister;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        rootView = findViewById(R.id.registerRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilName = findViewById(R.id.tilFullName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilAddress = findViewById(R.id.tilAddress);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirm = findViewById(R.id.tilConfirmPassword);

        etName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        progressRegister = findViewById(R.id.progressRegister);

        btnRegister.setOnClickListener(v -> attemptRegistration());
        findViewById(R.id.tvGoToLogin).setOnClickListener(v -> finish());
    }

    private void attemptRegistration() {
        clearErrors();

        String name = getText(etName);
        String email = getText(etEmail);
        String phone = getText(etPhone);
        String address = getText(etAddress);
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString() : "";

        boolean valid = true;
        String err;

        if ((err = ValidationUtils.validateName(name)) != null) {
            tilName.setError(err);
            valid = false;
        }
        if ((err = ValidationUtils.validateEmail(email)) != null) {
            tilEmail.setError(err);
            valid = false;
        }
        if ((err = ValidationUtils.validatePhone(phone)) != null) {
            tilPhone.setError(err);
            valid = false;
        }
        if ((err = ValidationUtils.validateAddress(address)) != null) {
            tilAddress.setError(err);
            valid = false;
        }
        if ((err = ValidationUtils.validatePassword(password)) != null) {
            tilPassword.setError(err);
            valid = false;
        }
        if ((err = ValidationUtils.validateConfirmPassword(password, confirm)) != null) {
            tilConfirm.setError(err);
            valid = false;
        }

        if (!valid) return;

        setLoading(true);
        provider.getAuthRepository().register(name, email, phone, address, password,
                new DataCallback<Customer>() {
                    @Override
                    public void onSuccess(Customer result) {
                        setLoading(false);
                        UiUtils.showToast(RegisterActivity.this,
                                "Welcome to AquaFlow, " + result.getFullName() + "!");
                        Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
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

    private void clearErrors() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilAddress.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void setLoading(boolean loading) {
        progressRegister.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}
