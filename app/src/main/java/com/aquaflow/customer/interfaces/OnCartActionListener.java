package com.aquaflow.customer.interfaces;

import com.aquaflow.customer.models.CartItem;

public interface OnCartActionListener {
    void onQuantityChanged(CartItem item, int newQuantity);
    void onRemoveItem(CartItem item);
}
