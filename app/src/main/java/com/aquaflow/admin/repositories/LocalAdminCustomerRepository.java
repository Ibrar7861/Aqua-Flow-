package com.aquaflow.admin.repositories;

import com.aquaflow.admin.interfaces.AdminCustomerRepository;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.repositories.LocalStorageHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Admin repository for inspecting registered AquaFlow customers under /customers/{customerId}.
 */
public class LocalAdminCustomerRepository implements AdminCustomerRepository {

    private final LocalStorageHelper storage;

    public LocalAdminCustomerRepository(LocalStorageHelper storage) {
        this.storage = storage;
    }

    @Override
    public void getAllCustomers(DataCallback<List<Customer>> callback) {
        Map<String, Customer> map = storage.loadCustomers();
        List<Customer> list = new ArrayList<>(map.values());
        Collections.sort(list, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        callback.onSuccess(list);
    }

    @Override
    public void updateCustomerActiveStatus(String customerId, boolean active, DataCallback<Customer> callback) {
        Map<String, Customer> map = storage.loadCustomers();
        Customer customer = map.get(customerId);
        if (customer == null) {
            callback.onError("Customer not found.");
            return;
        }
        customer.setActive(active);
        customer.setUpdatedAt(System.currentTimeMillis());
        map.put(customerId, customer);
        storage.saveCustomers(map);
        callback.onSuccess(customer);
    }
}
