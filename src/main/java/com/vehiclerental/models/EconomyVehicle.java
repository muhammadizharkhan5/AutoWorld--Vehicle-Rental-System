package com.vehiclerental.models;

import com.vehiclerental.utils.ValidationUtils;

public class EconomyVehicle extends Vehicle {

    public EconomyVehicle() {
        super();
        setCategory("Economy");
    }

    @Override
    public double calculateRentalCharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        double base = getDailyRentalRate() * days;
        if (days >= 7) {
            base *= 0.85;
        }
        return Math.round(base);
    }

    @Override
    public double calculateInsuranceSurcharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        return 0.0;
    }

    @Override
    public double calculateLateFeePerDay() {
        return Math.round(getDailyRentalRate() * 1.20);
    }

    @Override
    public String getVehicleClassBadge() {
        return "ECONOMY VALUE";
    }
}