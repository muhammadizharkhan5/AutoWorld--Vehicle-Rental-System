package com.vehiclerental.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Feedback implements Identifiable {

    private int feedbackId;
    private int customerId;
    private int vehicleId;
    private int rating;
    private String comments;
    private LocalDate feedbackDate;
    private LocalDateTime createdAt;

    private Customer customer;
    private Vehicle vehicle;

    public Feedback() {
        this.feedbackDate = LocalDate.now();
    }

    @Override
    public int getId() { return feedbackId; }

    @Override
    public void setId(int id) { this.feedbackId = id; }

    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public LocalDate getFeedbackDate() { return feedbackDate; }
    public void setFeedbackDate(LocalDate feedbackDate) { this.feedbackDate = feedbackDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
}