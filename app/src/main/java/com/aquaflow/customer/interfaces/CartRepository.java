package com.aquaflow.customer.interfaces;

import com.aquaflow.customer.models.CartItem;
import com.aquaflow.customer.models.Product;
import java.util.List;

public interface CartRepository {
    List<CartItem> getCartItems(String customerId);
    void addToCart(String customerId, Product product, int quantity);
    void updateQuantity(String customerId, String productId, int newQuantity);
    void removeItem(String customerId, String productId);
    void clearCart(String customerId);
    int getTotalItemCount(String customerId);
    double getSubtotal(String customerId);
    double getDeliveryFee(double subtotal);
    double getGrandTotal(double subtotal);
}
