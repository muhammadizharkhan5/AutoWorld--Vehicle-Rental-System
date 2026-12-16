package com.vehiclerental.models;

import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.utils.ValidationUtils;

public final class VehicleFactory {

    private VehicleFactory() {
    }

    public static Vehicle createByCategory(String category) {
        String clean = ValidationUtils.requireNonBlank(category, "Category");
        return switch (clean) {
            case "Luxury" -> new LuxuryVehicle();
            case "Family SUV" -> new FamilySuvVehicle();
            case "Economy" -> new EconomyVehicle();
            case "Truck" -> new TruckVehicle();
            case "Bus" -> new BusVehicle();
            case "Bike" -> new BikeVehicle();
            default -> throw new ValidationException("Unsupported vehicle category: " + category);
        };
    }

    public static Vehicle createFullVehicle(String registrationNumber, String brand, String model,
                                            int manufacturingYear, String variant, String category,
                                            String showroomCategory, String engine, String transmission,
                                            String fuelType, int mileageKm, int seatingCapacity,
                                            int horsepower, String vehicleCondition,
                                            double dailyRentalRate, double salePrice,
                                            String description, String imagePath,
                                            String imageAttribution, String availabilityStatus) {
        Vehicle vehicle = createByCategory(category);
        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setManufacturingYear(manufacturingYear);
        vehicle.setVariant(variant);
        vehicle.setCategory(category);
        vehicle.setShowroomCategory(showroomCategory);
        vehicle.setEngine(engine);
        vehicle.setTransmission(transmission);
        vehicle.setFuelType(fuelType);
        vehicle.setMileageKm(mileageKm);
        vehicle.setSeatingCapacity(seatingCapacity);
        vehicle.setHorsepower(horsepower);
        vehicle.setVehicleCondition(vehicleCondition);
        vehicle.setDailyRentalRate(dailyRentalRate);
        vehicle.setSalePrice(salePrice);
        vehicle.setDescription(description);
        vehicle.setImagePath(imagePath);
        vehicle.setImageAttribution(imageAttribution);
        vehicle.setAvailabilityStatus(availabilityStatus == null ? "AVAILABLE" : availabilityStatus);
        return vehicle;
    }
}