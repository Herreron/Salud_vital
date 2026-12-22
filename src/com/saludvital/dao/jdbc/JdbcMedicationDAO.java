package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.model.Medication;
import com.saludvital.model.PrescriptionItem;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC para catálogo de medicamentos y recetas médicas
public class JdbcMedicationDAO implements MedicationDAO {

    @Override
    public List<Medication> findAll() {
        List<Medication> result = new ArrayList<Medication>();
        String sql = "SELECT id, nombre, concentracion, presentacion, via_administracion, "
                + "descripcion, precio_unitario, activo FROM medicamento ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapMedication(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar medicamentos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Medication> findActive() {
        List<Medication> result = new ArrayList<Medication>();
        String sql = "SELECT id, nombre, concentracion, presentacion, via_administracion, "
                + "descripcion, precio_unitario, activo FROM medicamento "
                + "WHERE activo = TRUE ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapMedication(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar medicamentos activos: " + e.getMessage(), e);
        }
    }

    @Override
    public Medication findById(int id) {
        String sql = "SELECT id, nombre, concentracion, presentacion, via_administracion, "
                + "descripcion, precio_unitario, activo FROM medicamento WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapMedication(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar medicamento por id: " + e.getMessage(), e);
        }
    }

    @Override
    public Medication save(Medication medication) {
        String sql = "INSERT INTO medicamento (nombre, concentracion, presentacion, "
                + "via_administracion, descripcion, precio_unitario, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal price = medication.getUnitPrice();
            if (price == null) {
                price = BigDecimal.ZERO;
            }
            ps.setString(1, medication.getName());
            ps.setString(2, medication.getConcentration());
            ps.setString(3, medication.getPresentation());
            ps.setString(4, medication.getAdministrationRoute());
            ps.setString(5, medication.getDescription());
            ps.setBigDecimal(6, price);
            ps.setBoolean(7, medication.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    medication.setId(keys.getInt(1));
                }
            }
            return medication;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar medicamento: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Medication medication) {
        String sql = "UPDATE medicamento SET nombre = ?, concentracion = ?, presentacion = ?, "
                + "via_administracion = ?, descripcion = ?, precio_unitario = ?, activo = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            BigDecimal price = medication.getUnitPrice();
            if (price == null) {
                price = BigDecimal.ZERO;
            }
            ps.setString(1, medication.getName());
            ps.setString(2, medication.getConcentration());
            ps.setString(3, medication.getPresentation());
            ps.setString(4, medication.getAdministrationRoute());
            ps.setString(5, medication.getDescription());
            ps.setBigDecimal(6, price);
            ps.setBoolean(7, medication.isActive());
            ps.setInt(8, medication.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar medicamento: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM medicamento WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar medicamento: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PrescriptionItem> findAllPrescriptions() {
        List<PrescriptionItem> result = new ArrayList<PrescriptionItem>();
        String sql = "SELECT r.id, r.cita_id, r.medicamento_id, r.cantidad, r.precio_unitario, "
                + "r.dosis, r.frecuencia, r.duracion, r.indicaciones, "
                + "m.nombre, m.concentracion, m.presentacion, m.via_administracion, "
                + "m.descripcion, m.precio_unitario AS med_precio, m.activo "
                + "FROM receta_medicamento r "
                + "INNER JOIN medicamento m ON r.medicamento_id = m.id "
                + "ORDER BY r.id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapPrescriptionItem(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar recetas médicas: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PrescriptionItem> findPrescriptionsByAppointment(int appointmentId) {
        List<PrescriptionItem> result = new ArrayList<PrescriptionItem>();
        String sql = "SELECT r.id, r.cita_id, r.medicamento_id, r.cantidad, r.precio_unitario, "
                + "r.dosis, r.frecuencia, r.duracion, r.indicaciones, "
                + "m.nombre, m.concentracion, m.presentacion, m.via_administracion, "
                + "m.descripcion, m.precio_unitario AS med_precio, m.activo "
                + "FROM receta_medicamento r "
                + "INNER JOIN medicamento m ON r.medicamento_id = m.id "
                + "WHERE r.cita_id = ? ORDER BY r.id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapPrescriptionItem(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar recetas de la cita: " + e.getMessage(), e);
        }
    }

    @Override
    public PrescriptionItem savePrescriptionItem(PrescriptionItem item) {
        String sql = "INSERT INTO receta_medicamento (cita_id, medicamento_id, cantidad, "
                + "precio_unitario, dosis, frecuencia, duracion, indicaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int medId = resolveMedicationId(item);
            BigDecimal price = resolveUnitPrice(item);
            int qty = item.getQuantity();
            if (qty < 1) {
                qty = 1;
            }
            ps.setInt(1, item.getAppointmentId());
            ps.setInt(2, medId);
            ps.setInt(3, qty);
            ps.setBigDecimal(4, price);
            ps.setString(5, item.getDosage());
            ps.setString(6, item.getFrequency());
            ps.setString(7, item.getDuration());
            ps.setString(8, item.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setId(keys.getInt(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar medicamento recetado: " + e.getMessage(), e);
        }
    }

    @Override
    public void updatePrescriptionItem(PrescriptionItem item) {
        String sql = "UPDATE receta_medicamento SET medicamento_id = ?, cantidad = ?, "
                + "precio_unitario = ?, dosis = ?, frecuencia = ?, duracion = ?, "
                + "indicaciones = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int medId = resolveMedicationId(item);
            BigDecimal price = resolveUnitPrice(item);
            int qty = item.getQuantity();
            if (qty < 1) {
                qty = 1;
            }
            ps.setInt(1, medId);
            ps.setInt(2, qty);
            ps.setBigDecimal(3, price);
            ps.setString(4, item.getDosage());
            ps.setString(5, item.getFrequency());
            ps.setString(6, item.getDuration());
            ps.setString(7, item.getNotes());
            ps.setInt(8, item.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar medicamento recetado: " + e.getMessage(), e);
        }
    }

    @Override
    public void removePrescriptionItem(int itemId) {
        String sql = "DELETE FROM receta_medicamento WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar medicamento recetado: " + e.getMessage(), e);
        }
    }

    private int resolveMedicationId(PrescriptionItem item) {
        if (item.getMedicationId() != null) {
            return item.getMedicationId().intValue();
        }
        if (item.getMedication() != null) {
            return item.getMedication().getId();
        }
        throw new IllegalArgumentException("La receta requiere un medicamento válido.");
    }

    private BigDecimal resolveUnitPrice(PrescriptionItem item) {
        if (item.getUnitPrice() != null) {
            return item.getUnitPrice();
        }
        if (item.getMedication() != null && item.getMedication().getUnitPrice() != null) {
            return item.getMedication().getUnitPrice();
        }
        return BigDecimal.ZERO;
    }

    private Medication mapMedication(ResultSet rs) throws SQLException {
        BigDecimal price = rs.getBigDecimal("precio_unitario");
        if (price == null) {
            price = BigDecimal.ZERO;
        }
        return new Medication(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("concentracion"),
                rs.getString("presentacion"),
                rs.getString("via_administracion"),
                rs.getString("descripcion"),
                price,
                rs.getBoolean("activo")
        );
    }

    private PrescriptionItem mapPrescriptionItem(ResultSet rs) throws SQLException {
        BigDecimal medPrice = rs.getBigDecimal("med_precio");
        if (medPrice == null) {
            medPrice = BigDecimal.ZERO;
        }
        Medication medication = new Medication(
                rs.getInt("medicamento_id"),
                rs.getString("nombre"),
                rs.getString("concentracion"),
                rs.getString("presentacion"),
                rs.getString("via_administracion"),
                rs.getString("descripcion"),
                medPrice,
                rs.getBoolean("activo")
        );
        BigDecimal historicalPrice = rs.getBigDecimal("precio_unitario");
        if (historicalPrice == null) {
            historicalPrice = medPrice;
        }
        PrescriptionItem item = new PrescriptionItem(
                rs.getInt("id"),
                rs.getInt("cita_id"),
                medication,
                rs.getInt("cantidad"),
                rs.getString("dosis"),
                rs.getString("frecuencia"),
                rs.getString("duracion"),
                rs.getString("indicaciones")
        );
        item.setUnitPrice(historicalPrice);
        return item;
    }
}
