package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public Payment insert(Connection conn, Payment p) throws SQLException {
        String sql = """
            INSERT INTO payments (
                payment_reference, customer_id, rental_id, sale_id,
                payment_type, amount, payment_method, notes
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING payment_id, payment_date
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPaymentReference());
            ps.setInt(2, p.getCustomerId());
            if (p.getRentalId() != null) ps.setInt(3, p.getRentalId());
            else ps.setNull(3, Types.INTEGER);
            if (p.getSaleId() != null) ps.setInt(4, p.getSaleId());
            else ps.setNull(4, Types.INTEGER);
            ps.setString(5, p.getPaymentType());
            ps.setDouble(6, p.getAmount());
            ps.setString(7, p.getPaymentMethod());
            ps.setString(8, p.getNotes());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p.setPaymentId(rs.getInt("payment_id"));
                    Timestamp ts = rs.getTimestamp("payment_date");
                    if (ts != null) p.setPaymentDate(ts.toLocalDateTime());
                }
            }
            return p;
        }
    }

    public List<Payment> findAll() {
        String sql = """
            SELECT p.*, c.full_name AS customer_name
              FROM payments p
              JOIN customers c ON p.customer_id = c.customer_id
             ORDER BY p.payment_id DESC
            """;
        List<Payment> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Payment p = new Payment();
                p.setPaymentId(rs.getInt("payment_id"));
                p.setPaymentReference(rs.getString("payment_reference"));
                p.setCustomerId(rs.getInt("customer_id"));
                int rId = rs.getInt("rental_id");
                p.setRentalId(rs.wasNull() ? null : rId);
                int sId = rs.getInt("sale_id");
                p.setSaleId(rs.wasNull() ? null : sId);
                p.setPaymentType(rs.getString("payment_type"));
                p.setAmount(rs.getDouble("amount"));
                p.setPaymentMethod(rs.getString("payment_method"));
                Timestamp ts = rs.getTimestamp("payment_date");
                if (ts != null) p.setPaymentDate(ts.toLocalDateTime());
                p.setNotes(rs.getString("notes"));
                p.setCustomerName(rs.getString("customer_name"));
                list.add(p);
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error loading payments: " + e.getMessage(), e);
        }
    }
}