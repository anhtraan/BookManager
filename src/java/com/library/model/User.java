package com.library.model;

import java.sql.Timestamp;

public class User {
    private int userId;
    private String fullName;
    private String phoneNumber;
    private String passwordHash;
    private String role;   // USER, ADMIN
    private String status; // ACTIVE, LOCKED
    private Timestamp createdAt;

    // Derived stats for Admin A7
    private int totalBorrows;
    private int activeBorrows;

    public User() {
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public int getTotalBorrows() {
        return totalBorrows;
    }

    public void setTotalBorrows(int totalBorrows) {
        this.totalBorrows = totalBorrows;
    }

    public int getActiveBorrows() {
        return activeBorrows;
    }

    public void setActiveBorrows(int activeBorrows) {
        this.activeBorrows = activeBorrows;
    }
}

