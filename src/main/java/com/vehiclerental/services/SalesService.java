package com.vehiclerental.services;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.dao.PaymentDAO;
import com.vehiclerental.dao.SaleDAO;
import com.vehiclerental.dao.VehicleDAO;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.exceptions.VehicleUnavailableException;
import com.vehiclerental.models.Payment;
import com.vehiclerental.models.Sale;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.utils.ValidationUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SalesService {

    private final SaleDAO saleDAO = new SaleDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public Sale recordSale(int vehicleId, int customerId, int handledByUserId,
                           LocalDate saleDate, String paymentMethod, String notes) {
        if (saleDate == null) {
            saleDate = LocalDate.now();
        }
        String cleanMethod = ValidationUtils.requireNonBlank(paymentMethod, "Payment method").toUpperCase();

        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Vehicle vehicle = vehicleDAO.findByIdForUpdate(conn, vehicleId)
                    .orElseThrow(() -> new ValidationException("Selected vehicle does not exist."));

                if (!vehicle.isAvailableForSale()) {
                    throw new VehicleUnavailableException(
                        "Vehicle " + vehicle.getShortTitle() + " is currently " + vehicle.getAvailabilityStatus() + " and cannot be sold."
                    );
                }

                double salePrice = vehicle.getSalePrice();
                double taxAmount = vehicle.calculateSaleTax();
                double totalAmount = vehicle.calculateTotalPurchaseAmount();

                String receiptNo = "AW-SALE-" + saleDate.format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                    + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

                Sale sale = new Sale();
                sale.setReceiptNumber(receiptNo);
                sale.setVehicleId(vehicleId);
                sale.setCustomerId(customerId);
                sale.setHandledBy(handledByUserId);
                sale.setSaleDate(saleDate);
                sale.setSalePrice(salePrice);
                sale.setTaxAmount(taxAmount);
                sale.setTotalAmount(totalAmount);
                sale.setPaymentMethod(cleanMethod);
                sale.setNotes(notes == null ? "" : notes.trim());

                saleDAO.insert(conn, sale);
                vehicleDAO.updateStatus(conn, vehicleId, "SOLD");

                Payment payment = new Payment();
                payment.setPaymentReference("PAY-SAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                payment.setCustomerId(customerId);
                payment.setSaleId(sale.getSaleId());
                payment.setPaymentType("VEHICLE_SALE");
                payment.setAmount(totalAmount);
                payment.setPaymentMethod(cleanMethod);
                payment.setNotes("Vehicle purchase receipt " + receiptNo + " (" + vehicle.getShortTitle() + ")");
                paymentDAO.insert(conn, payment);

                conn.commit();
                return saleDAO.findById(sale.getSaleId()).orElse(sale);
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof AutoWorldException awe) {
                    throw awe;
                }
                throw new AutoWorldException("Vehicle sale transaction failed and was rolled back: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Database error during vehicle sale: " + e.getMessage(), e);
        }
    }

    public List<Sale> getAllSales() {
        return saleDAO.findAll();
    }

    public List<Sale> searchSales(String keyword) {
        return saleDAO.searchSales(keyword);
    }

    public Optional<Sale> getSaleById(int saleId) {
        return saleDAO.findById(saleId);
    }
}