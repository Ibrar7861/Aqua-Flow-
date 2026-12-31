package com.aquaflow.customer.models;

/**
 * Customer account and delivery profile model.
 * Designed with no-arg constructor and getters/setters for direct Firebase Realtime Database mapping.
 * Future Admin/Rider modules read customer info under /customers/{customerId}.
 */
public class Customer {

    private String customerId;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String role; // "customer" (reserved: "admin", "rider" for future modules)
    private long createdAt;
    private long updatedAt;
    private boolean active;

    public Customer() {
        this.role = "customer";
        this.active = true;
    }

    public Customer(String customerId, String fullName, String email,
                    String phone, String address, long createdAt) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = "customer";
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
        this.active = true;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
