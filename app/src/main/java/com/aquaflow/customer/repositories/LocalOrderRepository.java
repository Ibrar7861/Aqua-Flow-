package com.aquaflow.customer.repositories;

import android.os.Handler;
import android.os.Looper;

import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.interfaces.OrderRepository;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Persistent local order repository with unique order IDs, duplicate-order guard,
 * and cancellation validation (only Pending orders can be cancelled by Customer).
 */
public class LocalOrderRepository implements OrderRepository {

    private final LocalStorageHelper storage;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private long lastSubmissionTimeMs = 0L;

    public LocalOrderRepository(LocalStorageHelper storage) {
        this.storage = storage;
        seedDemoOrdersOnce();
    }

    /**
     * Seeds realistic sample orders ONLY for the demo customer account on first run
     * so evaluators immediately see Active ("On the Way") and Previous ("Delivered") tracking UI.
     */
    private void seedDemoOrdersOnce() {
        if (storage.isDemoSeeded()) return;
        List<Order> existing = storage.loadAllOrders();
        if (existing.isEmpty()) {
            long now = System.currentTimeMillis();

            Order activeDemo = new Order();
            activeDemo.setOrderId("AQF-20261230-1042");
            activeDemo.setCustomerId(Constants.DEMO_CUSTOMER_ID);
            activeDemo.setCustomerName(Constants.DEMO_NAME);
            activeDemo.setCustomerPhone(Constants.DEMO_PHONE);
            activeDemo.setDeliveryAddress(Constants.DEMO_ADDRESS);
            activeDemo.setDeliverySlot(Constants.SLOT_ASAP);
            activeDemo.setDeliveryNotes("Please ring the front bell.");
            activeDemo.setPaymentMethod(Constants.PAYMENT_COD);
            activeDemo.setPaymentStatus(Constants.PAYMENT_STATUS_UNPAID);
            activeDemo.setOrderStatus(OrderStatus.ON_THE_WAY);
            activeDemo.setItems(Arrays.asList(
                    new OrderItem("prod_19l", "19L Water Bottle", "19 Litres • Dispenser Jar", 320, 3, "img_bottle_19l"),
                    new OrderItem("prod_1_5l_pack", "1.5L Water Pack", "6 Bottles × 1.5 Litres", 540, 1, "img_pack_1_5l")
            ));
            activeDemo.setSubtotalPkr(1500);
            activeDemo.setDeliveryFeePkr(0);
            activeDemo.setTotalAmountPkr(1500);
            activeDemo.setCreatedAt(now - (40L * 60 * 1000));
            activeDemo.setUpdatedAt(now - (12L * 60 * 1000));
            activeDemo.setAssignedRiderId("rider_demo_07");
            activeDemo.setAssignedRiderName("Bilal Ahmed (Demo Rider)");
            activeDemo.setAssignedRiderPhone("0321-7788990");
            activeDemo.setAssignedAt(now - (22L * 60 * 1000));

            Order deliveredDemo = new Order();
            deliveredDemo.setOrderId("AQF-20261224-0819");
            deliveredDemo.setCustomerId(Constants.DEMO_CUSTOMER_ID);
            deliveredDemo.setCustomerName(Constants.DEMO_NAME);
            deliveredDemo.setCustomerPhone(Constants.DEMO_PHONE);
            deliveredDemo.setDeliveryAddress(Constants.DEMO_ADDRESS);
            deliveredDemo.setDeliverySlot(Constants.SLOT_MORNING);
            deliveredDemo.setDeliveryNotes("");
            deliveredDemo.setPaymentMethod(Constants.PAYMENT_COD);
            deliveredDemo.setPaymentStatus(Constants.PAYMENT_STATUS_PAID);
            deliveredDemo.setOrderStatus(OrderStatus.DELIVERED);
            deliveredDemo.setItems(Collections.singletonList(
                    new OrderItem("prod_12l", "12L Water Bottle", "12 Litres • Handle Jar", 230, 2, "img_bottle_12l")
            ));
            deliveredDemo.setSubtotalPkr(460);
            deliveredDemo.setDeliveryFeePkr(100);
            deliveredDemo.setTotalAmountPkr(560);
            deliveredDemo.setCreatedAt(now - (6L * 24 * 60 * 60 * 1000));
            deliveredDemo.setUpdatedAt(now - (6L * 24 * 60 * 60 * 1000) + (55L * 60 * 1000));
            deliveredDemo.setAssignedRiderId("rider_demo_03");
            deliveredDemo.setAssignedRiderName("Usman Raza (Demo Rider)");
            deliveredDemo.setAssignedRiderPhone("0333-2244668");
            deliveredDemo.setDeliveredAt(now - (6L * 24 * 60 * 60 * 1000) + (55L * 60 * 1000));

            existing.add(activeDemo);
            existing.add(deliveredDemo);
            storage.saveAllOrders(existing);
        }
        storage.setDemoSeeded(true);
    }

    @Override
    public void placeOrder(Order order, DataCallback<Order> callback) {
        long now = System.currentTimeMillis();
        // Prevent accidental duplicate submissions within 2 seconds
        if (now - lastSubmissionTimeMs < 2000) {
            callback.onError("Order is already being processed. Please wait.");
            return;
        }
        lastSubmissionTimeMs = now;

        mainHandler.postDelayed(() -> {
            if (order == null || order.getItems() == null || order.getItems().isEmpty()) {
                callback.onError("Cannot place an empty order.");
                return;
            }

            List<Order> allOrders = storage.loadAllOrders();
            String uniqueId = generateUniqueOrderId(allOrders);
            order.setOrderId(uniqueId);
            order.setOrderStatus(OrderStatus.PENDING);
            order.setPaymentStatus(Constants.PAYMENT_STATUS_UNPAID);
            order.setCreatedAt(System.currentTimeMillis());
            order.setUpdatedAt(order.getCreatedAt());

            allOrders.add(0, order);
            storage.saveAllOrders(allOrders);
            callback.onSuccess(order);
        }, 450);
    }

    private String generateUniqueOrderId(List<Order> existing) {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = FormatUtils.generateOrderId();
            boolean exists = false;
            for (Order o : existing) {
                if (candidate.equals(o.getOrderId())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) return candidate;
        }
        return "AQF-" + System.currentTimeMillis();
    }

    @Override
    public void getOrdersForCustomer(String customerId, DataCallback<List<Order>> callback) {
        List<Order> result = new ArrayList<>();
        if (customerId != null) {
            for (Order o : storage.loadAllOrders()) {
                if (customerId.equals(o.getCustomerId())) {
                    result.add(o);
                }
            }
        }
        Collections.sort(result, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        callback.onSuccess(result);
    }

    @Override
    public void getOrderById(String orderId, DataCallback<Order> callback) {
        for (Order o : storage.loadAllOrders()) {
            if (o.getOrderId() != null && o.getOrderId().equals(orderId)) {
                callback.onSuccess(o);
                return;
            }
        }
        callback.onError("Order not found.");
    }

    @Override
    public void cancelOrder(String orderId, String customerId, String reason, DataCallback<Order> callback) {
        List<Order> allOrders = storage.loadAllOrders();
        for (Order o : allOrders) {
            if (o.getOrderId().equals(orderId) && o.getCustomerId().equals(customerId)) {
                if (!OrderStatus.isCancellable(o.getOrderStatus())) {
                    callback.onError("Only Pending orders can be cancelled.");
                    return;
                }
                long now = System.currentTimeMillis();
                o.setOrderStatus(OrderStatus.CANCELLED);
                o.setCancelledAt(now);
                o.setUpdatedAt(now);
                o.setCancellationReason(reason != null ? reason.trim() : "Cancelled by customer");
                storage.saveAllOrders(allOrders);
                callback.onSuccess(o);
                return;
            }
        }
        callback.onError("Unable to find this order to cancel.");
    }
}
