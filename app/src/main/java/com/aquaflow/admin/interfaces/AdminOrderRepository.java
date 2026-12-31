package com.aquaflow.admin.interfaces;

import com.aquaflow.admin.models.Rider;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Order;

import java.util.List;

public interface AdminOrderRepository {
    void getAllOrders(DataCallback<List<Order>> callback);
    void getOrderById(String orderId, DataCallback<Order> callback);
    void confirmOrder(String orderId, String adminId, DataCallback<Order> callback);
    void rejectOrder(String orderId, String adminId, String reason, DataCallback<Order> callback);
    void assignRider(String orderId, Rider rider, String adminId, DataCallback<Order> callback);
}
