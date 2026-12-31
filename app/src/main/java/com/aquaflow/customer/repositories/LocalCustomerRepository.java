package com.aquaflow.customer.repositories;

import com.aquaflow.customer.interfaces.CustomerRepository;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;

import java.util.Map;

public class LocalCustomerRepository implements CustomerRepository {

    private final LocalStorageHelper storage;

    public LocalCustomerRepository(LocalStorageHelper storage) {
        this.storage = storage;
    }

    @Override
    public void getCustomer(String customerId, DataCallback<Customer> callback) {
        Customer customer = storage.loadCustomers().get(customerId);
        if (customer != null) {
            callback.onSuccess(customer);
        } else {
            callback.onError("Customer profile not found.");
        }
    }

    @Override
    public void updateCustomer(Customer customer, DataCallback<Customer> callback) {
        if (customer == null || customer.getCustomerId() == null) {
            callback.onError("Invalid customer profile.");
            return;
        }
        Map<String, Customer> customers = storage.loadCustomers();
        customer.setUpdatedAt(System.currentTimeMillis());
        customers.put(customer.getCustomerId(), customer);
        storage.saveCustomers(customers);
        callback.onSuccess(customer);
    }
}
