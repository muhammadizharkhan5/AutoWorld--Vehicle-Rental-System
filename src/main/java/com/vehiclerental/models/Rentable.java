package com.vehiclerental.models;

public interface Rentable {
    double calculateRentalCharge(int days);
    double calculateLateFeePerDay();
    double calculateInsuranceSurcharge(int days);
    boolean isAvailableForRent();
}