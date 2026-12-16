package com.vehiclerental.services;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.dao.PaymentDAO;
import com.vehiclerental.dao.RentalDAO;
import com.vehiclerental.dao.VehicleDAO;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.exceptions.VehicleUnavailableException;
import com.vehiclerental.models.Payment;
import com.vehiclerental.models.Rental;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.utils.ValidationUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class RentalService {

    private final RentalDAO rentalDAO = new RentalDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public double calculateRentalQuote(Vehicle vehicle, LocalDate rentalDate, LocalDate dueDate) {
        ValidationUtils.requireValidDateRange(rentalDate, dueDate);
        int days = (int) Math.max(1, ChronoUnit.DAYS.between(rentalDate, dueDate));
        return calculateRentalQuote(vehicle, days);
    }

    public double calculateRentalQuote(Vehicle vehicle, int days) {
        if (vehicle == null) {
            throw new ValidationException("Please select a vehicle.");
        }
        ValidationUtils.requirePositiveInt(days, "Rental duration");
        return vehicle.calculateRentalCharge(days);
    }

    public Rental createRental(int vehicleId, int customerId, int handledByUserId,
                               LocalDate rentalDate, LocalDate dueDate,
                               String paymentMethod, String notes) {
        ValidationUtils.requireValidDateRange(rentalDate, dueDate);
        String cleanMethod = ValidationUtils.requireNonBlank(paymentMethod, "Payment method").toUpperCase();

        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Vehicle vehicle = vehicleDAO.findByIdForUpdate(conn, vehicleId)
                    .orElseThrow(() -> new ValidationException("Selected vehicle does not exist."));

                if (!vehicle.isAvailableForRent()) {
                    throw new VehicleUnavailableException(
                        "Vehicle " + vehicle.getShortTitle() + " is currently " + vehicle.getAvailabilityStatus() + " and cannot be rented."
                    );
                }

                int days = (int) Math.max(1, ChronoUnit.DAYS.between(rentalDate, dueDate));
                double baseAmount = vehicle.calculateRentalCharge(days);

                Rental rental = new Rental();
                rental.setVehicleId(vehicleId);
                rental.setCustomerId(customerId);
                rental.setHandledBy(handledByUserId);
                rental.setRentalDate(rentalDate);
                rental.setDueDate(dueDate);
                rental.setDailyRate(vehicle.getDailyRentalRate());
                rental.setBaseAmount(baseAmount);
                rental.setLateFee(0.0);
                rental.setTotalAmount(baseAmount);
                rental.setRentalStatus("ACTIVE");
                rental.setNotes(notes == null ? "" : notes.trim());

                rentalDAO.insert(conn, rental);
                vehicleDAO.updateStatus(conn, vehicleId, "RENTED");

                Payment payment = new Payment();
                payment.setPaymentReference("PAY-RNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                payment.setCustomerId(customerId);
                payment.setRentalId(rental.getRentalId());
                payment.setPaymentType("RENTAL_ADVANCE");
                payment.setAmount(baseAmount);
                payment.setPaymentMethod(cleanMethod);
                payment.setNotes("Rental booking #" + rental.getRentalId() + " (" + vehicle.getShortTitle() + ")");
                paymentDAO.insert(conn, payment);

                conn.commit();
                return rental;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof AutoWorldException awe) {
                    throw awe;
                }
                throw new AutoWorldException("Rental transaction failed and was rolled back: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Database error during rental creation: " + e.getMessage(), e);
        }
    }

    public Rental returnVehicle(int rentalId, LocalDate returnDate, String paymentMethod) {
        if (returnDate == null) {
            throw new ValidationException("Return date is required.");
        }
        String cleanMethod = ValidationUtils.requireNonBlank(paymentMethod, "Payment method").toUpperCase();

        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Rental rental = rentalDAO.findById(rentalId)
                    .orElseThrow(() -> new ValidationException("Rental record #" + rentalId + " not found."));

                if ("COMPLETED".equalsIgnoreCase(rental.getRentalStatus())) {
                    throw new ValidationException("This rental has already been completed.");
                }
                if (returnDate.isBefore(rental.getRentalDate())) {
                    throw new ValidationException("Return date cannot be earlier than rental date (" + rental.getRentalDate() + ").");
                }

                Vehicle vehicle = vehicleDAO.findByIdForUpdate(conn, rental.getVehicleId())
                    .orElseThrow(() -> new ValidationException("Associated vehicle not found."));

                int overdueDays = rental.calculateOverdueDays(returnDate);
                double lateFee = overdueDays * vehicle.calculateLateFeePerDay();
                double finalTotal = rental.getBaseAmount() + lateFee;

                rentalDAO.completeReturn(conn, rentalId, returnDate, lateFee, finalTotal);
                vehicleDAO.updateStatus(conn, vehicle.getVehicleId(), "AVAILABLE");

                if (lateFee > 0) {
                    Payment latePayment = new Payment();
                    latePayment.setPaymentReference("PAY-LAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    latePayment.setCustomerId(rental.getCustomerId());
                    latePayment.setRentalId(rentalId);
                    latePayment.setPaymentType("LATE_FEE");
                    latePayment.setAmount(lateFee);
                    latePayment.setPaymentMethod(cleanMethod);
                    latePayment.setNotes("Late return fee (" + overdueDays + " overdue day(s)) for Rental #" + rentalId);
                    paymentDAO.insert(conn, latePayment);
                }

                conn.commit();
                rental.setReturnDate(returnDate);
                rental.setLateFee(lateFee);
                rental.setTotalAmount(finalTotal);
                rental.setRentalStatus("COMPLETED");
                return rental;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof AutoWorldException awe) {
                    throw awe;
                }
                throw new AutoWorldException("Vehicle return transaction failed: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Database error during vehicle return: " + e.getMessage(), e);
        }
    }

    public List<Rental> getAllRentals() {
        return rentalDAO.findAll();
    }

    public List<Rental> getActiveRentals() {
        return rentalDAO.findByStatus("ACTIVE");
    }

    public List<Rental> getCompletedRentals() {
        return rentalDAO.findByStatus("COMPLETED");
    }

    public List<Rental> getOverdueRentals() {
        LocalDate today = LocalDate.now();
        return getActiveRentals().stream()
            .filter(r -> r.calculateOverdueDays(today) > 0)
            .toList();
    }

    public double getTotalOverdueLateFees() {
        LocalDate today = LocalDate.now();
        return getOverdueRentals().stream()
            .mapToDouble(r -> r.calculateOverdueDays(today) * r.getVehicle().calculateLateFeePerDay())
            .sum();
    }

    public List<Rental> searchRentals(String keyword, String statusFilter) {
        return rentalDAO.searchRentals(keyword, statusFilter);
    }
}