package com.aquaflow.customer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.aquaflow.customer.R;
import com.aquaflow.customer.repositories.RepositoryProvider;
import com.aquaflow.customer.utils.UiUtils;

/**
 * Branded splash screen with animated water drop emblem.
 * Checks persistent authentication state and navigates to Home or Login.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1600L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigateRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        UiUtils.applySystemBarInsets(findViewById(R.id.splashRoot));

        LinearLayout logoContainer = findViewById(R.id.splashLogoContainer);
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.splash_fade_scale);
        logoContainer.startAnimation(anim);

        // Pre-warm repositories (seeds demo account/orders on first launch if in Demo Mode)
        RepositoryProvider provider = RepositoryProvider.getInstance(this);

        navigateRunnable = () -> {
            Intent target = provider.getAuthRepository().isLoggedIn()
                    ? new Intent(SplashActivity.this, HomeActivity.class)
                    : new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(target);
            finish();
        };
        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (navigateRunnable != null) {
            handler.removeCallbacks(navigateRunnable);
        }
    }
}
