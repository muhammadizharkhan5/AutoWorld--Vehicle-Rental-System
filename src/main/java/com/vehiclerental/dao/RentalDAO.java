package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Rental;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalDAO {

    private static final String BASE_SELECT = """
        SELECT r.*,
               v.registration_number, v.brand, v.model, v.manufacturing_year, v.variant, v.category,
               v.daily_rental_rate, v.sale_price, v.availability_status,
               c.full_name AS customer_name, c.phone_number AS customer_phone, c.email AS customer_email,
               u.full_name AS handled_by_name
          FROM rentals r
          JOIN vehicles v ON r.vehicle_id = v.vehicle_id
          JOIN customers c ON r.customer_id = c.customer_id
          JOIN users u ON r.handled_by = u.user_id
        """;

    public Rental insert(Connection conn, Rental rental) throws SQLException {
        String sql = """
            INSERT INTO rentals (
                vehicle_id, customer_id, handled_by, rental_date, due_date,
                daily_rate, base_amount, late_fee, total_amount, rental_status, notes
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING rental_id, created_at
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rental.getVehicleId());
            ps.setInt(2, rental.getCustomerId());
            ps.setInt(3, rental.getHandledBy());
            ps.setDate(4, Date.valueOf(rental.getRentalDate()));
            ps.setDate(5, Date.valueOf(rental.getDueDate()));
            ps.setDouble(6, rental.getDailyRate());
            ps.setDouble(7, rental.getBaseAmount());
            ps.setDouble(8, rental.getLateFee());
            ps.setDouble(9, rental.getTotalAmount());
            ps.setString(10, rental.getRentalStatus());
            ps.setString(11, rental.getNotes());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    rental.setRentalId(rs.getInt("rental_id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) rental.setCreatedAt(ts.toLocalDateTime());
                }
            }
            return rental;
        }
    }

    public boolean completeReturn(Connection conn, int rentalId, LocalDate returnDate,
                                  double lateFee, double totalAmount) throws SQLException {
        String sql = """
            UPDATE rentals
               SET return_date = ?, late_fee = ?, total_amount = ?, rental_status = 'COMPLETED'
             WHERE rental_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setDouble(2, lateFee);
            ps.setDouble(3, totalAmount);
            ps.setInt(4, rentalId);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<Rental> findById(int rentalId) {
        String sql = BASE_SELECT + " WHERE r.rental_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rentalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapJoinedRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AutoWorldException("Error fetching rental: " + e.getMessage(), e);
        }
    }

    public List<Rental> findAll() {
        String sql = BASE_SELECT + " ORDER BY r.rental_id DESC";
        return executeQueryList(sql);
    }

    public List<Rental> findByStatus(String status) {
        String sql = BASE_SELECT + " WHERE r.rental_status = ? ORDER BY r.rental_id DESC";
        List<Rental> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapJoinedRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error filtering rentals: " + e.getMessage(), e);
        }
    }

    public List<Rental> findByCustomerId(int customerId) {
        String sql = BASE_SELECT + " WHERE r.customer_id = ? ORDER BY r.rental_id DESC";
        List<Rental> list = new ArrayList<>();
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
            throw new AutoWorldException("Error loading customer rental history: " + e.getMessage(), e);
        }
    }

    public List<Rental> searchRentals(String keyword, String statusFilter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (c.full_name ILIKE ? OR c.phone_number ILIKE ? OR v.brand ILIKE ? OR v.model ILIKE ? OR v.registration_number ILIKE ?) ");
            String p = "%" + keyword.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            sql.append("AND r.rental_status = ? ");
            params.add(statusFilter.trim().toUpperCase());
        }
        sql.append("ORDER BY r.rental_id DESC");

        List<Rental> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapJoinedRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error searching rentals: " + e.getMessage(), e);
        }
    }

    private List<Rental> executeQueryList(String sql) {
        List<Rental> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapJoinedRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error querying rentals: " + e.getMessage(), e);
        }
    }

    private Rental mapJoinedRow(ResultSet rs) throws SQLException {
        Rental r = new Rental();
        r.setRentalId(rs.getInt("rental_id"));
        r.setVehicleId(rs.getInt("vehicle_id"));
        r.setCustomerId(rs.getInt("customer_id"));
        r.setHandledBy(rs.getInt("handled_by"));
        r.setRentalDate(rs.getDate("rental_date").toLocalDate());
        r.setDueDate(rs.getDate("due_date").toLocalDate());
        Date ret = rs.getDate("return_date");
        if (ret != null) r.setReturnDate(ret.toLocalDate());
        r.setDailyRate(rs.getDouble("daily_rate"));
        r.setBaseAmount(rs.getDouble("base_amount"));
        r.setLateFee(rs.getDouble("late_fee"));
        r.setTotalAmount(rs.getDouble("total_amount"));
        r.setRentalStatus(rs.getString("rental_status"));
        r.setNotes(rs.getString("notes"));
        r.setHandledByName(rs.getString("handled_by_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());

        Vehicle v = VehicleFactory.createByCategory(rs.getString("category"));
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setRegistrationNumber(rs.getString("registration_number"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setManufacturingYear(rs.getInt("manufacturing_year"));
        v.setVariant(rs.getString("variant"));
        v.setDailyRentalRate(rs.getDouble("daily_rental_rate"));
        v.setSalePrice(rs.getDouble("sale_price"));
        v.setAvailabilityStatus(rs.getString("availability_status"));
        r.setVehicle(v);

        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setFullName(rs.getString("customer_name"));
        c.setPhoneNumber(rs.getString("customer_phone"));
        c.setEmail(rs.getString("customer_email"));
        r.setCustomer(c);

        return r;
    }
}