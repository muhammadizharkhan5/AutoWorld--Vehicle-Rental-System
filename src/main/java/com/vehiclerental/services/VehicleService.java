package com.vehiclerental.services;

import com.vehiclerental.dao.VehicleDAO;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.utils.VehicleImageManager;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

public class VehicleService {

    private final VehicleDAO vehicleDAO = new VehicleDAO();

    public List<Vehicle> getAllVehicles() {
        return vehicleDAO.findAll();
    }

    public List<Vehicle> getAvailableVehicles() {
        return vehicleDAO.findAvailableVehicles();
    }

    public List<Vehicle> searchVehicles(String keyword, String category, String status) {
        return vehicleDAO.searchVehicles(keyword, category, status);
    }

    public Optional<Vehicle> getVehicleById(int vehicleId) {
        return vehicleDAO.findById(vehicleId);
    }

    public Vehicle addVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new ValidationException("Vehicle details cannot be null.");
        }
        return vehicleDAO.save(vehicle);
    }

    public boolean updateVehicle(Vehicle vehicle) {
        if (vehicle == null || vehicle.getVehicleId() <= 0) {
            throw new ValidationException("Valid vehicle ID is required for update.");
        }
        return vehicleDAO.update(vehicle);
    }

    public boolean deleteVehicle(int vehicleId) {
        Vehicle existing = vehicleDAO.findById(vehicleId)
            .orElseThrow(() -> new ValidationException("Vehicle not found."));

        if ("RENTED".equalsIgnoreCase(existing.getAvailabilityStatus())) {
            throw new ValidationException("Cannot delete a vehicle that is currently RENTED.");
        }
        if ("SOLD".equalsIgnoreCase(existing.getAvailabilityStatus())) {
            throw new ValidationException("Cannot delete a vehicle that has already been SOLD.");
        }
        return vehicleDAO.delete(vehicleId);
    }

    public String uploadVehiclePhoto(Vehicle vehicle, File imageFile) {
        String relativePath = VehicleImageManager.assignManualImage(vehicle, imageFile);
        String attribution = "Uploaded by Showroom Staff";
        vehicleDAO.updateImage(vehicle.getVehicleId(), relativePath, attribution);
        vehicle.setImagePath(relativePath);
        vehicle.setImageAttribution(attribution);
        return relativePath;
    }

    public boolean fetchRealPhotoFromWeb(Vehicle vehicle) {
        Optional<String> fetched = VehicleImageManager.autoFetchFromWikimedia(vehicle);
        if (fetched.isPresent()) {
            String path = fetched.get();
            vehicleDAO.updateImage(vehicle.getVehicleId(), path, vehicle.getImageAttribution());
            vehicle.setImagePath(path);
            return true;
        }
        return false;
    }

    public int batchAutoFetchMissingPhotos(int maxCount, BiConsumer<Integer, Integer> progressCallback) {
        List<Vehicle> all = vehicleDAO.findAll();
        List<Vehicle> targets = all.stream()
            .filter(v -> v.getImagePath() == null || v.getImagePath().isBlank() || !new File(v.getImagePath()).exists())
            .limit(maxCount)
            .toList();

        int total = targets.size();
        int successCount = 0;
        for (int i = 0; i < total; i++) {
            Vehicle v = targets.get(i);
            if (fetchRealPhotoFromWeb(v)) {
                successCount++;
            }
            if (progressCallback != null) {
                progressCallback.accept(i + 1, total);
            }
        }
        return successCount;
    }
}