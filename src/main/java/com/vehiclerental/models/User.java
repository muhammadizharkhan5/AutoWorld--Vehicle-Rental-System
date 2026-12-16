package com.vehiclerental.models;

import com.vehiclerental.utils.ValidationUtils;

import java.time.LocalDateTime;

public class User implements Identifiable {

    private int userId;
    private String username;
    private String passwordHash;
    private String fullName;
    private String role;
    private boolean active;
    private LocalDateTime createdAt;

    public User() {
        this.active = true;
        this.role = "STAFF";
    }

    public User(int userId, String username, String passwordHash, String fullName, String role, boolean active) {
        this.userId = userId;
        setUsername(username);
        setPasswordHash(passwordHash);
        setFullName(fullName);
        setRole(role);
        this.active = active;
    }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    @Override
    public int getId() { return userId; }

    @Override
    public void setId(int id) { this.userId = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        this.username = ValidationUtils.requireNonBlank(username, "Username").toLowerCase();
    }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = ValidationUtils.requireNonBlank(passwordHash, "Password hash");
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        this.fullName = ValidationUtils.requireNonBlank(fullName, "Full name");
    }

    public String getRole() { return role; }
    public void setRole(String role) {
        this.role = ValidationUtils.requireNonBlank(role, "Role").toUpperCase();
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}