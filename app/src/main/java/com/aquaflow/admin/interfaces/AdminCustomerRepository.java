package com.aquaflow.admin.interfaces;

import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;

import java.util.List;

public interface AdminCustomerRepository {
    void getAllCustomers(DataCallback<List<Customer>> callback);
    void updateCustomerActiveStatus(String customerId, boolean active, DataCallback<Customer> callback);
}
