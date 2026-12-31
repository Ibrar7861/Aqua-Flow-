package com.aquaflow.customer.repositories;

import android.os.Handler;
import android.os.Looper;

import com.aquaflow.customer.interfaces.AuthRepository;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.PasswordUtils;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Local persistent implementation of AuthRepository used when Firebase is not configured.
 * Seeds a demo customer account (demo@aquaflow.pk / Aqua@123) for immediate testing.
 */
public class LocalAuthRepository implements AuthRepository {

    private final LocalStorageHelper storage;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public LocalAuthRepository(LocalStorageHelper storage) {
        this.storage = storage;
        ensureDemoAccountSeeded();
    }

    private void ensureDemoAccountSeeded() {
        Map<String, Customer> customers = storage.loadCustomers();
        if (!customers.containsKey(Constants.DEMO_CUSTOMER_ID)) {
            Customer demo = new Customer(
                    Constants.DEMO_CUSTOMER_ID,
                    Constants.DEMO_NAME,
                    Constants.DEMO_EMAIL,
                    Constants.DEMO_PHONE,
                    Constants.DEMO_ADDRESS,
                    System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)
            );
            customers.put(demo.getCustomerId(), demo);
            storage.saveCustomers(customers);

            Map<String, String> hashes = storage.loadPasswordHashes();
            hashes.put(Constants.DEMO_EMAIL.toLowerCase(Locale.US),
                    PasswordUtils.hashPassword(Constants.DEMO_EMAIL, Constants.DEMO_PASSWORD));
            storage.savePasswordHashes(hashes);
        }
    }

    @Override
    public boolean isLoggedIn() {
        String id = storage.getSessionCustomerId();
        return id != null && storage.loadCustomers().containsKey(id);
    }

    @Override
    public String getCurrentCustomerId() {
        return storage.getSessionCustomerId();
    }

    @Override
    public Customer getCurrentCustomer() {
        String id = storage.getSessionCustomerId();
        if (id == null) return null;
        return storage.loadCustomers().get(id);
    }

    @Override
    public void login(String email, String password, DataCallback<Customer> callback) {
        mainHandler.postDelayed(() -> {
            String normalizedEmail = email.trim().toLowerCase(Locale.US);
            Map<String, Customer> customers = storage.loadCustomers();
            Map<String, String> hashes = storage.loadPasswordHashes();

            Customer matched = null;
            for (Customer c : customers.values()) {
                if (c.getEmail() != null && c.getEmail().trim().toLowerCase(Locale.US).equals(normalizedEmail)) {
                    matched = c;
                    break;
                }
            }

            if (matched == null) {
                callback.onError("No account found with this email address.");
                return;
            }

            String storedHash = hashes.get(normalizedEmail);
            if (!PasswordUtils.matches(normalizedEmail, password, storedHash)) {
                callback.onError("Incorrect password. Please try again.");
                return;
            }

            storage.setSessionCustomerId(matched.getCustomerId());
            callback.onSuccess(matched);
        }, 350);
    }

    @Override
    public void register(String fullName, String email, String phone, String address,
                         String password, DataCallback<Customer> callback) {
        mainHandler.postDelayed(() -> {
            String normalizedEmail = email.trim().toLowerCase(Locale.US);
            Map<String, Customer> customers = storage.loadCustomers();

            for (Customer c : customers.values()) {
                if (c.getEmail() != null && c.getEmail().trim().toLowerCase(Locale.US).equals(normalizedEmail)) {
                    callback.onError("An account with this email already exists.");
                    return;
                }
            }

            String customerId = "cust_" + UUID.randomUUID().toString().substring(0, 8);
            Customer newCustomer = new Customer(
                    customerId,
                    fullName.trim(),
                    normalizedEmail,
                    phone.trim(),
                    address.trim(),
                    System.currentTimeMillis()
            );

            customers.put(customerId, newCustomer);
            storage.saveCustomers(customers);

            Map<String, String> hashes = storage.loadPasswordHashes();
            hashes.put(normalizedEmail, PasswordUtils.hashPassword(normalizedEmail, password));
            storage.savePasswordHashes(hashes);

            storage.setSessionCustomerId(customerId);
            callback.onSuccess(newCustomer);
        }, 400);
    }

    @Override
    public void sendPasswordReset(String email, DataCallback<String> callback) {
        mainHandler.postDelayed(() -> {
            String normalizedEmail = email.trim().toLowerCase(Locale.US);
            Map<String, Customer> customers = storage.loadCustomers();
            boolean exists = false;
            for (Customer c : customers.values()) {
                if (c.getEmail() != null && c.getEmail().trim().toLowerCase(Locale.US).equals(normalizedEmail)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                callback.onError("No account is registered with this email.");
                return;
            }
            callback.onSuccess("Demo Mode: Password reset request recorded for " + normalizedEmail
                    + ". Connect Firebase Auth to send real reset emails.");
        }, 350);
    }

    @Override
    public void logout() {
        storage.setSessionCustomerId(null);
    }
}
