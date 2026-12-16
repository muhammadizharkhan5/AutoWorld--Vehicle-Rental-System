package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerDAO implements BaseDAO<Customer> {

    @Override
    public Customer save(Customer customer) {
        String sql = """
            INSERT INTO customers (full_name, phone_number, email, address, registration_date)
            VALUES (?, ?, ?, ?, ?)
            RETURNING customer_id, created_at
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhoneNumber());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());
            ps.setDate(5, Date.valueOf(customer.getRegistrationDate()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    customer.setCustomerId(rs.getInt("customer_id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) customer.setCreatedAt(ts.toLocalDateTime());
                }
            }
            return customer;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new AutoWorldException("A customer with this phone number or email already exists.", e);
            }
            throw new AutoWorldException("Failed to save customer: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Customer customer) {
        String sql = """
            UPDATE customers
               SET full_name = ?, phone_number = ?, email = ?, address = ?, registration_date = ?
             WHERE customer_id = ?
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhoneNumber());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());
            ps.setDate(5, Date.valueOf(customer.getRegistrationDate()));
            ps.setInt(6, customer.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new AutoWorldException("Another customer already uses that phone number or email.", e);
            }
            throw new AutoWorldException("Failed to update customer: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new AutoWorldException("Cannot delete customer because they have existing rentals, sales, or orders.", e);
            }
            throw new AutoWorldException("Failed to delete customer: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Customer> findById(int id) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AutoWorldException("Error finding customer: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customers ORDER BY customer_id DESC";
        List<Customer> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error listing customers: " + e.getMessage(), e);
        }
    }

    public List<Customer> searchCustomers(String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = """
            SELECT * FROM customers
             WHERE full_name ILIKE ?
                OR phone_number ILIKE ?
                OR email ILIKE ?
                OR address ILIKE ?
             ORDER BY full_name ASC
            """;
        List<Customer> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error searching customers: " + e.getMessage(), e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM customers";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new AutoWorldException("Error counting customers: " + e.getMessage(), e);
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setFullName(rs.getString("full_name"));
        c.setPhoneNumber(rs.getString("phone_number"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        Date regDate = rs.getDate("registration_date");
        if (regDate != null) c.setRegistrationDate(regDate.toLocalDate());
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) c.setCreatedAt(ts.toLocalDateTime());
        return c;
    }
}