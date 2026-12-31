package com.aquaflow.customer.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.customer.R;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.UiUtils;
import com.aquaflow.customer.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private RepositoryProvider provider;
    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialButton btnSendReset;
    private LinearProgressIndicator progressReset;
    private TextView tvFeedback;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        rootView = findViewById(R.id.forgotRoot);
        UiUtils.applySystemBarInsets(rootView);

        provider = RepositoryProvider.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        btnSendReset = findViewById(R.id.btnSendReset);
        progressReset = findViewById(R.id.progressReset);
        tvFeedback = findViewById(R.id.tvResetFeedback);

        btnSendReset.setOnClickListener(v -> sendResetRequest());
        findViewById(R.id.btnBackToLogin).setOnClickListener(v -> finish());
    }

    private void sendResetRequest() {
        tilEmail.setError(null);
        tvFeedback.setVisibility(View.GONE);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String err = ValidationUtils.validateEmail(email);
        if (err != null) {
            tilEmail.setError(err);
            return;
        }

        progressReset.setVisibility(View.VISIBLE);
        btnSendReset.setEnabled(false);

        provider.getAuthRepository().sendPasswordReset(email, new DataCallback<String>() {
            @Override
            public void onSuccess(String message) {
                progressReset.setVisibility(View.GONE);
                btnSendReset.setEnabled(true);
                tvFeedback.setText(message);
                tvFeedback.setVisibility(View.VISIBLE);
            }

            @Override
            public void onError(String message) {
                progressReset.setVisibility(View.GONE);
                btnSendReset.setEnabled(true);
                UiUtils.showSnackbar(rootView, message);
            }
        });
    }
}
