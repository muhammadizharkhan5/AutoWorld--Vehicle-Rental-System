package com.vehiclerental.models;

import com.vehiclerental.utils.ValidationUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Customer implements Identifiable {

    private int customerId;
    private String fullName;
    private String phoneNumber;
    private String email;
    private String address;
    private LocalDate registrationDate;
    private LocalDateTime createdAt;

    public Customer() {
        this.registrationDate = LocalDate.now();
    }

    public Customer(String fullName, String phoneNumber, String email, String address, LocalDate registrationDate) {
        setFullName(fullName);
        setPhoneNumber(phoneNumber);
        setEmail(email);
        setAddress(address);
        this.registrationDate = registrationDate != null ? registrationDate : LocalDate.now();
    }

    @Override
    public int getId() { return customerId; }

    @Override
    public void setId(int id) { this.customerId = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        this.fullName = ValidationUtils.requireNonBlank(fullName, "Customer full name");
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = ValidationUtils.requireValidPhone(phoneNumber);
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = ValidationUtils.requireValidEmail(email);
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        this.address = ValidationUtils.requireNonBlank(address, "Customer address");
    }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate != null ? registrationDate : LocalDate.now();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return fullName + " (" + phoneNumber + ")";
    }
}