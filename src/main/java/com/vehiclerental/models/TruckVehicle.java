package com.vehiclerental.models;

import com.vehiclerental.utils.ValidationUtils;

public class TruckVehicle extends Vehicle {

    public TruckVehicle() {
        super();
        setCategory("Truck");
    }

    @Override
    public double calculateRentalCharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        return Math.round((getDailyRentalRate() * days) + calculateInsuranceSurcharge(days));
    }

    @Override
    public double calculateInsuranceSurcharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        return Math.round(getDailyRentalRate() * 0.10 * days);
    }

    @Override
    public double calculateLateFeePerDay() {
        return Math.round(getDailyRentalRate() * 1.40);
    }

    @Override
    public String getVehicleClassBadge() {
        return "COMMERCIAL TRUCK";
    }
}