package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Feedback;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {

    public Feedback save(Feedback fb) {
        String sql = """
            INSERT INTO feedback (customer_id, vehicle_id, rating, comments, feedback_date)
            VALUES (?, ?, ?, ?, ?)
            RETURNING feedback_id, created_at
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fb.getCustomerId());
            ps.setInt(2, fb.getVehicleId());
            ps.setInt(3, fb.getRating());
            ps.setString(4, fb.getComments());
            ps.setDate(5, Date.valueOf(fb.getFeedbackDate()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    fb.setFeedbackId(rs.getInt("feedback_id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) fb.setCreatedAt(ts.toLocalDateTime());
                }
            }
            return fb;
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to save customer feedback: " + e.getMessage(), e);
        }
    }

    public List<Feedback> findAll() {
        String sql = """
            SELECT f.*,
                   c.full_name AS customer_name, c.phone_number AS customer_phone,
                   v.registration_number, v.brand, v.model, v.manufacturing_year, v.variant, v.category
              FROM feedback f
              JOIN customers c ON f.customer_id = c.customer_id
              JOIN vehicles v ON f.vehicle_id = v.vehicle_id
             ORDER BY f.feedback_id DESC
            """;
        List<Feedback> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Feedback f = new Feedback();
                f.setFeedbackId(rs.getInt("feedback_id"));
                f.setCustomerId(rs.getInt("customer_id"));
                f.setVehicleId(rs.getInt("vehicle_id"));
                f.setRating(rs.getInt("rating"));
                f.setComments(rs.getString("comments"));
                f.setFeedbackDate(rs.getDate("feedback_date").toLocalDate());
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) f.setCreatedAt(ts.toLocalDateTime());

                Customer c = new Customer();
                c.setCustomerId(rs.getInt("customer_id"));
                c.setFullName(rs.getString("customer_name"));
                c.setPhoneNumber(rs.getString("customer_phone"));
                f.setCustomer(c);

                Vehicle v = VehicleFactory.createByCategory(rs.getString("category"));
                v.setVehicleId(rs.getInt("vehicle_id"));
                v.setRegistrationNumber(rs.getString("registration_number"));
                v.setBrand(rs.getString("brand"));
                v.setModel(rs.getString("model"));
                v.setManufacturingYear(rs.getInt("manufacturing_year"));
                v.setVariant(rs.getString("variant"));
                f.setVehicle(v);

                list.add(f);
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error loading feedback list: " + e.getMessage(), e);
        }
    }

    public double getAverageRatingForVehicle(int vehicleId) {
        String sql = "SELECT COALESCE(AVG(rating), 0.0) FROM feedback WHERE vehicle_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Error calculating average rating: " + e.getMessage(), e);
        }
    }
}