package com.aquaflow.customer.models;

import java.io.Serializable;

/**
 * Snapshot of a purchased item inside an Order.
 * Storing unitPricePkr at order time protects historical totals from future price changes.
 */
public class OrderItem implements Serializable {

    private String productId;
    private String productName;
    private String volumeLabel;
    private double unitPricePkr;
    private int quantity;
    private double lineTotalPkr;
    private String imageResName;

    public OrderItem() {
    }

    public OrderItem(String productId, String productName, String volumeLabel,
                     double unitPricePkr, int quantity, String imageResName) {
        this.productId = productId;
        this.productName = productName;
        this.volumeLabel = volumeLabel;
        this.unitPricePkr = unitPricePkr;
        this.quantity = quantity;
        this.lineTotalPkr = unitPricePkr * quantity;
        this.imageResName = imageResName;
    }

    public static OrderItem fromCartItem(CartItem cartItem) {
        return new OrderItem(
                cartItem.getProductId(),
                cartItem.getProductName(),
                cartItem.getVolumeLabel(),
                cartItem.getUnitPricePkr(),
                cartItem.getQuantity(),
                cartItem.getImageResName()
        );
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getVolumeLabel() {
        return volumeLabel;
    }

    public void setVolumeLabel(String volumeLabel) {
        this.volumeLabel = volumeLabel;
    }

    public double getUnitPricePkr() {
        return unitPricePkr;
    }

    public void setUnitPricePkr(double unitPricePkr) {
        this.unitPricePkr = unitPricePkr;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getLineTotalPkr() {
        return lineTotalPkr;
    }

    public void setLineTotalPkr(double lineTotalPkr) {
        this.lineTotalPkr = lineTotalPkr;
    }

    public String getImageResName() {
        return imageResName;
    }

    public void setImageResName(String imageResName) {
        this.imageResName = imageResName;
    }
}
