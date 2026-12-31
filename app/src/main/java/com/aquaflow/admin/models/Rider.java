package com.aquaflow.admin.models;

import java.io.Serializable;

/**
 * Delivery rider registry model stored under /riders/{riderId} in Firebase Realtime Database.
 * Managed by Admin for viewing availability and assigning confirmed orders.
 */
public class Rider implements Serializable {

    public static final String STATUS_AVAILABLE = "Available";
    public static final String STATUS_ON_DELIVERY = "On Delivery";
    public static final String STATUS_OFF_DUTY = "Off Duty";

    private String riderId;
    private String fullName;
    private String phone;
    private String email;
    private String vehicleType;
    private String vehicleNumber;
    private String zone;
    private String availabilityStatus; // STATUS_AVAILABLE | STATUS_ON_DELIVERY | STATUS_OFF_DUTY
    private String role; // "rider"
    private boolean active;
    private int completedDeliveries;
    private long createdAt;
    private long updatedAt;

    public Rider() {
        this.role = "rider";
        this.active = true;
        this.availabilityStatus = STATUS_AVAILABLE;
    }

    public Rider(String riderId, String fullName, String phone, String email,
                 String vehicleType, String vehicleNumber, String zone,
                 String availabilityStatus, int completedDeliveries, long createdAt) {
        this.riderId = riderId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
        this.zone = zone;
        this.availabilityStatus = availabilityStatus;
        this.role = "rider";
        this.active = !STATUS_OFF_DUTY.equals(availabilityStatus);
        this.completedDeliveries = completedDeliveries;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public boolean isAvailableForAssignment() {
        return active && STATUS_AVAILABLE.equals(availabilityStatus);
    }

    public String getVehicleSummary() {
        String type = vehicleType != null && !vehicleType.isEmpty() ? vehicleType : "Delivery Vehicle";
        if (vehicleNumber != null && !vehicleNumber.isEmpty()) {
            return type + " • " + vehicleNumber;
        }
        return type;
    }

    public String getRiderId() {
        return riderId;
    }

    public void setRiderId(String riderId) {
        this.riderId = riderId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getCompletedDeliveries() {
        return completedDeliveries;
    }

    public void setCompletedDeliveries(int completedDeliveries) {
        this.completedDeliveries = completedDeliveries;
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
}
