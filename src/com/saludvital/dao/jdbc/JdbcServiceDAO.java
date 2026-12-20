package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.model.AdditionalService;
import com.saludvital.model.AppointmentServiceCharge;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC para catálogo de servicios adicionales y cargos por cita
public class JdbcServiceDAO implements ServiceDAO {

    @Override
    public List<AdditionalService> findAllServices() {
        List<AdditionalService> result = new ArrayList<AdditionalService>();
        String sql = "SELECT id, codigo, nombre, categoria, costo_unitario, descripcion, activo "
                + "FROM servicio ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapService(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar servicios adicionales: " + e.getMessage(), e);
        }
    }

    @Override
    public AdditionalService findServiceById(int id) {
        String sql = "SELECT id, codigo, nombre, categoria, costo_unitario, descripcion, activo "
                + "FROM servicio WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapService(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar servicio por id: " + e.getMessage(), e);
        }
    }

    @Override
    public AdditionalService saveService(AdditionalService service) {
        String sql = "INSERT INTO servicio (codigo, nombre, categoria, costo_unitario, descripcion, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal unitCost = service.getUnitCost();
            if (unitCost == null) {
                unitCost = BigDecimal.ZERO;
            }
            ps.setString(1, service.getCode());
            ps.setString(2, service.getName());
            ps.setString(3, service.getCategory());
            ps.setBigDecimal(4, unitCost);
            ps.setString(5, service.getDescription());
            ps.setBoolean(6, service.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    service.setId(keys.getInt(1));
                }
            }
            return service;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar servicio adicional: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateService(AdditionalService service) {
        String sql = "UPDATE servicio SET codigo = ?, nombre = ?, categoria = ?, "
                + "costo_unitario = ?, descripcion = ?, activo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            BigDecimal unitCost = service.getUnitCost();
            if (unitCost == null) {
                unitCost = BigDecimal.ZERO;
            }
            ps.setString(1, service.getCode());
            ps.setString(2, service.getName());
            ps.setString(3, service.getCategory());
            ps.setBigDecimal(4, unitCost);
            ps.setString(5, service.getDescription());
            ps.setBoolean(6, service.isActive());
            ps.setInt(7, service.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar servicio adicional: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteService(int id) {
        String sql = "DELETE FROM servicio WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar servicio adicional: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AppointmentServiceCharge> findAllCharges() {
        List<AppointmentServiceCharge> result = new ArrayList<AppointmentServiceCharge>();
        String sql = "SELECT cs.id, cs.cita_id, cs.paciente_id, cs.servicio_id, s.nombre, "
                + "cs.cantidad, cs.costo_unitario, cs.subtotal, cs.fecha_cargo, cs.notas "
                + "FROM cita_servicio cs "
                + "INNER JOIN servicio s ON cs.servicio_id = s.id "
                + "ORDER BY cs.fecha_cargo DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapCharge(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar cargos de servicios: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AppointmentServiceCharge> findChargesByAppointment(int appointmentId) {
        List<AppointmentServiceCharge> result = new ArrayList<AppointmentServiceCharge>();
        String sql = "SELECT cs.id, cs.cita_id, cs.paciente_id, cs.servicio_id, s.nombre, "
                + "cs.cantidad, cs.costo_unitario, cs.subtotal, cs.fecha_cargo, cs.notas "
                + "FROM cita_servicio cs "
                + "INNER JOIN servicio s ON cs.servicio_id = s.id "
                + "WHERE cs.cita_id = ? ORDER BY cs.id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapCharge(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar cargos por cita: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AppointmentServiceCharge> findChargesByPatient(int patientId) {
        List<AppointmentServiceCharge> result = new ArrayList<AppointmentServiceCharge>();
        String sql = "SELECT cs.id, cs.cita_id, cs.paciente_id, cs.servicio_id, s.nombre, "
                + "cs.cantidad, cs.costo_unitario, cs.subtotal, cs.fecha_cargo, cs.notas "
                + "FROM cita_servicio cs "
                + "INNER JOIN servicio s ON cs.servicio_id = s.id "
                + "WHERE cs.paciente_id = ? ORDER BY cs.fecha_cargo DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapCharge(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar cargos por paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public AppointmentServiceCharge addCharge(AppointmentServiceCharge charge) {
        String sql = "INSERT INTO cita_servicio (cita_id, paciente_id, servicio_id, cantidad, "
                + "costo_unitario, subtotal, fecha_cargo, notas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int qty = charge.getQuantity();
            if (qty < 1) {
                qty = 1;
            }
            BigDecimal unitCost = charge.getUnitCost();
            if (unitCost == null) {
                unitCost = BigDecimal.ZERO;
            }
            BigDecimal subtotal = unitCost.multiply(BigDecimal.valueOf(qty));
            LocalDateTime chargedAt = charge.getChargedAt();
            if (chargedAt == null) {
                chargedAt = LocalDateTime.now();
            }
            charge.setQuantity(qty);
            charge.setUnitCost(unitCost);
            charge.setSubtotal(subtotal);
            charge.setChargedAt(chargedAt);

            ps.setInt(1, charge.getAppointmentId());
            ps.setInt(2, charge.getPatientId());
            ps.setInt(3, charge.getServiceId());
            ps.setInt(4, qty);
            ps.setBigDecimal(5, unitCost);
            ps.setBigDecimal(6, subtotal);
            ps.setTimestamp(7, Timestamp.valueOf(chargedAt));
            ps.setString(8, charge.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    charge.setId(keys.getInt(1));
                }
            }
            return charge;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar cargo de servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public void removeCharge(int chargeId) {
        String sql = "DELETE FROM cita_servicio WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chargeId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar cargo de servicio: " + e.getMessage(), e);
        }
    }

    private AdditionalService mapService(ResultSet rs) throws SQLException {
        BigDecimal cost = rs.getBigDecimal("costo_unitario");
        if (cost == null) {
            cost = BigDecimal.ZERO;
        }
        return new AdditionalService(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                cost,
                rs.getString("descripcion"),
                rs.getBoolean("activo")
        );
    }

    private AppointmentServiceCharge mapCharge(ResultSet rs) throws SQLException {
        BigDecimal unitCost = rs.getBigDecimal("costo_unitario");
        if (unitCost == null) {
            unitCost = BigDecimal.ZERO;
        }
        BigDecimal subtotal = rs.getBigDecimal("subtotal");
        if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }
        Timestamp ts = rs.getTimestamp("fecha_cargo");
        LocalDateTime chargedAt = null;
        if (ts != null) {
            chargedAt = ts.toLocalDateTime();
        }
        return new AppointmentServiceCharge(
                rs.getInt("id"),
                rs.getInt("cita_id"),
                rs.getInt("paciente_id"),
                rs.getInt("servicio_id"),
                rs.getString("nombre"),
                rs.getInt("cantidad"),
                unitCost,
                subtotal,
                chargedAt,
                rs.getString("notas")
        );
    }
}
