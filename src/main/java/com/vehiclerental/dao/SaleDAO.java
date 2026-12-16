package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Sale;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SaleDAO {

    private static final String BASE_SELECT = """
        SELECT s.*,
               v.registration_number, v.brand, v.model, v.manufacturing_year, v.variant, v.category,
               v.engine, v.transmission, v.fuel_type,
               c.full_name AS customer_name, c.phone_number AS customer_phone, c.email AS customer_email, c.address AS customer_address,
               u.full_name AS handled_by_name
          FROM sales s
          JOIN vehicles v ON s.vehicle_id = v.vehicle_id
          JOIN customers c ON s.customer_id = c.customer_id
          JOIN users u ON s.handled_by = u.user_id
        """;

    public Sale insert(Connection conn, Sale sale) throws SQLException {
        String sql = """
            INSERT INTO sales (
                receipt_number, vehicle_id, customer_id, handled_by,
                sale_date, sale_price, tax_amount, total_amount, payment_method, notes
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING sale_id, created_at
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sale.getReceiptNumber());
            ps.setInt(2, sale.getVehicleId());
            ps.setInt(3, sale.getCustomerId());
            ps.setInt(4, sale.getHandledBy());
            ps.setDate(5, Date.valueOf(sale.getSaleDate()));
            ps.setDouble(6, sale.getSalePrice());
            ps.setDouble(7, sale.getTaxAmount());
            ps.setDouble(8, sale.getTotalAmount());
            ps.setString(9, sale.getPaymentMethod());
            ps.setString(10, sale.getNotes());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sale.setSaleId(rs.getInt("sale_id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) sale.setCreatedAt(ts.toLocalDateTime());
                }
            }
            return sale;
        }
    }

    public Optional<Sale> findById(int saleId) {
        String sql = BASE_SELECT + " WHERE s.sale_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapJoinedRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AutoWorldException("Error fetching sale record: " + e.getMessage(), e);
        }
    }

    public List<Sale> findAll() {
        String sql = BASE_SELECT + " ORDER BY s.sale_id DESC";
        List<Sale> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapJoinedRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error listing sales: " + e.getMessage(), e);
        }
    }

    public List<Sale> findByCustomerId(int customerId) {
        String sql = BASE_SELECT + " WHERE s.customer_id = ? ORDER BY s.sale_id DESC";
        List<Sale> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapJoinedRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error loading customer purchase history: " + e.getMessage(), e);
        }
    }

    public List<Sale> searchSales(String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = BASE_SELECT + """
             WHERE s.receipt_number ILIKE ?
                OR c.full_name ILIKE ?
                OR v.brand ILIKE ?
                OR v.model ILIKE ?
                OR v.registration_number ILIKE ?
             ORDER BY s.sale_id DESC
            """;
        List<Sale> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapJoinedRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error searching sales: " + e.getMessage(), e);
        }
    }

    private Sale mapJoinedRow(ResultSet rs) throws SQLException {
        Sale s = new Sale();
        s.setSaleId(rs.getInt("sale_id"));
        s.setReceiptNumber(rs.getString("receipt_number"));
        s.setVehicleId(rs.getInt("vehicle_id"));
        s.setCustomerId(rs.getInt("customer_id"));
        s.setHandledBy(rs.getInt("handled_by"));
        s.setSaleDate(rs.getDate("sale_date").toLocalDate());
        s.setSalePrice(rs.getDouble("sale_price"));
        s.setTaxAmount(rs.getDouble("tax_amount"));
        s.setTotalAmount(rs.getDouble("total_amount"));
        s.setPaymentMethod(rs.getString("payment_method"));
        s.setNotes(rs.getString("notes"));
        s.setHandledByName(rs.getString("handled_by_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) s.setCreatedAt(ts.toLocalDateTime());

        Vehicle v = VehicleFactory.createByCategory(rs.getString("category"));
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setRegistrationNumber(rs.getString("registration_number"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setManufacturingYear(rs.getInt("manufacturing_year"));
        v.setVariant(rs.getString("variant"));
        v.setEngine(rs.getString("engine"));
        v.setTransmission(rs.getString("transmission"));
        v.setFuelType(rs.getString("fuel_type"));
        v.setSalePrice(rs.getDouble("sale_price"));
        s.setVehicle(v);

        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setFullName(rs.getString("customer_name"));
        c.setPhoneNumber(rs.getString("customer_phone"));
        c.setEmail(rs.getString("customer_email"));
        c.setAddress(rs.getString("customer_address"));
        s.setCustomer(c);

        return s;
    }
}