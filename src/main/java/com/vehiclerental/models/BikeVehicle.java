package com.vehiclerental.models;

import com.vehiclerental.utils.ValidationUtils;

public class BikeVehicle extends Vehicle {

    public BikeVehicle() {
        super();
        setCategory("Bike");
    }

    @Override
    public double calculateRentalCharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        double base = getDailyRentalRate() * days;
        if (days >= 5) {
            base *= 0.90;
        }
        return Math.round(base + calculateInsuranceSurcharge(days));
    }

    @Override
    public double calculateInsuranceSurcharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        return Math.round(getDailyRentalRate() * 0.03 * days);
    }

    @Override
    public double calculateLateFeePerDay() {
        return Math.round(getDailyRentalRate() * 1.25);
    }

    @Override
    public double calculateSaleTax() {
        return Math.round(getSalePrice() * 0.01);
    }

    @Override
    public String getVehicleClassBadge() {
        return "TWO-WHEELER";
    }
}