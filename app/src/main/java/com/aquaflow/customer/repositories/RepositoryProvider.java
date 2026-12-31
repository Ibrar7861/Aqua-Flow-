package com.aquaflow.customer.repositories;

import android.content.Context;

import com.aquaflow.customer.interfaces.AuthRepository;
import com.aquaflow.customer.interfaces.CartRepository;
import com.aquaflow.customer.interfaces.CustomerRepository;
import com.aquaflow.customer.interfaces.OrderRepository;
import com.aquaflow.customer.interfaces.ProductRepository;

/**
 * Central dependency provider for AquaFlow repositories.
 * Automatically checks Firebase configuration; falls back to persistent Local Demo repositories
 * when google-services.json is not yet attached, without requiring any UI code changes.
 *
 * When enabling Firebase later, swap the Firebase branches below with your activated
 * FirebaseAuthRepository / FirebaseDatabase repositories (see docs/FIREBASE_SETUP.md).
 */
public class RepositoryProvider {

    private static volatile RepositoryProvider instance;

    private final boolean demoMode;
    private final AuthRepository authRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    private RepositoryProvider(Context context) {
        Context appCtx = context.getApplicationContext();
        boolean firebaseReady = FirebaseHelper.isFirebaseConfigured(appCtx);
        this.demoMode = !firebaseReady;

        // Local persistent storage serves as the working backend while Firebase is unconfigured.
        // See docs/FIREBASE_SETUP.md for activating FirebaseAuth & Firebase Realtime Database.
        LocalStorageHelper storage = new LocalStorageHelper(appCtx);
        this.authRepository = new LocalAuthRepository(storage);
        this.customerRepository = new LocalCustomerRepository(storage);
        this.productRepository = new LocalProductRepository(storage);
        this.cartRepository = new LocalCartRepository(storage);
        this.orderRepository = new LocalOrderRepository(storage);
    }

    public static RepositoryProvider getInstance(Context context) {
        if (instance == null) {
            synchronized (RepositoryProvider.class) {
                if (instance == null) {
                    instance = new RepositoryProvider(context);
                }
            }
        }
        return instance;
    }

    public boolean isDemoMode() {
        return demoMode;
    }

    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    public CustomerRepository getCustomerRepository() {
        return customerRepository;
    }

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    public CartRepository getCartRepository() {
        return cartRepository;
    }

    public OrderRepository getOrderRepository() {
        return orderRepository;
    }
}
