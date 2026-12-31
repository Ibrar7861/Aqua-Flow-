package com.aquaflow.admin.repositories;

import android.os.Handler;
import android.os.Looper;

import com.aquaflow.admin.interfaces.AdminAuthRepository;
import com.aquaflow.admin.models.Admin;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.repositories.LocalStorageHelper;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.PasswordUtils;

import java.util.Locale;
import java.util.Map;

/**
 * Persistent Admin authentication repository with strict role verification.
 * Only accounts present under /admins and carrying role == "admin" can sign in.
 */
public class LocalAdminAuthRepository implements AdminAuthRepository {

    private final LocalStorageHelper storage;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public LocalAdminAuthRepository(LocalStorageHelper storage) {
        this.storage = storage;
        ensureDemoAdminSeeded();
    }

    private void ensureDemoAdminSeeded() {
        Map<String, Admin> admins = storage.loadAdmins();
        if (!admins.containsKey(Constants.DEMO_ADMIN_ID)) {
            Admin demoAdmin = new Admin(
                    Constants.DEMO_ADMIN_ID,
                    Constants.DEMO_ADMIN_NAME,
                    Constants.DEMO_ADMIN_EMAIL,
                    Constants.DEMO_ADMIN_PHONE,
                    "Operations Administrator",
                    System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            );
            admins.put(demoAdmin.getAdminId(), demoAdmin);
            storage.saveAdmins(admins);

            Map<String, String> hashes = storage.loadPasswordHashes();
            String emailKey = "admin:" + Constants.DEMO_ADMIN_EMAIL.toLowerCase(Locale.US);
            hashes.put(emailKey, PasswordUtils.hashPassword(Constants.DEMO_ADMIN_EMAIL, Constants.DEMO_ADMIN_PASSWORD));
            storage.savePasswordHashes(hashes);
        }
    }

    @Override
    public boolean isLoggedIn() {
        String id = storage.getSessionAdminId();
        if (id == null) return false;
        Admin admin = storage.loadAdmins().get(id);
        return admin != null && admin.isActive() && Constants.ROLE_ADMIN.equals(admin.getRole());
    }

    @Override
    public String getCurrentAdminId() {
        return storage.getSessionAdminId();
    }

    @Override
    public Admin getCurrentAdmin() {
        String id = storage.getSessionAdminId();
        if (id == null) return null;
        return storage.loadAdmins().get(id);
    }

    @Override
    public void login(String email, String password, DataCallback<Admin> callback) {
        mainHandler.postDelayed(() -> {
            String normalizedEmail = email.trim().toLowerCase(Locale.US);
            Map<String, Admin> admins = storage.loadAdmins();
            Map<String, String> hashes = storage.loadPasswordHashes();

            Admin matched = null;
            for (Admin a : admins.values()) {
                if (a.getEmail() != null && a.getEmail().trim().toLowerCase(Locale.US).equals(normalizedEmail)) {
                    matched = a;
                    break;
                }
            }

            if (matched == null) {
                // Check if user tried signing in with a customer account
                Map<String, Customer> customers = storage.loadCustomers();
                for (Customer c : customers.values()) {
                    if (c.getEmail() != null && c.getEmail().trim().toLowerCase(Locale.US).equals(normalizedEmail)) {
                        callback.onError("Access denied. This account does not have Administrator privileges.");
                        return;
                    }
                }
                callback.onError("No administrator account found with this email.");
                return;
            }

            if (!Constants.ROLE_ADMIN.equals(matched.getRole()) || !matched.isActive()) {
                callback.onError("Administrator account is inactive or lacks admin role.");
                return;
            }

            String storedHash = hashes.get("admin:" + normalizedEmail);
            if (!PasswordUtils.matches(normalizedEmail, password, storedHash)) {
                callback.onError("Incorrect administrator password.");
                return;
            }

            storage.setSessionAdminId(matched.getAdminId());
            callback.onSuccess(matched);
        }, 350);
    }

    @Override
    public void updateAdminProfile(Admin admin, DataCallback<Admin> callback) {
        if (admin == null || admin.getAdminId() == null) {
            callback.onError("Invalid administrator profile.");
            return;
        }
        Map<String, Admin> admins = storage.loadAdmins();
        admin.setUpdatedAt(System.currentTimeMillis());
        admins.put(admin.getAdminId(), admin);
        storage.saveAdmins(admins);
        callback.onSuccess(admin);
    }

    @Override
    public void logout() {
        storage.setSessionAdminId(null);
    }
}
