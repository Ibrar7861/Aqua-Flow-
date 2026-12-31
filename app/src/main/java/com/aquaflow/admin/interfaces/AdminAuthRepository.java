package com.aquaflow.admin.interfaces;

import com.aquaflow.admin.models.Admin;
import com.aquaflow.customer.interfaces.DataCallback;

public interface AdminAuthRepository {
    boolean isLoggedIn();
    String getCurrentAdminId();
    Admin getCurrentAdmin();
    void login(String email, String password, DataCallback<Admin> callback);
    void updateAdminProfile(Admin admin, DataCallback<Admin> callback);
    void logout();
}
