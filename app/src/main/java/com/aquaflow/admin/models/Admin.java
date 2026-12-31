package com.aquaflow.admin.models;

import java.io.Serializable;

/**
 * Administrator account model stored under /admins/{adminId} in Firebase Realtime Database.
 * Role verification requires both role == "admin" and presence in /admins/{uid}.
 */
public class Admin implements Serializable {

    private String adminId;
    private String fullName;
    private String email;
    private String phone;
    private String role; // "admin"
    private String title;
    private long createdAt;
    private long updatedAt;
    private boolean active;

    public Admin() {
        this.role = "admin";
        this.title = "Operations Administrator";
        this.active = true;
    }

    public Admin(String adminId, String fullName, String email, String phone, String title, long createdAt) {
        this.adminId = adminId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = "admin";
        this.title = title;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
        this.active = true;
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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
