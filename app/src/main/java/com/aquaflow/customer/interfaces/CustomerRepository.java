package com.aquaflow.customer.interfaces;

import com.aquaflow.customer.models.Customer;

public interface CustomerRepository {
    void getCustomer(String customerId, DataCallback<Customer> callback);
    void updateCustomer(Customer customer, DataCallback<Customer> callback);
}
