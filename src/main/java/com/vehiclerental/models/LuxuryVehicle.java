package com.vehiclerental.models;

import com.vehiclerental.utils.ValidationUtils;

public class LuxuryVehicle extends Vehicle {

    public LuxuryVehicle() {
        super();
        setCategory("Luxury");
    }

    @Override
    public double calculateRentalCharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        return Math.round((getDailyRentalRate() * days) + calculateInsuranceSurcharge(days));
    }

    @Override
    public double calculateInsuranceSurcharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        return Math.round(getDailyRentalRate() * 0.12 * days);
    }

    @Override
    public double calculateLateFeePerDay() {
        return Math.round(getDailyRentalRate() * 1.50);
    }

    @Override
    public double calculateSaleTax() {
        return Math.round(getSalePrice() * 0.04);
    }

    @Override
    public String getVehicleClassBadge() {
        return "EXECUTIVE LUXURY";
    }
}