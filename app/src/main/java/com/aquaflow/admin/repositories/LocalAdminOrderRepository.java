package com.aquaflow.admin.repositories;

import com.aquaflow.admin.interfaces.AdminOrderRepository;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.customer.interfaces.DataCallback;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.repositories.LocalStorageHelper;
import com.aquaflow.customer.utils.Constants;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Admin Order repository reading & updating the shared /orders records in LocalStorageHelper.
 * Guarantees no duplicate order records are ever created; all updates happen in place by orderId
 * so Customer screens immediately reflect Admin confirmations, rejections, and rider assignments.
 */
public class LocalAdminOrderRepository implements AdminOrderRepository {

    private final LocalStorageHelper storage;

    public LocalAdminOrderRepository(LocalStorageHelper storage) {
        this.storage = storage;
        seedAdditionalAdminDemoDataOnce();
    }

    /**
     * Seeds realistic sample customers and orders (Pending, Confirmed, Delivered) once
     * so Admin dashboards, filters, and rider assignment can be tested immediately
     * without duplicating or overwriting existing Customer Module demo orders.
     */
    private void seedAdditionalAdminDemoDataOnce() {
        if (storage.isAdminSeeded()) return;

        long now = System.currentTimeMillis();
        Map<String, Customer> customers = storage.loadCustomers();
        if (!customers.containsKey("cust_demo_002")) {
            customers.put("cust_demo_002", new Customer(
                    "cust_demo_002",
                    "Zara Tariq",
                    "zara.tariq@example.com",
                    "0321-8899441",
                    "Apartment 4-C, DHA Phase 5, Lahore",
                    now - (5L * 24 * 60 * 60 * 1000)
            ));
        }
        if (!customers.containsKey("cust_demo_003")) {
            customers.put("cust_demo_003", new Customer(
                    "cust_demo_003",
                    "Hassan Ali",
                    "hassan.ali@example.com",
                    "0334-5566112",
                    "House 88, Block K, Model Town, Lahore",
                    now - (3L * 24 * 60 * 60 * 1000)
            ));
        }
        storage.saveCustomers(customers);

        List<Order> orders = storage.loadAllOrders();
        addIfMissing(orders, buildSamplePendingOrder(now));
        addIfMissing(orders, buildSampleConfirmedOrder(now));
        addIfMissing(orders, buildSampleDeliveredOrder(now));
        storage.saveAllOrders(orders);
        storage.setAdminSeeded(true);
    }

    private void addIfMissing(List<Order> list, Order candidate) {
        for (Order existing : list) {
            if (candidate.getOrderId().equals(existing.getOrderId())) {
                return;
            }
        }
        list.add(candidate);
    }

    private Order buildSamplePendingOrder(long now) {
        Order o = new Order();
        o.setOrderId("AQF-20261231-2104");
        o.setCustomerId("cust_demo_002");
        o.setCustomerName("Zara Tariq");
        o.setCustomerPhone("0321-8899441");
        o.setDeliveryAddress("Apartment 4-C, DHA Phase 5, Lahore");
        o.setDeliverySlot(Constants.SLOT_ASAP);
        o.setDeliveryNotes("Call at gate on arrival.");
        o.setPaymentMethod(Constants.PAYMENT_COD);
        o.setPaymentStatus(Constants.PAYMENT_STATUS_UNPAID);
        o.setOrderStatus(OrderStatus.PENDING);
        o.setItems(Arrays.asList(
                new OrderItem("prod_19l", "19L Water Bottle", "19 Litres • Dispenser Jar", 320, 4, "img_bottle_19l"),
                new OrderItem("prod_500ml_case", "500ml Water Pack", "12 Bottles × 500ml", 480, 1, "img_pack_500ml")
        ));
        o.setSubtotalPkr(1760);
        o.setDeliveryFeePkr(0);
        o.setTotalAmountPkr(1760);
        o.setCreatedAt(now - (15L * 60 * 1000));
        o.setUpdatedAt(now - (15L * 60 * 1000));
        return o;
    }

    private Order buildSampleConfirmedOrder(long now) {
        Order o = new Order();
        o.setOrderId("AQF-20261231-1988");
        o.setCustomerId("cust_demo_003");
        o.setCustomerName("Hassan Ali");
        o.setCustomerPhone("0334-5566112");
        o.setDeliveryAddress("House 88, Block K, Model Town, Lahore");
        o.setDeliverySlot(Constants.SLOT_AFTERNOON);
        o.setDeliveryNotes("");
        o.setPaymentMethod(Constants.PAYMENT_COD);
        o.setPaymentStatus(Constants.PAYMENT_STATUS_UNPAID);
        o.setOrderStatus(OrderStatus.CONFIRMED);
        o.setItems(Collections.singletonList(
                new OrderItem("prod_330ml_case", "330ml Event Case", "24 Bottles × 330ml", 720, 2, "img_pack_330ml")
        ));
        o.setSubtotalPkr(1440);
        o.setDeliveryFeePkr(100);
        o.setTotalAmountPkr(1540);
        o.setAssignedByAdminId(Constants.DEMO_ADMIN_ID);
        o.setCreatedAt(now - (90L * 60 * 1000));
        o.setUpdatedAt(now - (55L * 60 * 1000));
        return o;
    }

    private Order buildSampleDeliveredOrder(long now) {
        Order o = new Order();
        o.setOrderId("AQF-20261229-0752");
        o.setCustomerId("cust_demo_002");
        o.setCustomerName("Zara Tariq");
        o.setCustomerPhone("0321-8899441");
        o.setDeliveryAddress("Apartment 4-C, DHA Phase 5, Lahore");
        o.setDeliverySlot(Constants.SLOT_EVENING);
        o.setDeliveryNotes("");
        o.setPaymentMethod(Constants.PAYMENT_COD);
        o.setPaymentStatus(Constants.PAYMENT_STATUS_PAID);
        o.setOrderStatus(OrderStatus.DELIVERED);
        o.setItems(Collections.singletonList(
                new OrderItem("prod_1_5l_pack", "1.5L Water Pack", "6 Bottles × 1.5 Litres", 540, 3, "img_pack_1_5l")
        ));
        o.setSubtotalPkr(1620);
        o.setDeliveryFeePkr(0);
        o.setTotalAmountPkr(1620);
        o.setAssignedRiderId("rider_demo_09");
        o.setAssignedRiderName("Hamza Tariq");
        o.setAssignedRiderPhone("0301-4455778");
        o.setAssignedByAdminId(Constants.DEMO_ADMIN_ID);
        o.setCreatedAt(now - (2L * 24 * 60 * 60 * 1000));
        o.setAssignedAt(now - (2L * 24 * 60 * 60 * 1000) + (20L * 60 * 1000));
        o.setDeliveredAt(now - (2L * 24 * 60 * 60 * 1000) + (65L * 60 * 1000));
        o.setUpdatedAt(o.getDeliveredAt());
        return o;
    }

    @Override
    public void getAllOrders(DataCallback<List<Order>> callback) {
        List<Order> all = storage.loadAllOrders();
        Collections.sort(all, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        callback.onSuccess(all);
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
    public void confirmOrder(String orderId, String adminId, DataCallback<Order> callback) {
        List<Order> all = storage.loadAllOrders();
        for (Order o : all) {
            if (o.getOrderId() != null && o.getOrderId().equals(orderId)) {
                if (!OrderStatus.PENDING.equals(o.getOrderStatus())) {
                    callback.onError("Only Pending orders can be confirmed.");
                    return;
                }
                long now = System.currentTimeMillis();
                o.setOrderStatus(OrderStatus.CONFIRMED);
                o.setAssignedByAdminId(adminId != null ? adminId : "");
                o.setUpdatedAt(now);
                storage.saveAllOrders(all);
                callback.onSuccess(o);
                return;
            }
        }
        callback.onError("Order not found.");
    }

    @Override
    public void rejectOrder(String orderId, String adminId, String reason, DataCallback<Order> callback) {
        List<Order> all = storage.loadAllOrders();
        for (Order o : all) {
            if (o.getOrderId() != null && o.getOrderId().equals(orderId)) {
                if (!OrderStatus.PENDING.equals(o.getOrderStatus())
                        && !OrderStatus.CONFIRMED.equals(o.getOrderStatus())) {
                    callback.onError("Orders already dispatched or completed cannot be rejected.");
                    return;
                }
                long now = System.currentTimeMillis();
                o.setOrderStatus(OrderStatus.CANCELLED);
                o.setCancelledAt(now);
                o.setUpdatedAt(now);
                o.setAssignedByAdminId(adminId != null ? adminId : "");
                o.setCancellationReason(reason != null && !reason.trim().isEmpty()
                        ? reason.trim()
                        : "Rejected by AquaFlow Admin");
                storage.saveAllOrders(all);
                callback.onSuccess(o);
                return;
            }
        }
        callback.onError("Order not found.");
    }

    @Override
    public void assignRider(String orderId, Rider rider, String adminId, DataCallback<Order> callback) {
        if (rider == null || rider.getRiderId() == null) {
            callback.onError("Please select a valid delivery rider.");
            return;
        }
        List<Order> all = storage.loadAllOrders();
        for (Order o : all) {
            if (o.getOrderId() != null && o.getOrderId().equals(orderId)) {
                if (!OrderStatus.CONFIRMED.equals(o.getOrderStatus())
                        && !OrderStatus.ASSIGNED_TO_RIDER.equals(o.getOrderStatus())) {
                    callback.onError("Order must be Confirmed before assigning a rider.");
                    return;
                }
                long now = System.currentTimeMillis();
                o.setAssignedRiderId(rider.getRiderId());
                o.setAssignedRiderName(rider.getFullName());
                o.setAssignedRiderPhone(rider.getPhone());
                o.setAssignedByAdminId(adminId != null ? adminId : "");
                o.setAssignedAt(now);
                o.setUpdatedAt(now);
                o.setOrderStatus(OrderStatus.ASSIGNED_TO_RIDER);
                storage.saveAllOrders(all);
                callback.onSuccess(o);
                return;
            }
        }
        callback.onError("Order not found.");
    }
}
