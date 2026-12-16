package com.vehiclerental.dao;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehicleDAO implements BaseDAO<Vehicle> {

    @Override
    public Vehicle save(Vehicle v) {
        String sql = """
            INSERT INTO vehicles (
                registration_number, brand, model, manufacturing_year, variant,
                category, showroom_category, engine, transmission, fuel_type,
                mileage_km, seating_capacity, horsepower, vehicle_condition,
                daily_rental_rate, sale_price, description, image_path,
                image_attribution, availability_status
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING vehicle_id, created_at, updated_at
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindVehicleParams(ps, v);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    v.setVehicleId(rs.getInt("vehicle_id"));
                    Timestamp cTs = rs.getTimestamp("created_at");
                    Timestamp uTs = rs.getTimestamp("updated_at");
                    if (cTs != null) v.setCreatedAt(cTs.toLocalDateTime());
                    if (uTs != null) v.setUpdatedAt(uTs.toLocalDateTime());
                }
            }
            return v;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new AutoWorldException("A vehicle with registration number '" + v.getRegistrationNumber() + "' already exists.", e);
            }
            throw new AutoWorldException("Failed to save vehicle: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Vehicle v) {
        String sql = """
            UPDATE vehicles SET
                registration_number = ?, brand = ?, model = ?, manufacturing_year = ?,
                variant = ?, category = ?, showroom_category = ?, engine = ?,
                transmission = ?, fuel_type = ?, mileage_km = ?, seating_capacity = ?,
                horsepower = ?, vehicle_condition = ?, daily_rental_rate = ?,
                sale_price = ?, description = ?, image_path = ?,
                image_attribution = ?, availability_status = ?, updated_at = CURRENT_TIMESTAMP
             WHERE vehicle_id = ?
            """;
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindVehicleParams(ps, v);
            ps.setInt(21, v.getVehicleId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new AutoWorldException("Another vehicle already uses registration number '" + v.getRegistrationNumber() + "'.", e);
            }
            throw new AutoWorldException("Failed to update vehicle: " + e.getMessage(), e);
        }
    }

    public boolean updateImage(int vehicleId, String imagePath, String attribution) {
        String sql = "UPDATE vehicles SET image_path = ?, image_attribution = ?, updated_at = CURRENT_TIMESTAMP WHERE vehicle_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, imagePath);
            ps.setString(2, attribution);
            ps.setInt(3, vehicleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to update vehicle image: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(Connection conn, int vehicleId, String status) throws SQLException {
        String sql = "UPDATE vehicles SET availability_status = ?, updated_at = CURRENT_TIMESTAMP WHERE vehicle_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int vehicleId, String status) {
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            return updateStatus(conn, vehicleId, status);
        } catch (SQLException e) {
            throw new AutoWorldException("Failed to update vehicle status: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new AutoWorldException("Cannot delete this vehicle because it is linked to rentals, sales, orders, or maintenance history.", e);
            }
            throw new AutoWorldException("Failed to delete vehicle: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Vehicle> findById(int id) {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ?";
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
            throw new AutoWorldException("Error finding vehicle: " + e.getMessage(), e);
        }
    }

    public Optional<Vehicle> findByIdForUpdate(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE vehicle_id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        }
    }

    @Override
    public List<Vehicle> findAll() {
        String sql = "SELECT * FROM vehicles ORDER BY vehicle_id ASC";
        List<Vehicle> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error loading vehicles: " + e.getMessage(), e);
        }
    }

    public List<Vehicle> findAvailableVehicles() {
        String sql = "SELECT * FROM vehicles WHERE availability_status = 'AVAILABLE' ORDER BY brand ASC, model ASC";
        List<Vehicle> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error loading available vehicles: " + e.getMessage(), e);
        }
    }

    // Overloaded search method 1: keyword only
    public List<Vehicle> searchVehicles(String keyword) {
        return searchVehicles(keyword, "ALL", "ALL");
    }

    // Overloaded search method 2: keyword + category + availability status
    public List<Vehicle> searchVehicles(String keyword, String category, String status) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vehicles WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (brand ILIKE ? OR model ILIKE ? OR registration_number ILIKE ? OR variant ILIKE ?) ");
            String p = "%" + keyword.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
            sql.append("AND category = ? ");
            params.add(category.trim());
        }
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            sql.append("AND availability_status = ? ");
            params.add(status.trim().toUpperCase());
        }
        sql.append("ORDER BY vehicle_id ASC");

        List<Vehicle> list = new ArrayList<>();
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new AutoWorldException("Error searching vehicles: " + e.getMessage(), e);
        }
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM vehicles";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new AutoWorldException("Error counting vehicles: " + e.getMessage(), e);
        }
    }

    private void bindVehicleParams(PreparedStatement ps, Vehicle v) throws SQLException {
        ps.setString(1, v.getRegistrationNumber());
        ps.setString(2, v.getBrand());
        ps.setString(3, v.getModel());
        ps.setInt(4, v.getManufacturingYear());
        ps.setString(5, v.getVariant());
        ps.setString(6, v.getCategory());
        ps.setString(7, v.getShowroomCategory());
        ps.setString(8, v.getEngine());
        ps.setString(9, v.getTransmission());
        ps.setString(10, v.getFuelType());
        ps.setInt(11, v.getMileageKm());
        ps.setInt(12, v.getSeatingCapacity());
        ps.setInt(13, v.getHorsepower());
        ps.setString(14, v.getVehicleCondition());
        ps.setDouble(15, v.getDailyRentalRate());
        ps.setDouble(16, v.getSalePrice());
        ps.setString(17, v.getDescription());
        ps.setString(18, v.getImagePath());
        ps.setString(19, v.getImageAttribution());
        ps.setString(20, v.getAvailabilityStatus());
    }

    public static Vehicle mapRow(ResultSet rs) throws SQLException {
        String category = rs.getString("category");
        Vehicle v = VehicleFactory.createByCategory(category);
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setRegistrationNumber(rs.getString("registration_number"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setManufacturingYear(rs.getInt("manufacturing_year"));
        v.setVariant(rs.getString("variant"));
        v.setCategory(category);
        v.setShowroomCategory(rs.getString("showroom_category"));
        v.setEngine(rs.getString("engine"));
        v.setTransmission(rs.getString("transmission"));
        v.setFuelType(rs.getString("fuel_type"));
        v.setMileageKm(rs.getInt("mileage_km"));
        v.setSeatingCapacity(rs.getInt("seating_capacity"));
        v.setHorsepower(rs.getInt("horsepower"));
        v.setVehicleCondition(rs.getString("vehicle_condition"));
        v.setDailyRentalRate(rs.getDouble("daily_rental_rate"));
        v.setSalePrice(rs.getDouble("sale_price"));
        v.setDescription(rs.getString("description"));
        v.setImagePath(rs.getString("image_path"));
        v.setImageAttribution(rs.getString("image_attribution"));
        v.setAvailabilityStatus(rs.getString("availability_status"));
        Timestamp cTs = rs.getTimestamp("created_at");
        Timestamp uTs = rs.getTimestamp("updated_at");
        if (cTs != null) v.setCreatedAt(cTs.toLocalDateTime());
        if (uTs != null) v.setUpdatedAt(uTs.toLocalDateTime());
        return v;
    }
}