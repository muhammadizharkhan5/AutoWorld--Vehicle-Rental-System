package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleFactory;
import com.vehiclerental.models.VehicleOrder;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    static {
        try (Connection conn = DatabaseConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE vehicle_orders ALTER COLUMN vehicle_id DROP NOT NULL");
            stmt.execute("ALTER TABLE vehicle_orders DROP CONSTRAINT IF EXISTS vehicle_orders_order_status_check");
            stmt.execute("ALTER TABLE vehicle_orders DROP CONSTRAINT IF EXISTS vehicle_orders_order_type_check");
            stmt.execute("ALTER TABLE vehicle_orders ADD COLUMN IF NOT EXISTS import_vehicle_details VARCHAR(200)");
            stmt.execute("ALTER TABLE vehicle_orders ADD COLUMN IF NOT EXISTS scheduled_visit_date DATE");
            stmt.execute("ALTER TABLE vehicle_orders ADD COLUMN IF NOT EXISTS scheduled_visit_time VARCHAR(40)");
        } catch (Exception ignored) {
        }
    }

    public VehicleOrder save(VehicleOrder order) {
        String sql = """
            INSERT INTO vehicle_orders
            (order_number, customer_id, vehicle_id, order_type, order_date, order_status, notes,
             import_vehicle_details, scheduled_visit_date, scheduled_visit_time)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING order_id
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, order.getOrderNumber());
            ps.setInt(2, order.getCustomerId());
            if (order.getVehicleId() != null && order.getVehicleId() > 0) {
                ps.setInt(3, order.getVehicleId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, order.getOrderType());
            ps.setDate(5, Date.valueOf(order.getOrderDate()));
            ps.setString(6, order.getOrderStatus());
            ps.setString(7, order.getNotes());
            ps.setString(8, order.getImportVehicleDetails());
            if (order.getScheduledVisitDate() != null) {
                ps.setDate(9, Date.valueOf(order.getScheduledVisitDate()));
            } else {
                ps.setNull(9, Types.DATE);
            }
            ps.setString(10, order.getScheduledVisitTime());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    order.setOrderId(rs.getInt(1));
                }
            }
            return order;
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to save vehicle order: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(int orderId, String newStatus) {
        String sql = "UPDATE vehicle_orders SET order_status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to update order status: " + e.getMessage(), e);
        }
    }

    public boolean updateVisitScheduleAndStatus(int orderId, LocalDate visitDate, String visitTime, String status, String notes) {
        String sql = """
            UPDATE vehicle_orders
            SET scheduled_visit_date = ?, scheduled_visit_time = ?, order_status = ?, notes = ?
            WHERE order_id = ?
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (visitDate != null) {
                ps.setDate(1, Date.valueOf(visitDate));
            } else {
                ps.setNull(1, Types.DATE);
            }
            ps.setString(2, visitTime);
            ps.setString(3, status);
            ps.setString(4, notes);
            ps.setInt(5, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to update showroom visit schedule: " + e.getMessage(), e);
        }
    }

    public boolean linkArrivedVehicle(int orderId, int vehicleId, String newStatus, String notes) {
        String sql = "UPDATE vehicle_orders SET vehicle_id = ?, order_status = ?, notes = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setString(2, newStatus);
            ps.setString(3, notes);
            ps.setInt(4, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to link arrived vehicle to order: " + e.getMessage(), e);
        }
    }

    public boolean deleteById(int orderId) {
        String sql = "DELETE FROM vehicle_orders WHERE order_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to delete vehicle order: " + e.getMessage(), e);
        }
    }

    public List<VehicleOrder> findAll() {
        String sql = """
            SELECT o.*,
                   c.full_name AS cust_name, c.phone_number AS cust_phone, c.email AS cust_email, c.address AS cust_addr,
                   v.registration_number, v.brand, v.model, v.manufacturing_year, v.variant, v.category,
                   v.showroom_category, v.engine, v.transmission, v.fuel_type, v.mileage_km,
                   v.seating_capacity, v.horsepower, v.vehicle_condition, v.daily_rental_rate,
                   v.sale_price, v.description, v.image_path, v.image_attribution, v.availability_status
            FROM vehicle_orders o
            JOIN customers c ON o.customer_id = c.customer_id
            LEFT JOIN vehicles v ON o.vehicle_id = v.vehicle_id
            ORDER BY o.order_id DESC
            """;
        List<VehicleOrder> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                VehicleOrder o = new VehicleOrder();
                o.setOrderId(rs.getInt("order_id"));
                o.setOrderNumber(rs.getString("order_number"));
                o.setCustomerId(rs.getInt("customer_id"));
                int vid = rs.getInt("vehicle_id");
                o.setVehicleId(rs.wasNull() ? null : vid);
                o.setOrderType(rs.getString("order_type"));
                Date od = rs.getDate("order_date");
                if (od != null) o.setOrderDate(od.toLocalDate());
                o.setOrderStatus(rs.getString("order_status"));
                o.setNotes(rs.getString("notes"));
                o.setImportVehicleDetails(rs.getString("import_vehicle_details"));
                Date vd = rs.getDate("scheduled_visit_date");
                if (vd != null) o.setScheduledVisitDate(vd.toLocalDate());
                o.setScheduledVisitTime(rs.getString("scheduled_visit_time"));

                Customer cust = new Customer();
                cust.setCustomerId(o.getCustomerId());
                cust.setFullName(rs.getString("cust_name"));
                cust.setPhoneNumber(rs.getString("cust_phone"));
                cust.setEmail(rs.getString("cust_email"));
                cust.setAddress(rs.getString("cust_addr"));
                o.setCustomer(cust);

                if (o.getVehicleId() != null && rs.getString("brand") != null) {
                    Vehicle v = VehicleFactory.createFullVehicle(
                        rs.getString("registration_number"),
                        rs.getString("brand"),
                        rs.getString("model"),
                        rs.getInt("manufacturing_year"),
                        rs.getString("variant"),
                        rs.getString("category"),
                        rs.getString("showroom_category"),
                        rs.getString("engine"),
                        rs.getString("transmission"),
                        rs.getString("fuel_type"),
                        rs.getInt("mileage_km"),
                        rs.getInt("seating_capacity"),
                        rs.getInt("horsepower"),
                        rs.getString("vehicle_condition"),
                        rs.getDouble("daily_rental_rate"),
                        rs.getDouble("sale_price"),
                        rs.getString("description"),
                        rs.getString("image_path"),
                        rs.getString("image_attribution"),
                        rs.getString("availability_status")
                    );
                    v.setVehicleId(o.getVehicleId());
                    o.setVehicle(v);
                }
                list.add(o);
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to load orders: " + e.getMessage(), e);
        }
        return list;
    }
}