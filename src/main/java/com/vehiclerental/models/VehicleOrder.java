package com.vehiclerental.models;

import java.time.LocalDate;

public class VehicleOrder {

    private int orderId;
    private String orderNumber;
    private int customerId;
    private Integer vehicleId;
    private String orderType;
    private LocalDate orderDate;
    private String orderStatus;
    private String notes;

    // Import & Visit Appointment Fields
    private String importVehicleDetails;
    private LocalDate scheduledVisitDate;
    private String scheduledVisitTime;

    private Customer customer;
    private Vehicle vehicle;

    public VehicleOrder() {
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public Integer getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Integer vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getImportVehicleDetails() {
        return importVehicleDetails;
    }

    public void setImportVehicleDetails(String importVehicleDetails) {
        this.importVehicleDetails = importVehicleDetails;
    }

    public LocalDate getScheduledVisitDate() {
        return scheduledVisitDate;
    }

    public void setScheduledVisitDate(LocalDate scheduledVisitDate) {
        this.scheduledVisitDate = scheduledVisitDate;
    }

    public String getScheduledVisitTime() {
        return scheduledVisitTime;
    }

    public void setScheduledVisitTime(String scheduledVisitTime) {
        this.scheduledVisitTime = scheduledVisitTime;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Vehicle getVehicle() {
        if (vehicle != null) {
            return vehicle;
        }
        Vehicle fallback = new EconomyVehicle();
        fallback.setBrand("Custom Import");
        fallback.setModel(importVehicleDetails != null ? importVehicleDetails : "Requested Vehicle");
        return fallback;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public String getVehicleDisplayTitle() {
        if (importVehicleDetails != null && !importVehicleDetails.isBlank()) {
            return importVehicleDetails;
        }
        if (vehicle != null) {
            return vehicle.getShortTitle();
        }
        return "Custom Import Vehicle";
    }

    public String getFormattedVisitSchedule() {
        if (scheduledVisitDate == null) {
            return "To Be Assigned";
        }
        String timePart = (scheduledVisitTime != null && !scheduledVisitTime.isBlank()) ? " at " + scheduledVisitTime : "";
        return scheduledVisitDate + timePart;
    }
}