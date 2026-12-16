package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.MaintenanceRecord;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaintenanceDAO {

    private static final String BASE_SELECT = """
        SELECT m.*,
               v.registration_number, v.brand, v.model, v.manufacturing_year, v.variant, v.category, v.availability_status
          FROM maintenance m
          JOIN vehicles v ON m.vehicle_id = v.vehicle_id
        """;

    public MaintenanceRecord insert(Connection conn, MaintenanceRecord rec) throws SQLException {
        String sql = """
            INSERT INTO maintenance (
                vehicle_id, maintenance_date, completion_date, description,
                maintenance_cost, service_provider, maintenance_status
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            RETURNING maintenance_id, created_at
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rec.getVehicleId());
            ps.setDate(2, Date.valueOf(rec.getMaintenanceDate()));
            if (rec.getCompletionDate() != null) ps.setDate(3, Date.valueOf(rec.getCompletionDate()));
            else ps.setNull(3, Types.DATE);
            ps.setString(4, rec.getDescription());
            ps.setDouble(5, rec.getMaintenanceCost());
            ps.setString(6, rec.getServiceProvider());
            ps.setString(7, rec.getMaintenanceStatus());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    rec.setMaintenanceId(rs.getInt("maintenance_id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) rec.setCreatedAt(ts.toLocalDateTime());
                }
            }
            return rec;
        }
    }

    public boolean markCompleted(Connection conn, int maintenanceId, LocalDate completionDate) throws SQLException {
        String sql = "UPDATE maintenance SET maintenance_status = 'COMPLETED', completion_date = ? WHERE maintenance_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(completionDate));
            ps.setInt(2, maintenanceId);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<MaintenanceRecord> findById(int maintenanceId) {
        String sql = BASE_SELECT + " WHERE m.maintenance_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maintenanceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new AutoWorldException("Error fetching maintenance record: " + e.getMessage(), e);
        }
    }

    public List<MaintenanceRecord> findAll() {
        String sql = BASE_SELECT + " ORDER BY m.maintenance_id DESC";
        List<MaintenanceRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error loading maintenance history: " + e.getMessage(), e);
        }
    }

    private MaintenanceRecord mapRow(ResultSet rs) throws SQLException {
        MaintenanceRecord m = new MaintenanceRecord();
        m.setMaintenanceId(rs.getInt("maintenance_id"));
        m.setVehicleId(rs.getInt("vehicle_id"));
        m.setMaintenanceDate(rs.getDate("maintenance_date").toLocalDate());
        Date comp = rs.getDate("completion_date");
        if (comp != null) m.setCompletionDate(comp.toLocalDate());
        m.setDescription(rs.getString("description"));
        m.setMaintenanceCost(rs.getDouble("maintenance_cost"));
        m.setServiceProvider(rs.getString("service_provider"));
        m.setMaintenanceStatus(rs.getString("maintenance_status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) m.setCreatedAt(ts.toLocalDateTime());

        Vehicle v = VehicleFactory.createByCategory(rs.getString("category"));
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setRegistrationNumber(rs.getString("registration_number"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setManufacturingYear(rs.getInt("manufacturing_year"));
        v.setVariant(rs.getString("variant"));
        v.setAvailabilityStatus(rs.getString("availability_status"));
        m.setVehicle(v);

        return m;
    }
}