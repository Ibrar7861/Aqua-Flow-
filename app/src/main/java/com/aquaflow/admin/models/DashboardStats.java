package com.aquaflow.admin.models;

/**
 * Aggregated operational KPI snapshot for the Admin Dashboard.
 */
public class DashboardStats {

    private int totalOrders;
    private int pendingOrders;
    private int confirmedOrders;
    private int assignedOrders;
    private int onTheWayOrders;
    private int deliveredOrders;
    private int cancelledOrders;

    private double totalDeliveredRevenuePkr;
    private double pendingPipelineRevenuePkr;

    private int totalRiders;
    private int availableRiders;
    private int totalProducts;
    private int availableProducts;
    private int totalCustomers;

    public int getActiveOrdersCount() {
        return pendingOrders + confirmedOrders + assignedOrders + onTheWayOrders;
    }

    public int getInTransitCount() {
        return confirmedOrders + assignedOrders + onTheWayOrders;
    }

    public int getCompletionRatePercent() {
        int finalized = deliveredOrders + cancelledOrders;
        if (finalized == 0) {
            return totalOrders == 0 ? 0 : Math.round((deliveredOrders * 100f) / totalOrders);
        }
        return Math.round((deliveredOrders * 100f) / finalized);
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(int pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public int getConfirmedOrders() {
        return confirmedOrders;
    }

    public void setConfirmedOrders(int confirmedOrders) {
        this.confirmedOrders = confirmedOrders;
    }

    public int getAssignedOrders() {
        return assignedOrders;
    }

    public void setAssignedOrders(int assignedOrders) {
        this.assignedOrders = assignedOrders;
    }

    public int getOnTheWayOrders() {
        return onTheWayOrders;
    }

    public void setOnTheWayOrders(int onTheWayOrders) {
        this.onTheWayOrders = onTheWayOrders;
    }

    public int getDeliveredOrders() {
        return deliveredOrders;
    }

    public void setDeliveredOrders(int deliveredOrders) {
        this.deliveredOrders = deliveredOrders;
    }

    public int getCancelledOrders() {
        return cancelledOrders;
    }

    public void setCancelledOrders(int cancelledOrders) {
        this.cancelledOrders = cancelledOrders;
    }

    public double getTotalDeliveredRevenuePkr() {
        return totalDeliveredRevenuePkr;
    }

    public void setTotalDeliveredRevenuePkr(double totalDeliveredRevenuePkr) {
        this.totalDeliveredRevenuePkr = totalDeliveredRevenuePkr;
    }

    public double getPendingPipelineRevenuePkr() {
        return pendingPipelineRevenuePkr;
    }

    public void setPendingPipelineRevenuePkr(double pendingPipelineRevenuePkr) {
        this.pendingPipelineRevenuePkr = pendingPipelineRevenuePkr;
    }

    public int getTotalRiders() {
        return totalRiders;
    }

    public void setTotalRiders(int totalRiders) {
        this.totalRiders = totalRiders;
    }

    public int getAvailableRiders() {
        return availableRiders;
    }

    public void setAvailableRiders(int availableRiders) {
        this.availableRiders = availableRiders;
    }

    public int getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }

    public int getAvailableProducts() {
        return availableProducts;
    }

    public void setAvailableProducts(int availableProducts) {
        this.availableProducts = availableProducts;
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }
}
