package com.vehiclerental.models;

import com.vehiclerental.utils.ValidationUtils;

public class FamilySuvVehicle extends Vehicle {

    public FamilySuvVehicle() {
        super();
        setCategory("Family SUV");
    }

    @Override
    public double calculateRentalCharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        double base = getDailyRentalRate() * days;
        if (days >= 7) {
            base *= 0.90;
        }
        return Math.round(base + calculateInsuranceSurcharge(days));
    }

    @Override
    public double calculateInsuranceSurcharge(int days) {
        ValidationUtils.requirePositiveInt(days, "Rental days");
        return Math.round(getDailyRentalRate() * 0.06 * days);
    }

    @Override
    public double calculateLateFeePerDay() {
        return Math.round(getDailyRentalRate() * 1.30);
    }

    @Override
    public String getVehicleClassBadge() {
        return "FAMILY SUV 4x4";
    }
}