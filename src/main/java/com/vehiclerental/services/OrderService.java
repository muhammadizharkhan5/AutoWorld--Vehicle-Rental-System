package com.vehiclerental.services;

import com.vehiclerental.dao.OrderDAO;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.models.VehicleOrder;
import com.vehiclerental.utils.ValidationUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class OrderService {

    private static final Set<String> VALID_ORDER_STATUSES = Set.of(
        "PENDING", "IMPORT_SCHEDULED", "APPROVED", "READY_FOR_PICKUP", "REJECTED", "COMPLETED"
    );
    private final OrderDAO orderDAO = new OrderDAO();

    public VehicleOrder createOrder(int customerId, int vehicleId, String orderType, LocalDate orderDate, String notes) {
        if (customerId <= 0 || vehicleId <= 0) {
            throw new ValidationException("Both customer and vehicle must be selected.");
        }
        String cleanType = ValidationUtils.requireNonBlank(orderType, "Order type").toUpperCase();

        VehicleOrder order = new VehicleOrder();
        order.setOrderNumber("AW-ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        order.setCustomerId(customerId);
        order.setVehicleId(vehicleId);
        order.setOrderType(cleanType);
        order.setOrderDate(orderDate != null ? orderDate : LocalDate.now());
        order.setOrderStatus("PENDING");
        order.setNotes(notes == null ? "" : notes.trim());

        return orderDAO.save(order);
    }

    public VehicleOrder createImportOrder(int customerId, Integer optionalVehicleId, String vehicleSpec,
                                          String orderType, LocalDate visitDate, String visitTime, String notes) {
        if (customerId <= 0) {
            throw new ValidationException("Customer profile is required to place an import order.");
        }
        String cleanSpec = ValidationUtils.requireNonBlank(vehicleSpec, "Vehicle to Import");
        String cleanType = ValidationUtils.requireNonBlank(orderType, "Order Purpose").toUpperCase();
        if (visitDate == null) {
            throw new ValidationException("Scheduled Showroom Visit Date is required.");
        }
        if (visitDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Visit Date cannot be in the past.");
        }
        String cleanTime = ValidationUtils.requireNonBlank(visitTime, "Showroom Visit Time");

        VehicleOrder order = new VehicleOrder();
        order.setOrderNumber("AW-IMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        order.setCustomerId(customerId);
        order.setVehicleId(optionalVehicleId);
        order.setImportVehicleDetails(cleanSpec);
        order.setOrderType(cleanType);
        order.setOrderDate(LocalDate.now());
        order.setScheduledVisitDate(visitDate);
        order.setScheduledVisitTime(cleanTime);
        order.setOrderStatus("IMPORT_SCHEDULED");
        order.setNotes(notes == null || notes.isBlank()
            ? "Import booked — Visit showroom on " + visitDate + " at " + cleanTime
            : notes.trim());

        return orderDAO.save(order);
    }

    public boolean scheduleVisitAndStatus(int orderId, LocalDate visitDate, String visitTime, String newStatus, String notes) {
        String normalized = ValidationUtils.requireNonBlank(newStatus, "Order status").toUpperCase();
        if (!VALID_ORDER_STATUSES.contains(normalized)) {
            throw new ValidationException("Unsupported order status: " + newStatus);
        }
        if (visitDate == null) {
            throw new ValidationException("Please provide a valid Showroom Visit Date (YYYY-MM-DD).");
        }
        String cleanTime = ValidationUtils.requireNonBlank(visitTime, "Showroom Visit Time");
        return orderDAO.updateVisitScheduleAndStatus(orderId, visitDate, cleanTime, normalized, notes == null ? "" : notes.trim());
    }

    public boolean markImportedCarArrivedInFleet(int orderId, int newVehicleId, String regNumber) {
        return orderDAO.linkArrivedVehicle(
            orderId,
            newVehicleId,
            "READY_FOR_PICKUP",
            "Imported vehicle arrived & added to Showroom Inventory [Reg: " + regNumber + "]"
        );
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        String normalized = ValidationUtils.requireNonBlank(newStatus, "Order status").toUpperCase();
        if (!VALID_ORDER_STATUSES.contains(normalized)) {
            throw new ValidationException("Unsupported order status: " + newStatus);
        }
        return orderDAO.updateStatus(orderId, normalized);
    }

    public boolean deleteOrder(int orderId) {
        AuthService.requireAdmin();
        if (orderId <= 0) {
            throw new ValidationException("Invalid order selected for deletion.");
        }
        return orderDAO.deleteById(orderId);
    }

    public List<VehicleOrder> getAllOrders() {
        return orderDAO.findAll();
    }
}