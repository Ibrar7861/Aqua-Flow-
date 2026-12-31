package com.aquaflow.admin.repositories;

import android.content.Context;

import com.aquaflow.admin.interfaces.AdminAuthRepository;
import com.aquaflow.admin.interfaces.AdminCustomerRepository;
import com.aquaflow.admin.interfaces.AdminOrderRepository;
import com.aquaflow.admin.interfaces.AdminProductRepository;
import com.aquaflow.admin.interfaces.AdminRiderRepository;
import com.aquaflow.customer.repositories.FirebaseHelper;
import com.aquaflow.customer.repositories.LocalStorageHelper;

/**
 * Central dependency provider for AquaFlow Admin Module repositories.
 * Mirrors RepositoryProvider so Firebase implementations can be swapped in cleanly
 * without modifying any Admin Activity or XML layout.
 */
public class AdminRepositoryProvider {

    private static volatile AdminRepositoryProvider instance;

    private final boolean demoMode;
    private final AdminAuthRepository authRepository;
    private final AdminOrderRepository orderRepository;
    private final AdminRiderRepository riderRepository;
    private final AdminProductRepository productRepository;
    private final AdminCustomerRepository customerRepository;

    private AdminRepositoryProvider(Context context) {
        Context appCtx = context.getApplicationContext();
        boolean firebaseReady = FirebaseHelper.isFirebaseConfigured(appCtx);
        this.demoMode = !firebaseReady;

        LocalStorageHelper storage = new LocalStorageHelper(appCtx);
        this.authRepository = new LocalAdminAuthRepository(storage);
        this.orderRepository = new LocalAdminOrderRepository(storage);
        this.riderRepository = new LocalAdminRiderRepository(storage);
        this.productRepository = new LocalAdminProductRepository(storage);
        this.customerRepository = new LocalAdminCustomerRepository(storage);
    }

    public static AdminRepositoryProvider getInstance(Context context) {
        if (instance == null) {
            synchronized (AdminRepositoryProvider.class) {
                if (instance == null) {
                    instance = new AdminRepositoryProvider(context);
                }
            }
        }
        return instance;
    }

    public boolean isDemoMode() {
        return demoMode;
    }

    public AdminAuthRepository getAuthRepository() {
        return authRepository;
    }

    public AdminOrderRepository getOrderRepository() {
        return orderRepository;
    }

    public AdminRiderRepository getRiderRepository() {
        return riderRepository;
    }

    public AdminProductRepository getProductRepository() {
        return productRepository;
    }

    public AdminCustomerRepository getCustomerRepository() {
        return customerRepository;
    }
}
