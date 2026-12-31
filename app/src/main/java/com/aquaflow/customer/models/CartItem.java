package com.aquaflow.customer.models;

/**
 * Shopping cart line item model.
 * Stored per customer at /carts/{customerId}/{productId} in Firebase Realtime Database.
 */
public class CartItem {

    private String productId;
    private String productName;
    private String volumeLabel;
    private double unitPricePkr;
    private int quantity;
    private String imageResName;
    private String imageUrl;

    public CartItem() {
    }

    public CartItem(String productId, String productName, String volumeLabel,
                    double unitPricePkr, int quantity, String imageResName, String imageUrl) {
        this.productId = productId;
        this.productName = productName;
        this.volumeLabel = volumeLabel;
        this.unitPricePkr = unitPricePkr;
        this.quantity = quantity;
        this.imageResName = imageResName;
        this.imageUrl = imageUrl != null ? imageUrl : "";
    }

    public static CartItem fromProduct(Product product, int quantity) {
        return new CartItem(
                product.getProductId(),
                product.getName(),
                product.getVolumeLabel(),
                product.getPricePkr(),
                quantity,
                product.getImageResName(),
                product.getImageUrl()
        );
    }

    public double getLineTotal() {
        return unitPricePkr * quantity;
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

    public String getImageResName() {
        return imageResName;
    }

    public void setImageResName(String imageResName) {
        this.imageResName = imageResName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
