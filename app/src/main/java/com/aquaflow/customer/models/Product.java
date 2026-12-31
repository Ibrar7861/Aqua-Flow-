package com.aquaflow.customer.models;

import java.io.Serializable;

/**
 * Water product catalog item.
 * Compatible with Firebase Realtime Database node: /products/{productId}.
 */
public class Product implements Serializable {

    private String productId;
    private String name;
    private String category;
    private String volumeLabel;
    private double pricePkr;
    private String shortDescription;
    private String description;
    private String imageResName;
    private String imageUrl;
    private int stockQty;
    private boolean available;
    private boolean popular;
    private String phLevel;
    private String tdsLevel;
    private String sealType;
    private int sortOrder;

    public Product() {
        this.available = true;
    }

    public Product(String productId, String name, String category, String volumeLabel,
                   double pricePkr, String shortDescription, String description,
                   String imageResName, int stockQty, boolean popular,
                   String phLevel, String tdsLevel, String sealType, int sortOrder) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.volumeLabel = volumeLabel;
        this.pricePkr = pricePkr;
        this.shortDescription = shortDescription;
        this.description = description;
        this.imageResName = imageResName;
        this.imageUrl = "";
        this.stockQty = stockQty;
        this.available = stockQty > 0;
        this.popular = popular;
        this.phLevel = phLevel;
        this.tdsLevel = tdsLevel;
        this.sealType = sealType;
        this.sortOrder = sortOrder;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getVolumeLabel() {
        return volumeLabel;
    }

    public void setVolumeLabel(String volumeLabel) {
        this.volumeLabel = volumeLabel;
    }

    public double getPricePkr() {
        return pricePkr;
    }

    public void setPricePkr(double pricePkr) {
        this.pricePkr = pricePkr;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public int getStockQty() {
        return stockQty;
    }

    public void setStockQty(int stockQty) {
        this.stockQty = stockQty;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean isPopular() {
        return popular;
    }

    public void setPopular(boolean popular) {
        this.popular = popular;
    }

    public String getPhLevel() {
        return phLevel;
    }

    public void setPhLevel(String phLevel) {
        this.phLevel = phLevel;
    }

    public String getTdsLevel() {
        return tdsLevel;
    }

    public void setTdsLevel(String tdsLevel) {
        this.tdsLevel = tdsLevel;
    }

    public String getSealType() {
        return sealType;
    }

    public void setSealType(String sealType) {
        this.sealType = sealType;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
