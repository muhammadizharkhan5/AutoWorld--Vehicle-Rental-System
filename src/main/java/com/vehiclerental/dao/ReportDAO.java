package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        String sql = """
            SELECT
                (SELECT COUNT(*) FROM vehicles) AS total_vehicles,
                (SELECT COUNT(*) FROM vehicles WHERE availability_status = 'AVAILABLE') AS available_vehicles,
                (SELECT COUNT(*) FROM vehicles WHERE availability_status = 'RENTED') AS rented_vehicles,
                (SELECT COUNT(*) FROM vehicles WHERE availability_status = 'SOLD') AS sold_vehicles,
                (SELECT COUNT(*) FROM vehicles WHERE availability_status = 'MAINTENANCE') AS maintenance_vehicles,
                (SELECT COUNT(*) FROM customers) AS total_customers,
                (SELECT COUNT(*) FROM rentals WHERE rental_status IN ('ACTIVE', 'OVERDUE')) AS active_rentals,
                (SELECT COUNT(*) FROM rentals WHERE rental_status = 'COMPLETED') AS completed_rentals,
                (SELECT COALESCE(SUM(total_amount), 0) FROM sales) AS total_sales_revenue,
                (SELECT COALESCE(SUM(total_amount), 0) FROM rentals) AS total_rental_revenue,
                (SELECT COALESCE(SUM(maintenance_cost), 0) FROM maintenance) AS total_maintenance_expenses
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.put("totalVehicles", rs.getInt("total_vehicles"));
                stats.put("availableVehicles", rs.getInt("available_vehicles"));
                stats.put("rentedVehicles", rs.getInt("rented_vehicles"));
                stats.put("soldVehicles", rs.getInt("sold_vehicles"));
                stats.put("maintenanceVehicles", rs.getInt("maintenance_vehicles"));
                stats.put("totalCustomers", rs.getInt("total_customers"));
                stats.put("activeRentals", rs.getInt("active_rentals"));
                stats.put("completedRentals", rs.getInt("completed_rentals"));
                stats.put("totalSalesRevenue", rs.getDouble("total_sales_revenue"));
                stats.put("totalRentalRevenue", rs.getDouble("total_rental_revenue"));
                stats.put("totalMaintenanceExpenses", rs.getDouble("total_maintenance_expenses"));
            }
            return stats;
        } catch (SQLException e) {
            throw new AutoWorldException("Error fetching dashboard statistics: " + e.getMessage(), e);
        }
    }

    public List<Object[]> getRecentTransactions(int limit) {
        String sql = """
            SELECT p.payment_reference,
                   p.payment_type,
                   c.full_name AS customer_name,
                   p.amount,
                   p.payment_method,
                   p.payment_date,
                   COALESCE(p.notes, '') AS notes
              FROM payments p
              JOIN customers c ON p.customer_id = c.customer_id
             ORDER BY p.payment_date DESC, p.payment_id DESC
             LIMIT ?
            """;
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("payment_reference"),
                        rs.getString("payment_type"),
                        rs.getString("customer_name"),
                        rs.getDouble("amount"),
                        rs.getString("payment_method"),
                        rs.getTimestamp("payment_date").toLocalDateTime(),
                        rs.getString("notes")
                    });
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new AutoWorldException("Error fetching recent transactions: " + e.getMessage(), e);
        }
    }
}