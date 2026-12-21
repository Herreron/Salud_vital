package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.UserDAO;
import com.saludvital.model.Employee;
import com.saludvital.model.UserRole;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC para autenticación y gestión de empleados y su vínculo con médicos
public class JdbcUserDAO implements UserDAO {

    @Override
    public Employee authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, "
                + "tarjeta_profesional, turno_laboral, activo "
                + "FROM empleado "
                + "WHERE activo = TRUE AND (usuario ILIKE ? OR correo ILIKE ?) AND contrasena = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String trimmed = username.trim();
            ps.setString(1, trimmed);
            ps.setString(2, trimmed);
            ps.setString(3, password);
            Employee employee = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    employee = mapBaseEmployee(rs);
                }
            }
            if (employee != null) {
                hydrateEmployeeLinks(conn, employee);
            }
            return employee;
        } catch (SQLException e) {
            throw new RuntimeException("Error al autenticar usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Employee> findAllEmployees() {
        List<Employee> result = new ArrayList<Employee>();
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, "
                + "tarjeta_profesional, turno_laboral, activo "
                + "FROM empleado ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapBaseEmployee(rs));
            }
            for (int i = 0; i < result.size(); i++) {
                hydrateEmployeeLinks(conn, result.get(i));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar empleados: " + e.getMessage(), e);
        }
    }

    @Override
    public Employee findById(int id) {
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, "
                + "tarjeta_profesional, turno_laboral, activo "
                + "FROM empleado WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            Employee employee = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    employee = mapBaseEmployee(rs);
                }
            }
            if (employee != null) {
                hydrateEmployeeLinks(conn, employee);
            }
            return employee;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar empleado por id: " + e.getMessage(), e);
        }
    }

    @Override
    public Employee findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, "
                + "tarjeta_profesional, turno_laboral, activo "
                + "FROM empleado WHERE usuario ILIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            Employee employee = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    employee = mapBaseEmployee(rs);
                }
            }
            if (employee != null) {
                hydrateEmployeeLinks(conn, employee);
            }
            return employee;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar empleado por usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Employee> findByRole(UserRole role) {
        List<Employee> result = new ArrayList<Employee>();
        String sql = "SELECT id, tipo_documento, numero_documento, nombre, correo, telefono, "
                + "usuario, contrasena, rol, supervisor_id, departamento, fecha_ingreso, "
                + "tarjeta_profesional, turno_laboral, activo "
                + "FROM empleado WHERE rol = ? ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleToDb(role));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapBaseEmployee(rs));
                }
            }
            for (int i = 0; i < result.size(); i++) {
                hydrateEmployeeLinks(conn, result.get(i));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar empleados por rol: " + e.getMessage(), e);
        }
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO empleado (tipo_documento, numero_documento, nombre, "
                        + "correo, telefono, usuario, contrasena, rol, supervisor_id, "
                        + "departamento, fecha_ingreso, tarjeta_profesional, turno_laboral, activo) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                int generatedId = 0;
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    bindEmployeeParams(ps, employee);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedId = keys.getInt(1);
                        }
                    }
                }
                employee.setId(generatedId);

                if (employee.getRole() == UserRole.DOCTOR) {
                    syncDoctorForEmployee(conn, employee);
                }

                conn.commit();
                return employee;
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al registrar empleado: " + e.getMessage(), e);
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

    @Override
    public void updateEmployee(Employee employee) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE empleado SET tipo_documento = ?, numero_documento = ?, "
                        + "nombre = ?, correo = ?, telefono = ?, usuario = ?, contrasena = ?, "
                        + "rol = ?, supervisor_id = ?, departamento = ?, fecha_ingreso = ?, "
                        + "tarjeta_profesional = ?, turno_laboral = ?, activo = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    bindEmployeeParams(ps, employee);
                    ps.setInt(15, employee.getId());
                    ps.executeUpdate();
                }

                if (employee.getRole() == UserRole.DOCTOR) {
                    syncDoctorForEmployee(conn, employee);
                } else {
                    String unlinkSql = "UPDATE medico SET disponible = FALSE, activo = FALSE "
                            + "WHERE empleado_id = ?";
                    try (PreparedStatement psUnlink = conn.prepareStatement(unlinkSql)) {
                        psUnlink.setInt(1, employee.getId());
                        psUnlink.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al actualizar empleado: " + e.getMessage(), e);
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

    @Override
    public void deleteEmployee(int id) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String unlinkSql = "UPDATE medico SET empleado_id = NULL, activo = FALSE, "
                        + "disponible = FALSE WHERE empleado_id = ?";
                try (PreparedStatement psUnlink = conn.prepareStatement(unlinkSql)) {
                    psUnlink.setInt(1, id);
                    psUnlink.executeUpdate();
                }

                String deleteSql = "DELETE FROM empleado WHERE id = ?";
                try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                    psDel.setInt(1, id);
                    psDel.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al eliminar empleado: " + e.getMessage(), e);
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

    private void syncDoctorForEmployee(Connection conn, Employee employee) throws SQLException {
        if (employee.getLinkedDoctorId() != null) {
            String linkSql = "UPDATE medico SET empleado_id = ?, tipo_documento = ?, "
                    + "numero_documento = ?, nombre = ?, correo = ?, telefono = ?, "
                    + "tarjeta_profesional = ?, activo = ?, disponible = ? WHERE id = ?";
            String safeLicense = employee.getMedicalLicense();
            if (safeLicense == null || safeLicense.trim().isEmpty()) {
                safeLicense = "RM-PEND";
            }
            try (PreparedStatement ps = conn.prepareStatement(linkSql)) {
                ps.setInt(1, employee.getId());
                ps.setString(2, employee.getDocumentType());
                ps.setString(3, employee.getDocumentNumber());
                ps.setString(4, employee.getName());
                ps.setString(5, employee.getEmail());
                ps.setString(6, employee.getPhone());
                ps.setString(7, safeLicense);
                ps.setBoolean(8, employee.isActive());
                ps.setBoolean(9, employee.isActive());
                ps.setInt(10, employee.getLinkedDoctorId().intValue());
                ps.executeUpdate();
            }
            return;
        }

        // Busca si ya existe un medico vinculado al empleado
        String findSql = "SELECT id FROM medico WHERE empleado_id = ?";
        try (PreparedStatement psFind = conn.prepareStatement(findSql)) {
            psFind.setInt(1, employee.getId());
            try (ResultSet rs = psFind.executeQuery()) {
                if (rs.next()) {
                    employee.setLinkedDoctorId(Integer.valueOf(rs.getInt("id")));
                    syncDoctorForEmployee(conn, employee);
                    return;
                }
            }
        }

        int defaultSpecialtyId = 1;
        String specSql = "SELECT id FROM especialidad WHERE activo = TRUE ORDER BY id";
        try (PreparedStatement psSpec = conn.prepareStatement(specSql);
             ResultSet rsSpec = psSpec.executeQuery()) {
            if (rsSpec.next()) {
                defaultSpecialtyId = rsSpec.getInt("id");
            }
        }

        String safeLicense = employee.getMedicalLicense();
        if (safeLicense == null || safeLicense.trim().isEmpty()) {
            safeLicense = "RM-PEND";
        }
        String insertDocSql = "INSERT INTO medico (empleado_id, tipo_documento, numero_documento, "
                + "nombre, correo, telefono, especialidad_id, tarjeta_profesional, "
                + "consultorio, disponible, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement psDoc = conn.prepareStatement(insertDocSql, Statement.RETURN_GENERATED_KEYS)) {
            psDoc.setInt(1, employee.getId());
            psDoc.setString(2, employee.getDocumentType());
            psDoc.setString(3, employee.getDocumentNumber());
            psDoc.setString(4, employee.getName());
            psDoc.setString(5, employee.getEmail());
            psDoc.setString(6, employee.getPhone());
            psDoc.setInt(7, defaultSpecialtyId);
            psDoc.setString(8, safeLicense);
            psDoc.setString(9, "Consultorio General");
            psDoc.setBoolean(10, employee.isActive());
            psDoc.setBoolean(11, employee.isActive());
            psDoc.executeUpdate();
            try (ResultSet keys = psDoc.getGeneratedKeys()) {
                if (keys.next()) {
                    employee.setLinkedDoctorId(Integer.valueOf(keys.getInt(1)));
                }
            }
        }
    }

    private void hydrateEmployeeLinks(Connection conn, Employee employee) throws SQLException {
        if (employee.getSupervisorId() != null) {
            String supSql = "SELECT nombre FROM empleado WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(supSql)) {
                ps.setInt(1, employee.getSupervisorId().intValue());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        employee.setSupervisorName(rs.getString("nombre"));
                    }
                }
            }
        }
        if (employee.getRole() == UserRole.DOCTOR) {
            String docSql = "SELECT id FROM medico WHERE empleado_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(docSql)) {
                ps.setInt(1, employee.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        employee.setLinkedDoctorId(Integer.valueOf(rs.getInt("id")));
                    }
                }
            }
        }
    }

    private void bindEmployeeParams(PreparedStatement ps, Employee employee) throws SQLException {
        ps.setString(1, employee.getDocumentType());
        ps.setString(2, employee.getDocumentNumber());
        ps.setString(3, employee.getName());
        ps.setString(4, employee.getEmail());
        ps.setString(5, employee.getPhone());
        ps.setString(6, employee.getUsername());
        ps.setString(7, employee.getPassword());
        ps.setString(8, roleToDb(employee.getRole()));
        if (employee.getSupervisorId() != null) {
            ps.setInt(9, employee.getSupervisorId().intValue());
        } else {
            ps.setNull(9, Types.INTEGER);
        }
        ps.setString(10, employee.getDepartment());
        LocalDate hireDate = employee.getHireDate();
        if (hireDate == null) {
            hireDate = LocalDate.now();
        }
        ps.setDate(11, Date.valueOf(hireDate));
        ps.setString(12, employee.getMedicalLicense());
        ps.setString(13, employee.getWorkShift());
        ps.setBoolean(14, employee.isActive());
    }

    private Employee mapBaseEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getInt("id"));
        employee.setDocumentType(rs.getString("tipo_documento"));
        employee.setDocumentNumber(rs.getString("numero_documento"));
        employee.setName(rs.getString("nombre"));
        employee.setEmail(rs.getString("correo"));
        employee.setPhone(rs.getString("telefono"));
        employee.setUsername(rs.getString("usuario"));
        employee.setPassword(rs.getString("contrasena"));
        employee.setRole(dbToRole(rs.getString("rol")));
        int supId = rs.getInt("supervisor_id");
        if (!rs.wasNull()) {
            employee.setSupervisorId(Integer.valueOf(supId));
        }
        employee.setDepartment(rs.getString("departamento"));
        Date hire = rs.getDate("fecha_ingreso");
        if (hire != null) {
            employee.setHireDate(hire.toLocalDate());
        }
        employee.setMedicalLicense(rs.getString("tarjeta_profesional"));
        employee.setWorkShift(rs.getString("turno_laboral"));
        employee.setActive(rs.getBoolean("activo"));
        return employee;
    }

    private String roleToDb(UserRole role) {
        if (role == UserRole.ADMINISTRATOR) {
            return "ADMINISTRADOR";
        }
        if (role == UserRole.DOCTOR) {
            return "MEDICO";
        }
        if (role == UserRole.DIRECTOR) {
            return "DIRECTOR";
        }
        return "RECEPCIONISTA";
    }

    private UserRole dbToRole(String dbValue) {
        if ("ADMINISTRADOR".equals(dbValue)) {
            return UserRole.ADMINISTRATOR;
        }
        if ("MEDICO".equals(dbValue)) {
            return UserRole.DOCTOR;
        }
        if ("DIRECTOR".equals(dbValue)) {
            return UserRole.DIRECTOR;
        }
        return UserRole.RECEPTIONIST;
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
