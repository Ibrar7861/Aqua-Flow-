package com.aquaflow.customer;

import com.aquaflow.customer.models.CartItem;
import com.aquaflow.customer.models.Order;
import com.aquaflow.customer.models.OrderItem;
import com.aquaflow.customer.models.OrderStatus;
import com.aquaflow.customer.utils.Constants;
import com.aquaflow.customer.utils.FormatUtils;
import com.aquaflow.customer.utils.PasswordUtils;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class AquaFlowUnitTest {

    @Test
    public void cartItemLineTotal_calculatedCorrectly() {
        CartItem item = new CartItem("p1", "19L Water Bottle", "19L", 320.0, 4, "img_bottle_19l", "");
        assertEquals(1280.0, item.getLineTotal(), 0.001);
    }

    @Test
    public void orderStatus_rulesWorkProperly() {
        assertTrue(OrderStatus.isActive(OrderStatus.PENDING));
        assertTrue(OrderStatus.isActive(OrderStatus.CONFIRMED));
        assertTrue(OrderStatus.isActive(OrderStatus.ASSIGNED_TO_RIDER));
        assertTrue(OrderStatus.isActive(OrderStatus.ON_THE_WAY));
        assertFalse(OrderStatus.isActive(OrderStatus.DELIVERED));
        assertFalse(OrderStatus.isActive(OrderStatus.CANCELLED));

        assertTrue(OrderStatus.isCancellable(OrderStatus.PENDING));
        assertFalse(OrderStatus.isCancellable(OrderStatus.CONFIRMED));
        assertFalse(OrderStatus.isCancellable(OrderStatus.ON_THE_WAY));
        assertFalse(OrderStatus.isCancellable(OrderStatus.DELIVERED));

        assertEquals(0, OrderStatus.getStepIndex(OrderStatus.PENDING));
        assertEquals(4, OrderStatus.getStepIndex(OrderStatus.DELIVERED));
        assertEquals(-1, OrderStatus.getStepIndex(OrderStatus.CANCELLED));
    }

    @Test
    public void order_summaryAndItemCount() {
        Order order = new Order();
        order.setItems(Arrays.asList(
                new OrderItem("prod_19l", "19L Water Bottle", "19L", 320, 2, "img_bottle_19l"),
                new OrderItem("prod_6l", "6L Water Bottle", "6L", 160, 3, "img_bottle_6l")
        ));
        assertEquals(5, order.getTotalItemCount());
        assertEquals("2× 19L Water Bottle, 3× 6L Water Bottle", order.getItemsSummary());
    }

    @Test
    public void passwordHash_isDeterministicAndSalted() {
        String h1 = PasswordUtils.hashPassword(Constants.DEMO_EMAIL, Constants.DEMO_PASSWORD);
        String h2 = PasswordUtils.hashPassword(Constants.DEMO_EMAIL, Constants.DEMO_PASSWORD);
        assertEquals(h1, h2);
        assertNotEquals(Constants.DEMO_PASSWORD, h1);
        assertTrue(PasswordUtils.matches(Constants.DEMO_EMAIL, Constants.DEMO_PASSWORD, h1));
        assertFalse(PasswordUtils.matches(Constants.DEMO_EMAIL, "wrong", h1));
    }

    @Test
    public void formatUtils_orderIdAndCurrency() {
        String id = FormatUtils.generateOrderId();
        assertTrue(id.startsWith("AQF-"));
        assertEquals("PKR 1,500", FormatUtils.formatPkr(1500));
        assertEquals("AK", FormatUtils.getInitials("Ahmed Khan"));
    }
}
