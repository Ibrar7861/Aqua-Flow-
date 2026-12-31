package com.aquaflow.admin.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated sales and delivery analytics model for Reports & Analytics.
 */
public class SalesReport {

    public static class DailySalesPoint {
        private final String label;
        private final double revenuePkr;
        private final int orderCount;

        public DailySalesPoint(String label, double revenuePkr, int orderCount) {
            this.label = label;
            this.revenuePkr = revenuePkr;
            this.orderCount = orderCount;
        }

        public String getLabel() {
            return label;
        }

        public double getRevenuePkr() {
            return revenuePkr;
        }

        public int getOrderCount() {
            return orderCount;
        }
    }

    public static class TopProductStat {
        private final String productName;
        private final int unitsSold;
        private final double revenuePkr;

        public TopProductStat(String productName, int unitsSold, double revenuePkr) {
            this.productName = productName;
            this.unitsSold = unitsSold;
            this.revenuePkr = revenuePkr;
        }

        public String getProductName() {
            return productName;
        }

        public int getUnitsSold() {
            return unitsSold;
        }

        public double getRevenuePkr() {
            return revenuePkr;
        }
    }

    private int totalOrders;
    private int deliveredOrders;
    private int activeOrders;
    private int cancelledOrders;

    private int pendingCount;
    private int confirmedCount;
    private int assignedCount;
    private int onTheWayCount;

    private double realizedRevenuePkr;
    private double pipelineRevenuePkr;
    private double averageOrderValuePkr;
    private double codCollectedPkr;
    private double codPendingPkr;
    private int totalUnitsSold;

    private List<DailySalesPoint> dailyPoints = new ArrayList<>();
    private List<TopProductStat> topProducts = new ArrayList<>();

    public int getCompletionRatePercent() {
        if (totalOrders == 0) return 0;
        return Math.round((deliveredOrders * 100f) / totalOrders);
    }

    public int getCancellationRatePercent() {
        if (totalOrders == 0) return 0;
        return Math.round((cancelledOrders * 100f) / totalOrders);
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getDeliveredOrders() {
        return deliveredOrders;
    }

    public void setDeliveredOrders(int deliveredOrders) {
        this.deliveredOrders = deliveredOrders;
    }

    public int getActiveOrders() {
        return activeOrders;
    }

    public void setActiveOrders(int activeOrders) {
        this.activeOrders = activeOrders;
    }

    public int getCancelledOrders() {
        return cancelledOrders;
    }

    public void setCancelledOrders(int cancelledOrders) {
        this.cancelledOrders = cancelledOrders;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(int pendingCount) {
        this.pendingCount = pendingCount;
    }

    public int getConfirmedCount() {
        return confirmedCount;
    }

    public void setConfirmedCount(int confirmedCount) {
        this.confirmedCount = confirmedCount;
    }

    public int getAssignedCount() {
        return assignedCount;
    }

    public void setAssignedCount(int assignedCount) {
        this.assignedCount = assignedCount;
    }

    public int getOnTheWayCount() {
        return onTheWayCount;
    }

    public void setOnTheWayCount(int onTheWayCount) {
        this.onTheWayCount = onTheWayCount;
    }

    public double getRealizedRevenuePkr() {
        return realizedRevenuePkr;
    }

    public void setRealizedRevenuePkr(double realizedRevenuePkr) {
        this.realizedRevenuePkr = realizedRevenuePkr;
    }

    public double getPipelineRevenuePkr() {
        return pipelineRevenuePkr;
    }

    public void setPipelineRevenuePkr(double pipelineRevenuePkr) {
        this.pipelineRevenuePkr = pipelineRevenuePkr;
    }

    public double getAverageOrderValuePkr() {
        return averageOrderValuePkr;
    }

    public void setAverageOrderValuePkr(double averageOrderValuePkr) {
        this.averageOrderValuePkr = averageOrderValuePkr;
    }

    public double getCodCollectedPkr() {
        return codCollectedPkr;
    }

    public void setCodCollectedPkr(double codCollectedPkr) {
        this.codCollectedPkr = codCollectedPkr;
    }

    public double getCodPendingPkr() {
        return codPendingPkr;
    }

    public void setCodPendingPkr(double codPendingPkr) {
        this.codPendingPkr = codPendingPkr;
    }

    public int getTotalUnitsSold() {
        return totalUnitsSold;
    }

    public void setTotalUnitsSold(int totalUnitsSold) {
        this.totalUnitsSold = totalUnitsSold;
    }

    public List<DailySalesPoint> getDailyPoints() {
        return dailyPoints;
    }

    public void setDailyPoints(List<DailySalesPoint> dailyPoints) {
        this.dailyPoints = dailyPoints != null ? dailyPoints : new ArrayList<>();
    }

    public List<TopProductStat> getTopProducts() {
        return topProducts;
    }

    public void setTopProducts(List<TopProductStat> topProducts) {
        this.topProducts = topProducts != null ? topProducts : new ArrayList<>();
    }
}
