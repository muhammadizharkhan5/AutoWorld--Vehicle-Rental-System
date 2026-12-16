package com.vehiclerental.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Rental implements Identifiable {

    private int rentalId;
    private int vehicleId;
    private int customerId;
    private int handledBy;
    private LocalDate rentalDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double dailyRate;
    private double baseAmount;
    private double lateFee;
    private double totalAmount;
    private String rentalStatus;
    private String notes;
    private LocalDateTime createdAt;

    private Vehicle vehicle;
    private Customer customer;
    private String handledByName;

    public Rental() {
        this.rentalStatus = "ACTIVE";
    }

    public int getRentalDays() {
        if (rentalDate == null || dueDate == null) return 1;
        return (int) Math.max(1, ChronoUnit.DAYS.between(rentalDate, dueDate));
    }

    public int calculateOverdueDays(LocalDate actualReturnDate) {
        if (dueDate == null || actualReturnDate == null || !actualReturnDate.isAfter(dueDate)) return 0;
        return (int) ChronoUnit.DAYS.between(dueDate, actualReturnDate);
    }

    @Override
    public int getId() { return rentalId; }

    @Override
    public void setId(int id) { this.rentalId = id; }

    public int getRentalId() { return rentalId; }
    public void setRentalId(int rentalId) { this.rentalId = rentalId; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getHandledBy() { return handledBy; }
    public void setHandledBy(int handledBy) { this.handledBy = handledBy; }

    public LocalDate getRentalDate() { return rentalDate; }
    public void setRentalDate(LocalDate rentalDate) { this.rentalDate = rentalDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }

    public double getBaseAmount() { return baseAmount; }
    public void setBaseAmount(double baseAmount) { this.baseAmount = baseAmount; }

    public double getLateFee() { return lateFee; }
    public void setLateFee(double lateFee) { this.lateFee = lateFee; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getRentalStatus() { return rentalStatus; }
    public void setRentalStatus(String rentalStatus) { this.rentalStatus = rentalStatus; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public String getHandledByName() { return handledByName; }
    public void setHandledByName(String handledByName) { this.handledByName = handledByName; }
}