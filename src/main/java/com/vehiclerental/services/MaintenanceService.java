package com.vehiclerental.services;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.dao.MaintenanceDAO;
import com.vehiclerental.dao.VehicleDAO;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.exceptions.VehicleUnavailableException;
import com.vehiclerental.models.MaintenanceRecord;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.utils.ValidationUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MaintenanceService {

    private final MaintenanceDAO maintenanceDAO = new MaintenanceDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();

    public MaintenanceRecord startMaintenance(int vehicleId, LocalDate maintenanceDate,
                                              String description, double cost, String serviceProvider) {
        String cleanDesc = ValidationUtils.requireNonBlank(description, "Maintenance description");
        String cleanProvider = ValidationUtils.requireNonBlank(serviceProvider, "Service provider");
        ValidationUtils.requireNonNegative(cost, "Maintenance cost");

        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Vehicle vehicle = vehicleDAO.findByIdForUpdate(conn, vehicleId)
                    .orElseThrow(() -> new ValidationException("Vehicle not found."));

                if ("RENTED".equalsIgnoreCase(vehicle.getAvailabilityStatus())) {
                    throw new VehicleUnavailableException("Cannot send a RENTED vehicle to maintenance until it is returned.");
                }
                if ("SOLD".equalsIgnoreCase(vehicle.getAvailabilityStatus())) {
                    throw new VehicleUnavailableException("Cannot send a SOLD vehicle to maintenance.");
                }

                MaintenanceRecord rec = new MaintenanceRecord();
                rec.setVehicleId(vehicleId);
                rec.setMaintenanceDate(maintenanceDate != null ? maintenanceDate : LocalDate.now());
                rec.setDescription(cleanDesc);
                rec.setMaintenanceCost(cost);
                rec.setServiceProvider(cleanProvider);
                rec.setMaintenanceStatus("IN_PROGRESS");

                maintenanceDAO.insert(conn, rec);
                vehicleDAO.updateStatus(conn, vehicleId, "MAINTENANCE");

                conn.commit();
                return rec;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof AutoWorldException awe) {
                    throw awe;
                }
                throw new AutoWorldException("Failed to log maintenance record: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Database error logging maintenance: " + e.getMessage(), e);
        }
    }

    public boolean completeMaintenance(int maintenanceId, LocalDate completionDate) {
        LocalDate doneDate = completionDate != null ? completionDate : LocalDate.now();
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                MaintenanceRecord rec = maintenanceDAO.findById(maintenanceId)
                    .orElseThrow(() -> new ValidationException("Maintenance record not found."));

                if ("COMPLETED".equalsIgnoreCase(rec.getMaintenanceStatus())) {
                    throw new ValidationException("This maintenance job is already completed.");
                }

                maintenanceDAO.markCompleted(conn, maintenanceId, doneDate);
                vehicleDAO.updateStatus(conn, rec.getVehicleId(), "AVAILABLE");

                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof AutoWorldException awe) {
                    throw awe;
                }
                throw new AutoWorldException("Failed to complete maintenance: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Database error completing maintenance: " + e.getMessage(), e);
        }
    }

    public List<MaintenanceRecord> getAllMaintenanceRecords() {
        return maintenanceDAO.findAll();
    }
}