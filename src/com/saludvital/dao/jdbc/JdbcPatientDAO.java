package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.PatientDAO;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC para pacientes y sus tablas hijas según categoría
public class JdbcPatientDAO implements PatientDAO {

    @Override
    public List<Patient> findAll() {
        List<Patient> result = new ArrayList<Patient>();
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "fecha_nacimiento, direccion, categoria, numero_historia_clinica, "
                + "codeudor_paciente_id, activo FROM paciente ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapBasePatient(rs));
            }
            for (int i = 0; i < result.size(); i++) {
                hydrateSubtype(conn, result.get(i));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar pacientes: " + e.getMessage(), e);
        }
    }

    @Override
    public Patient findById(int id) {
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "fecha_nacimiento, direccion, categoria, numero_historia_clinica, "
                + "codeudor_paciente_id, activo FROM paciente WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            Patient patient = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    patient = mapBasePatient(rs);
                }
            }
            if (patient != null) {
                hydrateSubtype(conn, patient);
            }
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por id: " + e.getMessage(), e);
        }
    }

    @Override
    public Patient findByDocument(String documentNumber) {
        if (documentNumber == null || documentNumber.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "fecha_nacimiento, direccion, categoria, numero_historia_clinica, "
                + "codeudor_paciente_id, activo FROM paciente WHERE numero_documento ILIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, documentNumber.trim());
            Patient patient = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    patient = mapBasePatient(rs);
                }
            }
            if (patient != null) {
                hydrateSubtype(conn, patient);
            }
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por documento: " + e.getMessage(), e);
        }
    }

    @Override
    public Patient findByDocumentTypeAndNumber(String documentType, String documentNumber) {
        if (documentNumber == null || documentNumber.trim().isEmpty()) {
            return null;
        }
        String trimmedType = "";
        if (documentType != null) {
            trimmedType = documentType.trim();
        }
        if (trimmedType.isEmpty()) {
            return findByDocument(documentNumber);
        }
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "fecha_nacimiento, direccion, categoria, numero_historia_clinica, "
                + "codeudor_paciente_id, activo FROM paciente "
                + "WHERE tipo_documento ILIKE ? AND numero_documento ILIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmedType);
            ps.setString(2, documentNumber.trim());
            Patient patient = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    patient = mapBasePatient(rs);
                }
            }
            if (patient != null) {
                hydrateSubtype(conn, patient);
            }
            return patient;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar paciente por tipo y documento: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Patient> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        List<Patient> result = new ArrayList<Patient>();
        String pattern = "%" + query.trim() + "%";
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "fecha_nacimiento, direccion, categoria, numero_historia_clinica, "
                + "codeudor_paciente_id, activo FROM paciente "
                + "WHERE nombre ILIKE ? OR numero_documento ILIKE ? ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapBasePatient(rs));
                }
            }
            for (int i = 0; i < result.size(); i++) {
                hydrateSubtype(conn, result.get(i));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar pacientes: " + e.getMessage(), e);
        }
    }

    @Override
    public Patient save(Patient patient) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String insertSql = "INSERT INTO paciente (tipo_documento, numero_documento, nombre, "
                        + "correo, telefono, fecha_nacimiento, direccion, categoria, "
                        + "numero_historia_clinica, codeudor_paciente_id, deuda_actual, activo) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?)";
                int generatedId = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    bindBasePatientParams(ps, patient);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedId = keys.getInt(1);
                        }
                    }
                }
                patient.setId(generatedId);

                if (patient.getMedicalRecordNumber() == null
                        || patient.getMedicalRecordNumber().trim().isEmpty()) {
                    String recordNumber = generateUniqueMedicalRecord(conn, generatedId);
                    patient.setMedicalRecordNumber(recordNumber);
                    String updateRecordSql = "UPDATE paciente SET numero_historia_clinica = ? WHERE id = ?";
                    try (PreparedStatement psRec = conn.prepareStatement(updateRecordSql)) {
                        psRec.setString(1, recordNumber);
                        psRec.setInt(2, generatedId);
                        psRec.executeUpdate();
                    }
                }

                insertSubtype(conn, patient);
                conn.commit();
                return patient;
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al registrar paciente: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC: " + e.getMessage(), e);
        }
    }

    private String generateUniqueMedicalRecord(Connection conn, int startNum)
            throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM paciente WHERE numero_historia_clinica = ?";
        int year = java.time.LocalDate.now().getYear();
        int num = startNum;
        while (true) {
            String candidate = String.format("HC-%d-%04d", year, num);
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setString(1, candidate);
                try (ResultSet rsCheck = psCheck.executeQuery()) {
                    if (rsCheck.next() && rsCheck.getInt(1) == 0) {
                        return candidate;
                    }
                }
            }
            num = num + 1;
        }
    }

    @Override
    public void update(Patient patient) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String updateSql = "UPDATE paciente SET tipo_documento = ?, numero_documento = ?, "
                        + "nombre = ?, correo = ?, telefono = ?, fecha_nacimiento = ?, "
                        + "direccion = ?, categoria = ?, numero_historia_clinica = ?, "
                        + "codeudor_paciente_id = ?, activo = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    bindBasePatientParams(ps, patient);
                    ps.setInt(12, patient.getId());
                    ps.executeUpdate();
                }

                clearSubtypes(conn, patient.getId());
                insertSubtype(conn, patient);
                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al actualizar paciente: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC: " + e.getMessage(), e);
        }
    }

    private void bindBasePatientParams(PreparedStatement ps, Patient patient) throws SQLException {
        ps.setString(1, patient.getDocumentType());
        ps.setString(2, patient.getDocumentNumber());
        ps.setString(3, patient.getName());
        ps.setString(4, patient.getEmail());
        ps.setString(5, patient.getPhone());
        if (patient.getBirthDate() != null) {
            ps.setDate(6, Date.valueOf(patient.getBirthDate()));
        } else {
            ps.setNull(6, Types.DATE);
        }
        ps.setString(7, patient.getAddress());
        ps.setString(8, categoryToDb(patient.getCategory()));
        if (patient.getMedicalRecordNumber() != null
                && !patient.getMedicalRecordNumber().trim().isEmpty()) {
            ps.setString(9, patient.getMedicalRecordNumber().trim());
        } else {
            ps.setNull(9, Types.VARCHAR);
        }
        if (patient.getGuarantorPatientId() != null) {
            ps.setInt(10, patient.getGuarantorPatientId().intValue());
        } else {
            ps.setNull(10, Types.INTEGER);
        }
        ps.setBoolean(11, patient.isActive());
    }

    private void clearSubtypes(Connection conn, int patientId) throws SQLException {
        try (PreparedStatement psAff = conn.prepareStatement(
                "DELETE FROM paciente_afiliado WHERE paciente_id = ?")) {
            psAff.setInt(1, patientId);
            psAff.executeUpdate();
        }
        try (PreparedStatement psAgr = conn.prepareStatement(
                "DELETE FROM paciente_convenio WHERE paciente_id = ?")) {
            psAgr.setInt(1, patientId);
            psAgr.executeUpdate();
        }
    }

    private void insertSubtype(Connection conn, Patient patient) throws SQLException {
        PatientCategory category = patient.getCategory();
        if (category == PatientCategory.AFFILIATED && patient.getInsurerId() != null) {
            String sql = "INSERT INTO paciente_afiliado (paciente_id, aseguradora_id, "
                    + "tipo_afiliacion, estado_afiliacion) VALUES (?, ?, ?, ?)";
            String affType = patient.getAffiliationType();
            if (affType == null || affType.trim().isEmpty()) {
                affType = "Cotizante";
            }
            String affStatus = patient.getAffiliationStatus();
            if (affStatus == null || affStatus.trim().isEmpty()) {
                affStatus = "Activo";
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, patient.getId());
                ps.setInt(2, patient.getInsurerId().intValue());
                ps.setString(3, affType);
                ps.setString(4, affStatus);
                ps.executeUpdate();
            }
        } else if (category == PatientCategory.CORPORATE_AGREEMENT
                && patient.getAgreementId() != null) {
            String sql = "INSERT INTO paciente_convenio (paciente_id, empresa_convenio_id, "
                    + "codigo_empleado) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, patient.getId());
                ps.setInt(2, patient.getAgreementId().intValue());
                ps.setString(3, patient.getEmployeeCode());
                ps.executeUpdate();
            }
        }
    }

    private void hydrateSubtype(Connection conn, Patient patient) throws SQLException {
        if (patient.getCategory() == PatientCategory.AFFILIATED) {
            String sql = "SELECT pa.aseguradora_id, a.nombre, pa.tipo_afiliacion, pa.estado_afiliacion "
                    + "FROM paciente_afiliado pa "
                    + "INNER JOIN aseguradora a ON pa.aseguradora_id = a.id "
                    + "WHERE pa.paciente_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, patient.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        patient.setInsurerId(Integer.valueOf(rs.getInt("aseguradora_id")));
                        patient.setInsurerName(rs.getString("nombre"));
                        patient.setAffiliationType(rs.getString("tipo_afiliacion"));
                        patient.setAffiliationStatus(rs.getString("estado_afiliacion"));
                    }
                }
            }
        } else if (patient.getCategory() == PatientCategory.CORPORATE_AGREEMENT) {
            String sql = "SELECT pc.empresa_convenio_id, ec.razon_social, pc.codigo_empleado "
                    + "FROM paciente_convenio pc "
                    + "INNER JOIN empresa_convenio ec ON pc.empresa_convenio_id = ec.id "
                    + "WHERE pc.paciente_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, patient.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        patient.setAgreementId(Integer.valueOf(rs.getInt("empresa_convenio_id")));
                        patient.setAgreementName(rs.getString("razon_social"));
                        patient.setEmployeeCode(rs.getString("codigo_empleado"));
                    }
                }
            }
        }
    }

    private Patient mapBasePatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("id"));
        patient.setDocumentType(rs.getString("tipo_documento"));
        patient.setDocumentNumber(rs.getString("numero_documento"));
        patient.setName(rs.getString("nombre"));
        patient.setEmail(rs.getString("correo"));
        patient.setPhone(rs.getString("telefono"));
        Date birthDate = rs.getDate("fecha_nacimiento");
        if (birthDate != null) {
            patient.setBirthDate(birthDate.toLocalDate());
        }
        patient.setAddress(rs.getString("direccion"));
        patient.setCategory(dbToCategory(rs.getString("categoria")));
        patient.setMedicalRecordNumber(rs.getString("numero_historia_clinica"));
        int guarantor = rs.getInt("codeudor_paciente_id");
        if (!rs.wasNull()) {
            patient.setGuarantorPatientId(Integer.valueOf(guarantor));
        }
        patient.setActive(rs.getBoolean("activo"));
        return patient;
    }

    private String categoryToDb(PatientCategory category) {
        if (category == PatientCategory.AFFILIATED) {
            return "AFILIADO";
        }
        if (category == PatientCategory.CORPORATE_AGREEMENT) {
            return "CONVENIO_EMPRESARIAL";
        }
        return "PARTICULAR";
    }

    private PatientCategory dbToCategory(String dbValue) {
        if ("AFILIADO".equals(dbValue)) {
            return PatientCategory.AFFILIATED;
        }
        if ("CONVENIO_EMPRESARIAL".equals(dbValue)) {
            return PatientCategory.CORPORATE_AGREEMENT;
        }
        return PatientCategory.PRIVATE;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Se conserva la excepcion original de la transaccion
        }
    }
}
