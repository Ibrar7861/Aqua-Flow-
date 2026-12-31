package com.aquaflow.customer.interfaces;

import com.aquaflow.customer.models.Order;
import java.util.List;

public interface OrderRepository {
    void placeOrder(Order order, DataCallback<Order> callback);
    void getOrdersForCustomer(String customerId, DataCallback<List<Order>> callback);
    void getOrderById(String orderId, DataCallback<Order> callback);
    void cancelOrder(String orderId, String customerId, String reason, DataCallback<Order> callback);
}
