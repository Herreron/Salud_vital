package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC para especialidades, tipos de consulta, aseguradoras y convenios
public class JdbcCatalogDAO implements CatalogDAO {

    @Override
    public List<ClinicalSpecialty> findAllSpecialties() {
        List<ClinicalSpecialty> result = new ArrayList<ClinicalSpecialty>();
        String sql = "SELECT id, nombre, descripcion, tipo_consulta_defecto_id, activo "
                + "FROM especialidad ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapSpecialty(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar especialidades: " + e.getMessage(), e);
        }
    }

    @Override
    public ClinicalSpecialty findSpecialtyById(int id) {
        String sql = "SELECT id, nombre, descripcion, tipo_consulta_defecto_id, activo "
                + "FROM especialidad WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSpecialty(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar especialidad por id: " + e.getMessage(), e);
        }
    }

    @Override
    public ClinicalSpecialty saveSpecialty(ClinicalSpecialty specialty) {
        String sql = "INSERT INTO especialidad (nombre, descripcion, tipo_consulta_defecto_id, activo) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, specialty.getName());
            ps.setString(2, specialty.getDescription());
            ps.setInt(3, specialty.getDefaultConsultationTypeId());
            ps.setBoolean(4, specialty.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    specialty.setId(keys.getInt(1));
                }
            }
            return specialty;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar especialidad: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateSpecialty(ClinicalSpecialty specialty) {
        String sql = "UPDATE especialidad SET nombre = ?, descripcion = ?, "
                + "tipo_consulta_defecto_id = ?, activo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, specialty.getName());
            ps.setString(2, specialty.getDescription());
            ps.setInt(3, specialty.getDefaultConsultationTypeId());
            ps.setBoolean(4, specialty.isActive());
            ps.setInt(5, specialty.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar especialidad: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteSpecialty(int id) {
        String sql = "DELETE FROM especialidad WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar especialidad: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ConsultationType> findAllConsultationTypes() {
        List<ConsultationType> result = new ArrayList<ConsultationType>();
        String sql = "SELECT id, nombre, costo_base, duracion_minutos, descripcion, activo "
                + "FROM tipo_consulta ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapConsultationType(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar tipos de consulta: " + e.getMessage(), e);
        }
    }

    @Override
    public ConsultationType findConsultationTypeById(int id) {
        String sql = "SELECT id, nombre, costo_base, duracion_minutos, descripcion, activo "
                + "FROM tipo_consulta WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapConsultationType(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar tipo de consulta: " + e.getMessage(), e);
        }
    }

    @Override
    public ConsultationType saveConsultationType(ConsultationType type) {
        String sql = "INSERT INTO tipo_consulta (nombre, costo_base, duracion_minutos, descripcion, activo) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal baseCost = type.getBaseCost();
            if (baseCost == null) {
                baseCost = BigDecimal.ZERO;
            }
            int duration = type.getDurationMinutes();
            if (duration <= 0) {
                duration = 30;
            }
            ps.setString(1, type.getName());
            ps.setBigDecimal(2, baseCost);
            ps.setInt(3, duration);
            ps.setString(4, type.getDescription());
            ps.setBoolean(5, type.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    type.setId(keys.getInt(1));
                }
            }
            return type;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar tipo de consulta: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateConsultationType(ConsultationType type) {
        String sql = "UPDATE tipo_consulta SET nombre = ?, costo_base = ?, duracion_minutos = ?, "
                + "descripcion = ?, activo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            BigDecimal baseCost = type.getBaseCost();
            if (baseCost == null) {
                baseCost = BigDecimal.ZERO;
            }
            int duration = type.getDurationMinutes();
            if (duration <= 0) {
                duration = 30;
            }
            ps.setString(1, type.getName());
            ps.setBigDecimal(2, baseCost);
            ps.setInt(3, duration);
            ps.setString(4, type.getDescription());
            ps.setBoolean(5, type.isActive());
            ps.setInt(6, type.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar tipo de consulta: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateConsultationTypeCost(int id, BigDecimal newCost) {
        String sql = "UPDATE tipo_consulta SET costo_base = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            BigDecimal safeCost = newCost;
            if (safeCost == null) {
                safeCost = BigDecimal.ZERO;
            }
            ps.setBigDecimal(1, safeCost);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar tarifa de consulta: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteConsultationType(int id) {
        String sql = "DELETE FROM tipo_consulta WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar tipo de consulta: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Insurer> findAllInsurers() {
        List<Insurer> result = new ArrayList<Insurer>();
        String sql = "SELECT id, codigo, nombre, porcentaje_copago, activo "
                + "FROM aseguradora ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapInsurer(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar aseguradoras: " + e.getMessage(), e);
        }
    }

    @Override
    public Insurer findInsurerById(int id) {
        String sql = "SELECT id, codigo, nombre, porcentaje_copago, activo "
                + "FROM aseguradora WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapInsurer(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar aseguradora: " + e.getMessage(), e);
        }
    }

    @Override
    public Insurer saveInsurer(Insurer insurer) {
        String sql = "INSERT INTO aseguradora (codigo, nombre, porcentaje_copago, activo) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal copay = insurer.getCopayPercentage();
            if (copay == null) {
                copay = BigDecimal.ZERO;
            }
            ps.setString(1, insurer.getCode());
            ps.setString(2, insurer.getName());
            ps.setBigDecimal(3, copay);
            ps.setBoolean(4, insurer.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    insurer.setId(keys.getInt(1));
                }
            }
            return insurer;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar aseguradora: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateInsurer(Insurer insurer) {
        String sql = "UPDATE aseguradora SET codigo = ?, nombre = ?, porcentaje_copago = ?, "
                + "activo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            BigDecimal copay = insurer.getCopayPercentage();
            if (copay == null) {
                copay = BigDecimal.ZERO;
            }
            ps.setString(1, insurer.getCode());
            ps.setString(2, insurer.getName());
            ps.setBigDecimal(3, copay);
            ps.setBoolean(4, insurer.isActive());
            ps.setInt(5, insurer.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar aseguradora: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteInsurer(int id) {
        String sql = "DELETE FROM aseguradora WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar aseguradora: " + e.getMessage(), e);
        }
    }

    @Override
    public List<InsuranceAgreement> findAllAgreements() {
        List<InsuranceAgreement> result = new ArrayList<InsuranceAgreement>();
        String sql = "SELECT id, razon_social, nit, contacto, porcentaje_descuento, "
                + "vigente_desde, vigente_hasta, beneficios, activo "
                + "FROM empresa_convenio ORDER BY razon_social";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapAgreement(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar convenios: " + e.getMessage(), e);
        }
    }

    @Override
    public List<InsuranceAgreement> findActiveAgreements() {
        List<InsuranceAgreement> result = new ArrayList<InsuranceAgreement>();
        String sql = "SELECT id, razon_social, nit, contacto, porcentaje_descuento, "
                + "vigente_desde, vigente_hasta, beneficios, activo "
                + "FROM empresa_convenio WHERE activo = TRUE ORDER BY razon_social";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                InsuranceAgreement agreement = mapAgreement(rs);
                if (agreement.isCurrentlyValid()) {
                    result.add(agreement);
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar convenios activos: " + e.getMessage(), e);
        }
    }

    @Override
    public InsuranceAgreement findAgreementById(int id) {
        String sql = "SELECT id, razon_social, nit, contacto, porcentaje_descuento, "
                + "vigente_desde, vigente_hasta, beneficios, activo "
                + "FROM empresa_convenio WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAgreement(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar convenio: " + e.getMessage(), e);
        }
    }

    @Override
    public InsuranceAgreement saveAgreement(InsuranceAgreement agreement) {
        String sql = "INSERT INTO empresa_convenio (razon_social, nit, contacto, porcentaje_descuento, "
                + "vigente_desde, vigente_hasta, beneficios, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindAgreementParams(ps, agreement);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    agreement.setId(keys.getInt(1));
                }
            }
            return agreement;
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar convenio: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateAgreement(InsuranceAgreement agreement) {
        String sql = "UPDATE empresa_convenio SET razon_social = ?, nit = ?, contacto = ?, "
                + "porcentaje_descuento = ?, vigente_desde = ?, vigente_hasta = ?, "
                + "beneficios = ?, activo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindAgreementParams(ps, agreement);
            ps.setInt(9, agreement.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar convenio: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteAgreement(int id) {
        String sql = "DELETE FROM empresa_convenio WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar convenio: " + e.getMessage(), e);
        }
    }

    private void bindAgreementParams(PreparedStatement ps, InsuranceAgreement agreement) throws SQLException {
        BigDecimal discount = agreement.getDiscountPercentage();
        if (discount == null) {
            discount = BigDecimal.ZERO;
        }
        ps.setString(1, agreement.getCompanyName());
        ps.setString(2, agreement.getNit());
        ps.setString(3, agreement.getContact());
        ps.setBigDecimal(4, discount);
        if (agreement.getValidFrom() != null) {
            ps.setDate(5, Date.valueOf(agreement.getValidFrom()));
        } else {
            ps.setNull(5, Types.DATE);
        }
        if (agreement.getValidUntil() != null) {
            ps.setDate(6, Date.valueOf(agreement.getValidUntil()));
        } else {
            ps.setNull(6, Types.DATE);
        }
        ps.setString(7, agreement.getBenefits());
        ps.setBoolean(8, agreement.isActive());
    }

    private ClinicalSpecialty mapSpecialty(ResultSet rs) throws SQLException {
        return new ClinicalSpecialty(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getInt("tipo_consulta_defecto_id"),
                rs.getBoolean("activo")
        );
    }

    private ConsultationType mapConsultationType(ResultSet rs) throws SQLException {
        BigDecimal cost = rs.getBigDecimal("costo_base");
        if (cost == null) {
            cost = BigDecimal.ZERO;
        }
        return new ConsultationType(
                rs.getInt("id"),
                rs.getString("nombre"),
                cost,
                rs.getInt("duracion_minutos"),
                rs.getString("descripcion"),
                rs.getBoolean("activo")
        );
    }

    private Insurer mapInsurer(ResultSet rs) throws SQLException {
        BigDecimal copay = rs.getBigDecimal("porcentaje_copago");
        if (copay == null) {
            copay = BigDecimal.ZERO;
        }
        return new Insurer(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                copay,
                rs.getBoolean("activo")
        );
    }

    private InsuranceAgreement mapAgreement(ResultSet rs) throws SQLException {
        InsuranceAgreement agreement = new InsuranceAgreement();
        agreement.setId(rs.getInt("id"));
        agreement.setCompanyName(rs.getString("razon_social"));
        agreement.setNit(rs.getString("nit"));
        agreement.setContact(rs.getString("contacto"));
        BigDecimal discount = rs.getBigDecimal("porcentaje_descuento");
        if (discount == null) {
            discount = BigDecimal.ZERO;
        }
        agreement.setDiscountPercentage(discount);
        Date from = rs.getDate("vigente_desde");
        if (from != null) {
            agreement.setValidFrom(from.toLocalDate());
        }
        Date until = rs.getDate("vigente_hasta");
        if (until != null) {
            agreement.setValidUntil(until.toLocalDate());
        }
        agreement.setBenefits(rs.getString("beneficios"));
        agreement.setActive(rs.getBoolean("activo"));
        return agreement;
    }
}
