package com.vehiclerental.models;

import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.utils.ValidationUtils;

import java.time.LocalDateTime;
import java.util.Set;

public abstract class Vehicle implements Identifiable, Rentable, Purchasable {

    public static final Set<String> VALID_STATUSES = Set.of("AVAILABLE", "RENTED", "SOLD", "MAINTENANCE");

    private int vehicleId;
    private String registrationNumber;
    private String brand;
    private String model;
    private int manufacturingYear;
    private String variant;
    private String category;
    private String showroomCategory;
    private String engine;
    private String transmission;
    private String fuelType;
    private int mileageKm;
    private int seatingCapacity;
    private int horsepower;
    private String vehicleCondition;
    private double dailyRentalRate;
    private double salePrice;
    private String description;
    private String imagePath;
    private String imageAttribution;
    private String availabilityStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Vehicle() {
        this.availabilityStatus = "AVAILABLE";
        this.vehicleCondition = "Excellent";
    }

    protected Vehicle(String registrationNumber, String brand, String model, int manufacturingYear,
                      String variant, String category, String showroomCategory, String engine,
                      String transmission, String fuelType, int mileageKm, int seatingCapacity,
                      int horsepower, String vehicleCondition, double dailyRentalRate,
                      double salePrice, String description, String imagePath,
                      String imageAttribution, String availabilityStatus) {
        setRegistrationNumber(registrationNumber);
        setBrand(brand);
        setModel(model);
        setManufacturingYear(manufacturingYear);
        setVariant(variant);
        setCategory(category);
        setShowroomCategory(showroomCategory);
        setEngine(engine);
        setTransmission(transmission);
        setFuelType(fuelType);
        setMileageKm(mileageKm);
        setSeatingCapacity(seatingCapacity);
        setHorsepower(horsepower);
        setVehicleCondition(vehicleCondition);
        setDailyRentalRate(dailyRentalRate);
        setSalePrice(salePrice);
        setDescription(description);
        setImagePath(imagePath);
        setImageAttribution(imageAttribution);
        setAvailabilityStatus(availabilityStatus == null ? "AVAILABLE" : availabilityStatus);
    }

    @Override
    public abstract double calculateRentalCharge(int days);

    @Override
    public abstract double calculateLateFeePerDay();

    @Override
    public abstract double calculateInsuranceSurcharge(int days);

    public abstract String getVehicleClassBadge();

    @Override
    public double calculateSaleTax() {
        return Math.round(salePrice * 0.025);
    }

    @Override
    public double calculateTotalPurchaseAmount() {
        return salePrice + calculateSaleTax();
    }

    @Override
    public boolean isAvailableForRent() {
        return "AVAILABLE".equalsIgnoreCase(availabilityStatus);
    }

    @Override
    public boolean isAvailableForSale() {
        return "AVAILABLE".equalsIgnoreCase(availabilityStatus);
    }

    public String getDisplayName() {
        return manufacturingYear + " " + brand + " " + model + (variant != null && !variant.isBlank() ? " " + variant : "");
    }

    public String getShortTitle() {
        return brand + " " + model + " (" + manufacturingYear + ")";
    }

    @Override
    public int getId() { return vehicleId; }

    @Override
    public void setId(int id) { this.vehicleId = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = ValidationUtils.requireNonBlank(registrationNumber, "Registration number").toUpperCase();
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) {
        this.brand = ValidationUtils.requireNonBlank(brand, "Brand");
    }

    public String getModel() { return model; }
    public void setModel(String model) {
        this.model = ValidationUtils.requireNonBlank(model, "Model");
    }

    public int getManufacturingYear() { return manufacturingYear; }
    public void setManufacturingYear(int manufacturingYear) {
        this.manufacturingYear = ValidationUtils.requireValidYear(manufacturingYear);
    }

    public String getVariant() { return variant; }
    public void setVariant(String variant) {
        this.variant = ValidationUtils.requireNonBlank(variant, "Variant");
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = ValidationUtils.requireNonBlank(category, "Category");
    }

    public String getShowroomCategory() { return showroomCategory; }
    public void setShowroomCategory(String showroomCategory) {
        this.showroomCategory = ValidationUtils.requireNonBlank(showroomCategory, "Showroom category");
    }

    public String getEngine() { return engine; }
    public void setEngine(String engine) {
        this.engine = ValidationUtils.requireNonBlank(engine, "Engine");
    }

    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) {
        this.transmission = ValidationUtils.requireNonBlank(transmission, "Transmission");
    }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) {
        this.fuelType = ValidationUtils.requireNonBlank(fuelType, "Fuel type");
    }

    public int getMileageKm() { return mileageKm; }
    public void setMileageKm(int mileageKm) {
        this.mileageKm = ValidationUtils.requireNonNegativeInt(mileageKm, "Mileage");
    }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int seatingCapacity) {
        this.seatingCapacity = ValidationUtils.requirePositiveInt(seatingCapacity, "Seating capacity");
    }

    public int getHorsepower() { return horsepower; }
    public void setHorsepower(int horsepower) {
        this.horsepower = ValidationUtils.requirePositiveInt(horsepower, "Horsepower");
    }

    public String getVehicleCondition() { return vehicleCondition; }
    public void setVehicleCondition(String vehicleCondition) {
        this.vehicleCondition = ValidationUtils.requireNonBlank(vehicleCondition, "Condition");
    }

    public double getDailyRentalRate() { return dailyRentalRate; }
    public void setDailyRentalRate(double dailyRentalRate) {
        this.dailyRentalRate = ValidationUtils.requirePositive(dailyRentalRate, "Daily rental rate");
    }

    @Override
    public double getSalePrice() { return salePrice; }
    public void setSalePrice(double salePrice) {
        this.salePrice = ValidationUtils.requirePositive(salePrice, "Sale price");
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = ValidationUtils.requireNonBlank(description, "Description");
    }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) {
        this.imagePath = (imagePath == null || imagePath.isBlank()) ? null : imagePath.trim();
    }

    public String getImageAttribution() { return imageAttribution; }
    public void setImageAttribution(String imageAttribution) {
        this.imageAttribution = (imageAttribution == null || imageAttribution.isBlank()) ? null : imageAttribution.trim();
    }

    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) {
        String normalized = ValidationUtils.requireNonBlank(availabilityStatus, "Availability status").toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new ValidationException("Invalid availability status: " + availabilityStatus);
        }
        this.availabilityStatus = normalized;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return getShortTitle() + " [" + registrationNumber + "]";
    }
}