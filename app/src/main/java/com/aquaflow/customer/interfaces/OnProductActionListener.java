package com.aquaflow.customer.interfaces;

import com.aquaflow.customer.models.Product;

public interface OnProductActionListener {
    void onProductClick(Product product);
    void onAddToCart(Product product, int quantity);
}
