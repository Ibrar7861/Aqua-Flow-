package com.aquaflow.admin;

import com.aquaflow.admin.models.Admin;
import com.aquaflow.admin.models.DashboardStats;
import com.aquaflow.admin.models.Rider;
import com.aquaflow.admin.models.SalesReport;
import com.aquaflow.admin.utils.AdminReportCalculator;
import com.aquaflow.customer.models.Customer;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AquaFlowAdminUnitTest {

    @Test
    public void riderAvailability_checksActiveAndStatus() {
        Rider available = new Rider("r1", "Usman Raza", "0333-2244668", "",
                "Loader Rickshaw", "LHR-8912", "DHA", Rider.STATUS_AVAILABLE, 12, 1000L);
        Rider busy = new Rider("r2", "Bilal Ahmed", "0321-7788990", "",
                "Delivery Van", "LEB-4410", "Gulberg", Rider.STATUS_ON_DELIVERY, 20, 1000L);
        Rider offDuty = new Rider("r3", "Faisal", "0345-6677881", "",
                "Motorbike", "LHR-2274", "Bahria", Rider.STATUS_OFF_DUTY, 5, 1000L);

        assertTrue(available.isAvailableForAssignment());
        assertFalse(busy.isAvailableForAssignment());
        assertFalse(offDuty.isAvailableForAssignment());
        assertEquals("Loader Rickshaw • LHR-8912", available.getVehicleSummary());
    }

    @Test
    public void dashboardStats_aggregatesOrdersRidersProductsCustomers() {
        Order o1 = makeOrder("AQF-1", "c1", OrderStatus.PENDING, Constants.PAYMENT_STATUS_UNPAID, 640, "");
        Order o2 = makeOrder("AQF-2", "c1", OrderStatus.CONFIRMED, Constants.PAYMENT_STATUS_UNPAID, 1500, "");
        Order o3 = makeOrder("AQF-3", "c2", OrderStatus.DELIVERED, Constants.PAYMENT_STATUS_PAID, 1620, "r1");
        Order o4 = makeOrder("AQF-4", "c2", OrderStatus.CANCELLED, Constants.PAYMENT_STATUS_UNPAID, 500, "");

        Rider r1 = new Rider("r1", "Usman", "0333", "", "Van", "LHR-1", "DHA", Rider.STATUS_AVAILABLE, 10, 1L);
        Rider r2 = new Rider("r2", "Bilal", "0321", "", "Van", "LHR-2", "Gulberg", Rider.STATUS_ON_DELIVERY, 15, 1L);

        Product p1 = new Product();
        p1.setProductId("p1");
        p1.setAvailable(true);
        Product p2 = new Product();
        p2.setProductId("p2");
        p2.setAvailable(false);

        Customer c1 = new Customer("c1", "Ahmed", "a@b.pk", "0300", "Lahore", 1L);
        Customer c2 = new Customer("c2", "Zara", "z@b.pk", "0321", "Lahore", 1L);

        DashboardStats stats = AdminReportCalculator.buildDashboardStats(
                Arrays.asList(o1, o2, o3, o4),
                Arrays.asList(r1, r2),
                Arrays.asList(p1, p2),
                Arrays.asList(c1, c2)
        );

        assertEquals(4, stats.getTotalOrders());
        assertEquals(1, stats.getPendingOrders());
        assertEquals(1, stats.getConfirmedOrders());
        assertEquals(1, stats.getDeliveredOrders());
        assertEquals(1, stats.getCancelledOrders());
        assertEquals(1620.0, stats.getTotalDeliveredRevenuePkr(), 0.01);
        assertEquals(2140.0, stats.getPendingPipelineRevenuePkr(), 0.01);
        assertEquals(1, stats.getAvailableRiders());
        assertEquals(2, stats.getTotalRiders());
        assertEquals(1, stats.getAvailableProducts());
        assertEquals(2, stats.getTotalCustomers());
        assertEquals(50, stats.getCompletionRatePercent());
    }

    @Test
    public void salesReport_computesRevenueAndTopProducts() {
        Order o1 = makeOrder("AQF-1", "c1", OrderStatus.DELIVERED, Constants.PAYMENT_STATUS_PAID, 960, "r1");
        o1.setItems(Collections.singletonList(
                new OrderItem("prod_19l", "19L Water Bottle", "19L", 320, 3, "img_bottle_19l")));

        Order o2 = makeOrder("AQF-2", "c2", OrderStatus.PENDING, Constants.PAYMENT_STATUS_UNPAID, 540, "");
        o2.setItems(Collections.singletonList(
                new OrderItem("prod_1_5l_pack", "1.5L Water Pack", "6x1.5L", 540, 1, "img_pack_1_5l")));

        SalesReport report = AdminReportCalculator.buildSalesReport(
                Arrays.asList(o1, o2), AdminReportCalculator.RANGE_ALL);

        assertEquals(2, report.getTotalOrders());
        assertEquals(1, report.getDeliveredOrders());
        assertEquals(1, report.getActiveOrders());
        assertEquals(960.0, report.getRealizedRevenuePkr(), 0.01);
        assertEquals(540.0, report.getPipelineRevenuePkr(), 0.01);
        assertEquals(960.0, report.getCodCollectedPkr(), 0.01);
        assertEquals(540.0, report.getCodPendingPkr(), 0.01);
        assertEquals(4, report.getTotalUnitsSold());
        List<SalesReport.TopProductStat> top = report.getTopProducts();
        assertEquals(2, top.size());
        assertEquals("19L Water Bottle", top.get(0).getProductName());
    }

    @Test
    public void adminModel_defaultsToAdminRole() {
        Admin admin = new Admin();
        assertEquals("admin", admin.getRole());
        assertTrue(admin.isActive());
    }

    private Order makeOrder(String id, String customerId, String status, String payStatus, double total, String riderId) {
        Order o = new Order();
        o.setOrderId(id);
        o.setCustomerId(customerId);
        o.setOrderStatus(status);
        o.setPaymentStatus(payStatus);
        o.setTotalAmountPkr(total);
        o.setAssignedRiderId(riderId);
        o.setCreatedAt(System.currentTimeMillis());
        return o;
    }
}
