package com.aquaflow.customer.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Full Order record stored under /orders/{orderId} in Firebase Realtime Database.
 * Includes reserved fields for future Admin and Delivery Rider modules so they can
 * accept orders, assign riders, and update delivery status without schema migration.
 */
public class Order implements Serializable {

    // Core customer & order fields
    private String orderId;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;
    private String deliverySlot;
    private String deliveryNotes;

    // Payment & totals
    private String paymentMethod; // e.g. "Cash on Delivery"
    private String paymentStatus; // "Unpaid" | "Paid"
    private double subtotalPkr;
    private double deliveryFeePkr;
    private double totalAmountPkr;

    // Lifecycle & timestamps
    private String orderStatus; // OrderStatus constants
    private long createdAt;
    private long updatedAt;
    private List<OrderItem> items;

    // Reserved for future Admin & Delivery Rider Modules
    private String assignedRiderId;
    private String assignedRiderName;
    private String assignedRiderPhone;
    private String assignedByAdminId;
    private long assignedAt;
    private long deliveredAt;
    private long cancelledAt;
    private String cancellationReason;

    public Order() {
        this.items = new ArrayList<>();
        this.paymentMethod = "Cash on Delivery";
        this.paymentStatus = "Unpaid";
        this.orderStatus = OrderStatus.PENDING;
        this.assignedRiderId = "";
        this.assignedRiderName = "";
        this.assignedRiderPhone = "";
        this.assignedByAdminId = "";
        this.cancellationReason = "";
    }

    public int getTotalItemCount() {
        if (items == null) return 0;
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public String getItemsSummary() {
        if (items == null || items.isEmpty()) return "No items";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            if (i > 0) sb.append(", ");
            sb.append(item.getQuantity()).append("× ").append(item.getProductName());
        }
        return sb.toString();
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliverySlot() {
        return deliverySlot;
    }

    public void setDeliverySlot(String deliverySlot) {
        this.deliverySlot = deliverySlot;
    }

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public double getSubtotalPkr() {
        return subtotalPkr;
    }

    public void setSubtotalPkr(double subtotalPkr) {
        this.subtotalPkr = subtotalPkr;
    }

    public double getDeliveryFeePkr() {
        return deliveryFeePkr;
    }

    public void setDeliveryFeePkr(double deliveryFeePkr) {
        this.deliveryFeePkr = deliveryFeePkr;
    }

    public double getTotalAmountPkr() {
        return totalAmountPkr;
    }

    public void setTotalAmountPkr(double totalAmountPkr) {
        this.totalAmountPkr = totalAmountPkr;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public String getAssignedRiderId() {
        return assignedRiderId;
    }

    public void setAssignedRiderId(String assignedRiderId) {
        this.assignedRiderId = assignedRiderId;
    }

    public String getAssignedRiderName() {
        return assignedRiderName;
    }

    public void setAssignedRiderName(String assignedRiderName) {
        this.assignedRiderName = assignedRiderName;
    }

    public String getAssignedRiderPhone() {
        return assignedRiderPhone;
    }

    public void setAssignedRiderPhone(String assignedRiderPhone) {
        this.assignedRiderPhone = assignedRiderPhone;
    }

    public String getAssignedByAdminId() {
        return assignedByAdminId;
    }

    public void setAssignedByAdminId(String assignedByAdminId) {
        this.assignedByAdminId = assignedByAdminId;
    }

    public long getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(long assignedAt) {
        this.assignedAt = assignedAt;
    }

    public long getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(long deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public long getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(long cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }
}
