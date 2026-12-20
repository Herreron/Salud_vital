package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.model.Doctor;
import com.saludvital.model.DoctorScheduleSlot;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Implementación JDBC para médicos, especialidades y disponibilidad horaria
public class JdbcDoctorDAO implements DoctorDAO {

    private static final int[] WORK_HOURS = {8, 9, 10, 11, 14, 15, 16, 17};

    @Override
    public List<Doctor> findAll() {
        List<Doctor> result = new ArrayList<Doctor>();
        String sql = "SELECT m.id, m.empleado_id, m.tipo_documento, m.numero_documento, "
                + "m.nombre, m.correo, m.telefono, m.activo, m.especialidad_id, "
                + "e.nombre AS especialidad_nombre, m.tarjeta_profesional, "
                + "m.consultorio, m.disponible "
                + "FROM medico m "
                + "INNER JOIN especialidad e ON m.especialidad_id = e.id "
                + "ORDER BY m.nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapDoctor(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar médicos: " + e.getMessage(), e);
        }
    }

    @Override
    public Doctor findById(int id) {
        String sql = "SELECT m.id, m.empleado_id, m.tipo_documento, m.numero_documento, "
                + "m.nombre, m.correo, m.telefono, m.activo, m.especialidad_id, "
                + "e.nombre AS especialidad_nombre, m.tarjeta_profesional, "
                + "m.consultorio, m.disponible "
                + "FROM medico m "
                + "INNER JOIN especialidad e ON m.especialidad_id = e.id "
                + "WHERE m.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDoctor(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar médico por id: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Doctor> findBySpecialty(int specialtyId) {
        List<Doctor> result = new ArrayList<Doctor>();
        String sql = "SELECT m.id, m.empleado_id, m.tipo_documento, m.numero_documento, "
                + "m.nombre, m.correo, m.telefono, m.activo, m.especialidad_id, "
                + "e.nombre AS especialidad_nombre, m.tarjeta_profesional, "
                + "m.consultorio, m.disponible "
                + "FROM medico m "
                + "INNER JOIN especialidad e ON m.especialidad_id = e.id "
                + "WHERE m.especialidad_id = ? ORDER BY m.nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, specialtyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapDoctor(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar médicos por especialidad: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Doctor> findAvailableDoctors(int specialtyId, LocalDate date) {
        List<Doctor> result = new ArrayList<Doctor>();
        List<Doctor> bySpecialty = findBySpecialty(specialtyId);
        for (int i = 0; i < bySpecialty.size(); i++) {
            Doctor doc = bySpecialty.get(i);
            if (doc.isActive() && doc.isAvailable()) {
                List<DoctorScheduleSlot> slots = findAvailableSlots(doc.getId(), date);
                if (!slots.isEmpty()) {
                    result.add(doc);
                }
            }
        }
        return result;
    }

    @Override
    public List<DoctorScheduleSlot> findAvailableSlots(int doctorId, LocalDate date) {
        List<DoctorScheduleSlot> result = new ArrayList<DoctorScheduleSlot>();
        if (date == null) {
            return result;
        }
        Doctor doctor = findById(doctorId);
        if (doctor == null || !doctor.isActive() || !doctor.isAvailable()) {
            return result;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            Set<LocalTime> occupiedTimes = findOccupiedTimes(conn, doctorId, date);
            appendFreeSlots(result, doctor, date, occupiedTimes);
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar horarios disponibles: " + e.getMessage(), e);
        }
    }

    @Override
    public List<DoctorScheduleSlot> findAvailableSlotsBySpecialty(int specialtyId, LocalDate date) {
        List<DoctorScheduleSlot> result = new ArrayList<DoctorScheduleSlot>();
        if (date == null) {
            return result;
        }
        List<Doctor> doctors = findBySpecialty(specialtyId);
        try (Connection conn = DatabaseConnection.getConnection()) {
            for (int i = 0; i < doctors.size(); i++) {
                Doctor doctor = doctors.get(i);
                if (doctor.isActive() && doctor.isAvailable()) {
                    Set<LocalTime> occupiedTimes = findOccupiedTimes(conn, doctor.getId(), date);
                    appendFreeSlots(result, doctor, date, occupiedTimes);
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar disponibilidad por especialidad: " + e.getMessage(), e);
        }
    }

    @Override
    public DoctorScheduleSlot findSlotById(int slotId) {
        // Las franjas se calculan dinámicamente a partir de las citas registradas
        return null;
    }

    @Override
    public void markSlotAvailability(int slotId, boolean available) {
        // La disponibilidad real se valida directamente contra la tabla cita
    }

    @Override
    public Doctor save(Doctor doctor) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (doctor.getEmployeeId() != null) {
                    String empSql = "UPDATE empleado SET nombre = ?, correo = ?, telefono = ?, "
                            + "tarjeta_profesional = ?, activo = ? WHERE id = ?";
                    try (PreparedStatement psEmp = conn.prepareStatement(empSql)) {
                        psEmp.setString(1, doctor.getName());
                        psEmp.setString(2, doctor.getEmail());
                        psEmp.setString(3, doctor.getPhone());
                        psEmp.setString(4, doctor.getMedicalLicense());
                        psEmp.setBoolean(5, doctor.isActive());
                        psEmp.setInt(6, doctor.getEmployeeId().intValue());
                        psEmp.executeUpdate();
                    }
                }

                String docSql = "INSERT INTO medico (empleado_id, tipo_documento, numero_documento, "
                        + "nombre, correo, telefono, especialidad_id, tarjeta_profesional, "
                        + "consultorio, disponible, activo) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(docSql, Statement.RETURN_GENERATED_KEYS)) {
                    if (doctor.getEmployeeId() != null) {
                        ps.setInt(1, doctor.getEmployeeId().intValue());
                    } else {
                        ps.setNull(1, Types.INTEGER);
                    }
                    ps.setString(2, doctor.getDocumentType());
                    ps.setString(3, doctor.getDocumentNumber());
                    ps.setString(4, doctor.getName());
                    ps.setString(5, doctor.getEmail());
                    ps.setString(6, doctor.getPhone());
                    ps.setInt(7, doctor.getSpecialtyId());
                    ps.setString(8, doctor.getMedicalLicense());
                    ps.setString(9, doctor.getConsultationRoom());
                    ps.setBoolean(10, doctor.isAvailable());
                    ps.setBoolean(11, doctor.isActive());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            doctor.setId(keys.getInt(1));
                        }
                    }
                }

                conn.commit();
                return doctor;
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al registrar médico: " + e.getMessage(), e);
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
    public void update(Doctor doctor) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (doctor.getEmployeeId() != null) {
                    String empSql = "UPDATE empleado SET tipo_documento = ?, numero_documento = ?, "
                            + "nombre = ?, correo = ?, telefono = ?, tarjeta_profesional = ?, "
                            + "activo = ? WHERE id = ?";
                    try (PreparedStatement psEmp = conn.prepareStatement(empSql)) {
                        psEmp.setString(1, doctor.getDocumentType());
                        psEmp.setString(2, doctor.getDocumentNumber());
                        psEmp.setString(3, doctor.getName());
                        psEmp.setString(4, doctor.getEmail());
                        psEmp.setString(5, doctor.getPhone());
                        psEmp.setString(6, doctor.getMedicalLicense());
                        psEmp.setBoolean(7, doctor.isActive());
                        psEmp.setInt(8, doctor.getEmployeeId().intValue());
                        psEmp.executeUpdate();
                    }
                }

                String docSql = "UPDATE medico SET tipo_documento = ?, numero_documento = ?, "
                        + "nombre = ?, correo = ?, telefono = ?, especialidad_id = ?, "
                        + "tarjeta_profesional = ?, consultorio = ?, disponible = ?, activo = ? "
                        + "WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(docSql)) {
                    ps.setString(1, doctor.getDocumentType());
                    ps.setString(2, doctor.getDocumentNumber());
                    ps.setString(3, doctor.getName());
                    ps.setString(4, doctor.getEmail());
                    ps.setString(5, doctor.getPhone());
                    ps.setInt(6, doctor.getSpecialtyId());
                    ps.setString(7, doctor.getMedicalLicense());
                    ps.setString(8, doctor.getConsultationRoom());
                    ps.setBoolean(9, doctor.isAvailable());
                    ps.setBoolean(10, doctor.isActive());
                    ps.setInt(11, doctor.getId());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al actualizar médico: " + e.getMessage(), e);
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

    private Set<LocalTime> findOccupiedTimes(Connection conn, int doctorId, LocalDate date)
            throws SQLException {
        Set<LocalTime> occupied = new HashSet<LocalTime>();
        String sql = "SELECT hora_inicio FROM cita "
                + "WHERE medico_id = ? AND fecha = ? "
                + "AND estado IN ('PROGRAMADA', 'EN_ESPERA', 'EN_CURSO')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Time t = rs.getTime("hora_inicio");
                    if (t != null) {
                        occupied.add(t.toLocalTime());
                    }
                }
            }
        }
        return occupied;
    }

    private void appendFreeSlots(List<DoctorScheduleSlot> target, Doctor doctor,
                                 LocalDate date, Set<LocalTime> occupiedTimes) {
        int dayKey = (date.getYear() % 10) * 1000 + date.getDayOfYear();
        for (int i = 0; i < WORK_HOURS.length; i++) {
            int hour = WORK_HOURS[i];
            LocalTime firstHalf = LocalTime.of(hour, 0);
            if (!occupiedTimes.contains(firstHalf)) {
                int slotId = doctor.getId() * 100000 + dayKey * 100 + hour * 2;
                target.add(new DoctorScheduleSlot(
                        slotId,
                        doctor.getId(),
                        doctor.getName(),
                        doctor.getSpecialtyId(),
                        doctor.getSpecialtyName(),
                        date,
                        firstHalf,
                        firstHalf.plusMinutes(30),
                        doctor.getConsultationRoom(),
                        true
                ));
            }
            LocalTime secondHalf = LocalTime.of(hour, 30);
            if (!occupiedTimes.contains(secondHalf)) {
                int slotId = doctor.getId() * 100000 + dayKey * 100 + hour * 2 + 1;
                target.add(new DoctorScheduleSlot(
                        slotId,
                        doctor.getId(),
                        doctor.getName(),
                        doctor.getSpecialtyId(),
                        doctor.getSpecialtyName(),
                        date,
                        secondHalf,
                        secondHalf.plusMinutes(30),
                        doctor.getConsultationRoom(),
                        true
                ));
            }
        }
    }

    private Doctor mapDoctor(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor(
                rs.getInt("id"),
                rs.getString("tipo_documento"),
                rs.getString("numero_documento"),
                rs.getString("nombre"),
                rs.getString("correo"),
                rs.getString("telefono"),
                rs.getBoolean("activo"),
                rs.getInt("especialidad_id"),
                rs.getString("especialidad_nombre"),
                rs.getString("tarjeta_profesional"),
                rs.getString("consultorio"),
                rs.getBoolean("disponible")
        );
        int empId = rs.getInt("empleado_id");
        if (!rs.wasNull()) {
            doctor.setEmployeeId(Integer.valueOf(empId));
        }
        return doctor;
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
