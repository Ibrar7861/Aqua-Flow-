package com.aquaflow.customer.interfaces;

import com.aquaflow.customer.models.Customer;

public interface AuthRepository {
    boolean isLoggedIn();
    String getCurrentCustomerId();
    Customer getCurrentCustomer();
    void login(String email, String password, DataCallback<Customer> callback);
    void register(String fullName, String email, String phone, String address,
                  String password, DataCallback<Customer> callback);
    void sendPasswordReset(String email, DataCallback<String> callback);
    void logout();
}
