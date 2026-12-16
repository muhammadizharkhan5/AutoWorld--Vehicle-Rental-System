package com.vehiclerental.models;

public interface Purchasable {
    double getSalePrice();
    double calculateSaleTax();
    double calculateTotalPurchaseAmount();
    boolean isAvailableForSale();
}