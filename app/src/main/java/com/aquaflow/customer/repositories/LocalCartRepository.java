package com.aquaflow.customer.repositories;

import com.aquaflow.customer.interfaces.CartRepository;
import com.aquaflow.customer.models.CartItem;
import com.aquaflow.customer.models.Product;
import com.aquaflow.customer.utils.Constants;

import java.util.Iterator;
import java.util.List;

/**
 * Persistent local shopping cart repository with automatic pricing rules.
 */
public class LocalCartRepository implements CartRepository {

    private final LocalStorageHelper storage;

    public LocalCartRepository(LocalStorageHelper storage) {
        this.storage = storage;
    }

    @Override
    public List<CartItem> getCartItems(String customerId) {
        return storage.loadCart(customerId);
    }

    @Override
    public void addToCart(String customerId, Product product, int quantity) {
        if (customerId == null || product == null || quantity <= 0) return;
        List<CartItem> items = storage.loadCart(customerId);
        boolean found = false;

        for (CartItem item : items) {
            if (item.getProductId().equals(product.getProductId())) {
                int updatedQty = Math.min(Constants.MAX_ITEM_QTY, item.getQuantity() + quantity);
                item.setQuantity(updatedQty);
                item.setUnitPricePkr(product.getPricePkr());
                found = true;
                break;
            }
        }

        if (!found) {
            items.add(CartItem.fromProduct(product, Math.min(Constants.MAX_ITEM_QTY, quantity)));
        }
        storage.saveCart(customerId, items);
    }

    @Override
    public void updateQuantity(String customerId, String productId, int newQuantity) {
        if (customerId == null || productId == null) return;
        List<CartItem> items = storage.loadCart(customerId);
        Iterator<CartItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getProductId().equals(productId)) {
                if (newQuantity <= 0) {
                    iterator.remove();
                } else {
                    item.setQuantity(Math.min(Constants.MAX_ITEM_QTY, newQuantity));
                }
                break;
            }
        }
        storage.saveCart(customerId, items);
    }

    @Override
    public void removeItem(String customerId, String productId) {
        if (customerId == null || productId == null) return;
        List<CartItem> items = storage.loadCart(customerId);
        items.removeIf(item -> item.getProductId().equals(productId));
        storage.saveCart(customerId, items);
    }

    @Override
    public void clearCart(String customerId) {
        if (customerId == null) return;
        storage.saveCart(customerId, java.util.Collections.emptyList());
    }

    @Override
    public int getTotalItemCount(String customerId) {
        int count = 0;
        for (CartItem item : storage.loadCart(customerId)) {
            count += item.getQuantity();
        }
        return count;
    }

    @Override
    public double getSubtotal(String customerId) {
        double subtotal = 0;
        for (CartItem item : storage.loadCart(customerId)) {
            subtotal += item.getLineTotal();
        }
        return subtotal;
    }

    @Override
    public double getDeliveryFee(double subtotal) {
        if (subtotal <= 0) return 0;
        return subtotal >= Constants.FREE_DELIVERY_THRESHOLD_PKR ? 0 : Constants.DELIVERY_FEE_PKR;
    }

    @Override
    public double getGrandTotal(double subtotal) {
        return subtotal + getDeliveryFee(subtotal);
    }
}
