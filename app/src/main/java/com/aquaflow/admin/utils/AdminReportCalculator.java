package com.aquaflow.admin.utils;

import com.aquaflow.admin.models.DashboardStats;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.admin.models.SalesReport;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure business logic helper that computes Admin Dashboard KPIs, rider workloads,
 * customer summaries, and sales analytics outside Activities.
 */
public final class AdminReportCalculator {

    public static final int RANGE_ALL = 0;
    public static final int RANGE_TODAY = 1;
    public static final int RANGE_7_DAYS = 2;
    public static final int RANGE_30_DAYS = 3;

    private AdminReportCalculator() {
    }

    public static DashboardStats buildDashboardStats(List<Order> orders,
                                                     List<Rider> riders,
                                                     List<Product> products,
                                                     List<Customer> customers) {
        DashboardStats stats = new DashboardStats();
        if (orders != null) {
            stats.setTotalOrders(orders.size());
            int pending = 0, confirmed = 0, assigned = 0, onTheWay = 0, delivered = 0, cancelled = 0;
            double deliveredRevenue = 0;
            double pipelineRevenue = 0;

            for (Order o : orders) {
                String st = o.getOrderStatus();
                if (OrderStatus.PENDING.equals(st)) {
                    pending++;
                    pipelineRevenue += o.getTotalAmountPkr();
                } else if (OrderStatus.CONFIRMED.equals(st)) {
                    confirmed++;
                    pipelineRevenue += o.getTotalAmountPkr();
                } else if (OrderStatus.ASSIGNED_TO_RIDER.equals(st)) {
                    assigned++;
                    pipelineRevenue += o.getTotalAmountPkr();
                } else if (OrderStatus.ON_THE_WAY.equals(st)) {
                    onTheWay++;
                    pipelineRevenue += o.getTotalAmountPkr();
                } else if (OrderStatus.DELIVERED.equals(st)) {
                    delivered++;
                    deliveredRevenue += o.getTotalAmountPkr();
                } else if (OrderStatus.CANCELLED.equals(st)) {
                    cancelled++;
                }
            }

            stats.setPendingOrders(pending);
            stats.setConfirmedOrders(confirmed);
            stats.setAssignedOrders(assigned);
            stats.setOnTheWayOrders(onTheWay);
            stats.setDeliveredOrders(delivered);
            stats.setCancelledOrders(cancelled);
            stats.setTotalDeliveredRevenuePkr(deliveredRevenue);
            stats.setPendingPipelineRevenuePkr(pipelineRevenue);
        }

        if (riders != null) {
            stats.setTotalRiders(riders.size());
            int available = 0;
            for (Rider r : riders) {
                if (r.isAvailableForAssignment()) available++;
            }
            stats.setAvailableRiders(available);
        }

        if (products != null) {
            stats.setTotalProducts(products.size());
            int availProd = 0;
            for (Product p : products) {
                if (p.isAvailable()) availProd++;
            }
            stats.setAvailableProducts(availProd);
        }

        if (customers != null) {
            stats.setTotalCustomers(customers.size());
        }
        return stats;
    }

    public static SalesReport buildSalesReport(List<Order> allOrders, int rangeFilter) {
        SalesReport report = new SalesReport();
        List<Order> filtered = filterOrdersByRange(allOrders, rangeFilter);

        report.setTotalOrders(filtered.size());

        int delivered = 0, active = 0, cancelled = 0;
        int pending = 0, confirmed = 0, assigned = 0, onTheWay = 0;
        double realized = 0, pipeline = 0, codCollected = 0, codPending = 0;
        int totalUnits = 0;

        Map<String, double[]> productAgg = new LinkedHashMap<>(); // [units, revenue]

        for (Order o : filtered) {
            String st = o.getOrderStatus();
            double amount = o.getTotalAmountPkr();

            if (OrderStatus.DELIVERED.equals(st)) {
                delivered++;
                realized += amount;
            } else if (OrderStatus.CANCELLED.equals(st)) {
                cancelled++;
            } else {
                active++;
                pipeline += amount;
                if (OrderStatus.PENDING.equals(st)) pending++;
                else if (OrderStatus.CONFIRMED.equals(st)) confirmed++;
                else if (OrderStatus.ASSIGNED_TO_RIDER.equals(st)) assigned++;
                else if (OrderStatus.ON_THE_WAY.equals(st)) onTheWay++;
            }

            if (!OrderStatus.CANCELLED.equals(st)) {
                if (Constants.PAYMENT_STATUS_PAID.equals(o.getPaymentStatus())) {
                    codCollected += amount;
                } else {
                    codPending += amount;
                }

                if (o.getItems() != null) {
                    for (OrderItem item : o.getItems()) {
                        totalUnits += item.getQuantity();
                        String name = item.getProductName() != null ? item.getProductName() : "Water Product";
                        double[] acc = productAgg.get(name);
                        if (acc == null) {
                            acc = new double[]{0, 0};
                            productAgg.put(name, acc);
                        }
                        acc[0] += item.getQuantity();
                        acc[1] += item.getLineTotalPkr();
                    }
                }
            }
        }

        report.setDeliveredOrders(delivered);
        report.setActiveOrders(active);
        report.setCancelledOrders(cancelled);
        report.setPendingCount(pending);
        report.setConfirmedCount(confirmed);
        report.setAssignedCount(assigned);
        report.setOnTheWayCount(onTheWay);
        report.setRealizedRevenuePkr(realized);
        report.setPipelineRevenuePkr(pipeline);
        report.setCodCollectedPkr(codCollected);
        report.setCodPendingPkr(codPending);
        report.setTotalUnitsSold(totalUnits);

        int nonCancelled = delivered + active;
        report.setAverageOrderValuePkr(nonCancelled > 0 ? (realized + pipeline) / nonCancelled : 0);

        List<SalesReport.TopProductStat> topList = new ArrayList<>();
        for (Map.Entry<String, double[]> e : productAgg.entrySet()) {
            topList.add(new SalesReport.TopProductStat(
                    e.getKey(),
                    (int) Math.round(e.getValue()[0]),
                    e.getValue()[1]
            ));
        }
        Collections.sort(topList, (a, b) -> Double.compare(b.getRevenuePkr(), a.getRevenuePkr()));
        report.setTopProducts(topList);

        report.setDailyPoints(buildDailySeries(filtered));
        return report;
    }

    private static List<Order> filterOrdersByRange(List<Order> orders, int rangeFilter) {
        if (orders == null) return Collections.emptyList();
        if (rangeFilter == RANGE_ALL) return new ArrayList<>(orders);

        Calendar cal = Calendar.getInstance();
        if (rangeFilter == RANGE_TODAY) {
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
        } else if (rangeFilter == RANGE_7_DAYS) {
            cal.add(Calendar.DAY_OF_YEAR, -7);
        } else if (rangeFilter == RANGE_30_DAYS) {
            cal.add(Calendar.DAY_OF_YEAR, -30);
        }
        long cutoff = cal.getTimeInMillis();

        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.getCreatedAt() >= cutoff) {
                result.add(o);
            }
        }
        return result;
    }

    private static List<SalesReport.DailySalesPoint> buildDailySeries(List<Order> orders) {
        SimpleDateFormat keyFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat labelFmt = new SimpleDateFormat("dd MMM", Locale.US);

        Map<String, String> labels = new LinkedHashMap<>();
        Map<String, Double> revenueMap = new LinkedHashMap<>();
        Map<String, Integer> countMap = new LinkedHashMap<>();

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -5);
        for (int i = 0; i < 6; i++) {
            Date d = cal.getTime();
            String key = keyFmt.format(d);
            labels.put(key, labelFmt.format(d));
            revenueMap.put(key, 0.0);
            countMap.put(key, 0);
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        for (Order o : orders) {
            if (OrderStatus.CANCELLED.equals(o.getOrderStatus()) || o.getCreatedAt() <= 0) continue;
            String key = keyFmt.format(new Date(o.getCreatedAt()));
            if (revenueMap.containsKey(key)) {
                revenueMap.put(key, revenueMap.get(key) + o.getTotalAmountPkr());
                countMap.put(key, countMap.get(key) + 1);
            }
        }

        List<SalesReport.DailySalesPoint> points = new ArrayList<>();
        for (String key : labels.keySet()) {
            points.add(new SalesReport.DailySalesPoint(
                    labels.get(key),
                    revenueMap.get(key),
                    countMap.get(key)
            ));
        }
        return points;
    }

    public static int countActiveOrdersForRider(List<Order> orders, String riderId) {
        if (orders == null || riderId == null) return 0;
        int count = 0;
        for (Order o : orders) {
            if (riderId.equals(o.getAssignedRiderId()) && OrderStatus.isActive(o.getOrderStatus())) {
                count++;
            }
        }
        return count;
    }

    public static int countOrdersForCustomer(List<Order> orders, String customerId) {
        if (orders == null || customerId == null) return 0;
        int count = 0;
        for (Order o : orders) {
            if (customerId.equals(o.getCustomerId())) {
                count++;
            }
        }
        return count;
    }

    public static double calculateCustomerSpend(List<Order> orders, String customerId) {
        if (orders == null || customerId == null) return 0;
        double sum = 0;
        for (Order o : orders) {
            if (customerId.equals(o.getCustomerId()) && !OrderStatus.CANCELLED.equals(o.getOrderStatus())) {
                sum += o.getTotalAmountPkr();
            }
        }
        return sum;
    }
}
