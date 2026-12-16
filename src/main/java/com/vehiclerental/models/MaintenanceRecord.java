package com.vehiclerental.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MaintenanceRecord implements Identifiable {

    private int maintenanceId;
    private int vehicleId;
    private LocalDate maintenanceDate;
    private LocalDate completionDate;
    private String description;
    private double maintenanceCost;
    private String serviceProvider;
    private String maintenanceStatus;
    private LocalDateTime createdAt;

    private Vehicle vehicle;

    public MaintenanceRecord() {
        this.maintenanceDate = LocalDate.now();
        this.maintenanceStatus = "IN_PROGRESS";
    }

    @Override
    public int getId() { return maintenanceId; }

    @Override
    public void setId(int id) { this.maintenanceId = id; }

    public int getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(int maintenanceId) { this.maintenanceId = maintenanceId; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public LocalDate getMaintenanceDate() { return maintenanceDate; }
    public void setMaintenanceDate(LocalDate maintenanceDate) { this.maintenanceDate = maintenanceDate; }

    public LocalDate getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getMaintenanceCost() { return maintenanceCost; }
    public void setMaintenanceCost(double maintenanceCost) { this.maintenanceCost = maintenanceCost; }

    public String getServiceProvider() { return serviceProvider; }
    public void setServiceProvider(String serviceProvider) { this.serviceProvider = serviceProvider; }

    public String getMaintenanceStatus() { return maintenanceStatus; }
    public void setMaintenanceStatus(String maintenanceStatus) { this.maintenanceStatus = maintenanceStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
}