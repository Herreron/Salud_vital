package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.AppointmentDAO;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.Medication;
import com.saludvital.model.PrescriptionItem;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Implementación JDBC para citas médicas, validaciones de horario y recetas
public class JdbcAppointmentDAO implements AppointmentDAO {

    private static final String BASE_SELECT =
            "SELECT c.id, c.numero_turno, c.paciente_id, p.tipo_documento, p.numero_documento, "
            + "p.nombre AS paciente_nombre, c.medico_id, m.nombre AS medico_nombre, "
            + "c.especialidad_id, e.nombre AS especialidad_nombre, "
            + "c.tipo_consulta_id, tc.nombre AS tipo_consulta_nombre, "
            + "c.fecha, c.hora_inicio, c.hora_fin, c.estado, c.sin_cita, "
            + "c.costo_base, c.monto_descuento, c.costo_total_consulta, "
            + "c.notas, c.evaluacion_clinica, c.hora_llegada "
            + "FROM cita c "
            + "INNER JOIN paciente p ON c.paciente_id = p.id "
            + "INNER JOIN medico m ON c.medico_id = m.id "
            + "INNER JOIN especialidad e ON c.especialidad_id = e.id "
            + "INNER JOIN tipo_consulta tc ON c.tipo_consulta_id = tc.id ";

    @Override
    public List<Appointment> findAll() {
        List<Appointment> result = new ArrayList<Appointment>();
        String sql = BASE_SELECT + "ORDER BY c.fecha DESC, c.hora_inicio ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapAppointment(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar citas: " + e.getMessage(), e);
        }
    }

    @Override
    public Appointment findById(int id) {
        String sql = BASE_SELECT + "WHERE c.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAppointment(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar cita por id: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> findByDate(LocalDate date) {
        List<Appointment> result = new ArrayList<Appointment>();
        String sql = BASE_SELECT + "WHERE c.fecha = ? ORDER BY c.hora_inicio ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapAppointment(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar citas por fecha: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> findByPatient(int patientId) {
        List<Appointment> result = new ArrayList<Appointment>();
        String sql = BASE_SELECT + "WHERE c.paciente_id = ? ORDER BY c.fecha DESC, c.hora_inicio DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapAppointment(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar citas del paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> findActiveByPatient(int patientId) {
        List<Appointment> result = new ArrayList<Appointment>();
        String sql = BASE_SELECT
                + "WHERE c.paciente_id = ? AND c.estado = 'PROGRAMADA' "
                + "ORDER BY c.fecha ASC, c.hora_inicio ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapAppointment(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar citas programadas del paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> findByDoctorAndDate(int doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<Appointment>();
        String sql = BASE_SELECT
                + "WHERE c.medico_id = ? AND c.fecha = ? ORDER BY c.hora_inicio ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapAppointment(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar agenda médica: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Appointment> findByStatus(AppointmentStatus status) {
        List<Appointment> result = new ArrayList<Appointment>();
        String sql = BASE_SELECT + "WHERE c.estado = ? ORDER BY c.fecha ASC, c.hora_inicio ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapAppointment(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar citas por estado: " + e.getMessage(), e);
        }
    }

    @Override
    public Appointment save(Appointment appointment) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                // Valida con NOT EXISTS que no exista choque de horario para el médico
                String availSql = "SELECT COUNT(*) FROM medico m "
                        + "WHERE m.id = ? AND NOT EXISTS ("
                        + "SELECT 1 FROM cita c "
                        + "WHERE c.medico_id = m.id AND c.fecha = ? AND c.hora_inicio = ? "
                        + "AND c.estado IN ('PROGRAMADA', 'EN_ESPERA', 'EN_CURSO')"
                        + ")";
                try (PreparedStatement psAvail = conn.prepareStatement(availSql)) {
                    psAvail.setInt(1, appointment.getDoctorId());
                    psAvail.setDate(2, Date.valueOf(appointment.getDate()));
                    psAvail.setTime(3, Time.valueOf(appointment.getStartTime()));
                    try (ResultSet rsAvail = psAvail.executeQuery()) {
                        if (rsAvail.next() && rsAvail.getInt(1) == 0) {
                            throw new IllegalStateException(
                                    "El médico ya tiene una cita asignada en esa fecha y hora.");
                        }
                    }
                }

                String tempTurn = appointment.getTurnNumber();
                boolean needsGeneratedTurn = false;
                if (tempTurn == null || tempTurn.trim().isEmpty()) {
                    tempTurn = "TMP-" + System.nanoTime();
                    needsGeneratedTurn = true;
                }

                String insertSql = "INSERT INTO cita (numero_turno, paciente_id, medico_id, "
                        + "especialidad_id, tipo_consulta_id, fecha, hora_inicio, hora_fin, "
                        + "estado, sin_cita, costo_base, monto_descuento, costo_total_consulta, "
                        + "notas, evaluacion_clinica, hora_llegada) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                int generatedId = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    bindAppointmentParams(ps, appointment, tempTurn);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedId = keys.getInt(1);
                        }
                    }
                }
                appointment.setId(generatedId);

                if (needsGeneratedTurn) {
                    String prefix = "C-";
                    if (appointment.isWalkIn()) {
                        prefix = "U-";
                    }
                    String finalTurn = generateUniqueTurnNumber(conn, prefix, 100 + generatedId);
                    appointment.setTurnNumber(finalTurn);
                    String turnSql = "UPDATE cita SET numero_turno = ? WHERE id = ?";
                    try (PreparedStatement psTurn = conn.prepareStatement(turnSql)) {
                        psTurn.setString(1, finalTurn);
                        psTurn.setInt(2, generatedId);
                        psTurn.executeUpdate();
                    }
                }

                conn.commit();
                return appointment;
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al registrar cita: " + e.getMessage(), e);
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

    private String generateUniqueTurnNumber(Connection conn, String prefix, int startNum)
            throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM cita WHERE numero_turno = ?";
        int num = startNum;
        while (true) {
            String candidate = prefix + num;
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
    public void update(Appointment appointment) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (isActiveStatus(appointment.getStatus())) {
                    String availSql = "SELECT COUNT(*) FROM cita "
                            + "WHERE medico_id = ? AND fecha = ? AND hora_inicio = ? "
                            + "AND estado IN ('PROGRAMADA', 'EN_ESPERA', 'EN_CURSO') "
                            + "AND id <> ?";
                    try (PreparedStatement psAvail = conn.prepareStatement(availSql)) {
                        psAvail.setInt(1, appointment.getDoctorId());
                        psAvail.setDate(2, Date.valueOf(appointment.getDate()));
                        psAvail.setTime(3, Time.valueOf(appointment.getStartTime()));
                        psAvail.setInt(4, appointment.getId());
                        try (ResultSet rsAvail = psAvail.executeQuery()) {
                            if (rsAvail.next() && rsAvail.getInt(1) > 0) {
                                throw new IllegalStateException(
                                        "El médico ya tiene otra cita asignada en esa fecha y hora.");
                            }
                        }
                    }
                }

                String sql = "UPDATE cita SET numero_turno = ?, paciente_id = ?, medico_id = ?, "
                        + "especialidad_id = ?, tipo_consulta_id = ?, fecha = ?, hora_inicio = ?, "
                        + "hora_fin = ?, estado = ?, sin_cita = ?, costo_base = ?, "
                        + "monto_descuento = ?, costo_total_consulta = ?, notas = ?, "
                        + "evaluacion_clinica = ?, hora_llegada = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    bindAppointmentParams(ps, appointment, appointment.getTurnNumber());
                    ps.setInt(17, appointment.getId());
                    ps.executeUpdate();
                }

                List<PrescriptionItem> items = appointment.getPrescriptionItems();
                if (items != null && !items.isEmpty()) {
                    replacePrescriptions(conn, appointment.getId(), items);
                }

                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al actualizar cita: " + e.getMessage(), e);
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
    public void updateStatus(int appointmentId, AppointmentStatus newStatus) {
        String sql = "UPDATE cita SET estado = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setInt(2, appointmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al cambiar estado de la cita: " + e.getMessage(), e);
        }
    }

    @Override
    public void registerArrival(int appointmentId, LocalDateTime arrivalTime) {
        String sql = "UPDATE cita SET estado = 'EN_ESPERA', hora_llegada = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            LocalDateTime effectiveTime = arrivalTime;
            if (effectiveTime == null) {
                effectiveTime = LocalDateTime.now();
            }
            ps.setTimestamp(1, Timestamp.valueOf(effectiveTime));
            ps.setInt(2, appointmentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar llegada del paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PrescriptionItem> findPrescriptionItems(int appointmentId) {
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
                    BigDecimal medPrice = rs.getBigDecimal("med_precio");
                    if (medPrice == null) {
                        medPrice = BigDecimal.ZERO;
                    }
                    Medication med = new Medication(
                            rs.getInt("medicamento_id"),
                            rs.getString("nombre"),
                            rs.getString("concentracion"),
                            rs.getString("presentacion"),
                            rs.getString("via_administracion"),
                            rs.getString("descripcion"),
                            medPrice,
                            rs.getBoolean("activo")
                    );
                    BigDecimal histPrice = rs.getBigDecimal("precio_unitario");
                    if (histPrice == null) {
                        histPrice = medPrice;
                    }
                    PrescriptionItem item = new PrescriptionItem(
                            rs.getInt("id"),
                            rs.getInt("cita_id"),
                            med,
                            rs.getInt("cantidad"),
                            rs.getString("dosis"),
                            rs.getString("frecuencia"),
                            rs.getString("duracion"),
                            rs.getString("indicaciones")
                    );
                    item.setUnitPrice(histPrice);
                    result.add(item);
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar recetas de la cita: " + e.getMessage(), e);
        }
    }

    @Override
    public void savePrescriptionItems(int appointmentId, List<PrescriptionItem> items) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                replacePrescriptions(conn, appointmentId, items);
                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn);
                throw new RuntimeException("Error al guardar recetas de la cita: " + e.getMessage(), e);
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

    private void replacePrescriptions(Connection conn, int appointmentId, List<PrescriptionItem> items)
            throws SQLException {
        try (PreparedStatement psDel = conn.prepareStatement(
                "DELETE FROM receta_medicamento WHERE cita_id = ?")) {
            psDel.setInt(1, appointmentId);
            psDel.executeUpdate();
        }
        if (items == null || items.isEmpty()) {
            return;
        }
        String insertSql = "INSERT INTO receta_medicamento (cita_id, medicamento_id, cantidad, "
                + "precio_unitario, dosis, frecuencia, duracion, indicaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement psIns = conn.prepareStatement(insertSql)) {
            for (int i = 0; i < items.size(); i++) {
                PrescriptionItem item = items.get(i);
                int medId = 0;
                if (item.getMedicationId() != null) {
                    medId = item.getMedicationId().intValue();
                } else if (item.getMedication() != null) {
                    medId = item.getMedication().getId();
                }
                BigDecimal unitPrice = BigDecimal.ZERO;
                if (item.getUnitPrice() != null) {
                    unitPrice = item.getUnitPrice();
                } else if (item.getMedication() != null && item.getMedication().getUnitPrice() != null) {
                    unitPrice = item.getMedication().getUnitPrice();
                }
                int qty = item.getQuantity();
                if (qty < 1) {
                    qty = 1;
                }
                psIns.setInt(1, appointmentId);
                psIns.setInt(2, medId);
                psIns.setInt(3, qty);
                psIns.setBigDecimal(4, unitPrice);
                psIns.setString(5, item.getDosage());
                psIns.setString(6, item.getFrequency());
                psIns.setString(7, item.getDuration());
                psIns.setString(8, item.getNotes());
                psIns.executeUpdate();
            }
        }
    }

    private void bindAppointmentParams(PreparedStatement ps, Appointment appt, String turnNumber)
            throws SQLException {
        BigDecimal base = appt.getBaseCost();
        if (base == null) {
            base = BigDecimal.ZERO;
        }
        BigDecimal discount = appt.getDiscountAmount();
        if (discount == null) {
            discount = BigDecimal.ZERO;
        }
        BigDecimal total = appt.getTotalConsultationCost();
        if (total == null) {
            total = BigDecimal.ZERO;
        }
        AppointmentStatus status = appt.getStatus();
        if (status == null) {
            status = AppointmentStatus.PROGRAMADA;
        }

        ps.setString(1, turnNumber);
        ps.setInt(2, appt.getPatientId());
        ps.setInt(3, appt.getDoctorId());
        ps.setInt(4, appt.getSpecialtyId());
        ps.setInt(5, appt.getConsultationTypeId());
        ps.setDate(6, Date.valueOf(appt.getDate()));
        ps.setTime(7, Time.valueOf(appt.getStartTime()));
        ps.setTime(8, Time.valueOf(appt.getEndTime()));
        ps.setString(9, status.name());
        ps.setBoolean(10, appt.isWalkIn());
        ps.setBigDecimal(11, base);
        ps.setBigDecimal(12, discount);
        ps.setBigDecimal(13, total);
        ps.setString(14, appt.getNotes());
        ps.setString(15, appt.getClinicalEvaluation());
        if (appt.getArrivalTime() != null) {
            ps.setTimestamp(16, Timestamp.valueOf(appt.getArrivalTime()));
        } else {
            ps.setNull(16, Types.TIMESTAMP);
        }
    }

    private Appointment mapAppointment(ResultSet rs) throws SQLException {
        BigDecimal base = rs.getBigDecimal("costo_base");
        if (base == null) {
            base = BigDecimal.ZERO;
        }
        BigDecimal discount = rs.getBigDecimal("monto_descuento");
        if (discount == null) {
            discount = BigDecimal.ZERO;
        }
        BigDecimal total = rs.getBigDecimal("costo_total_consulta");
        if (total == null) {
            total = BigDecimal.ZERO;
        }
        Timestamp arrTs = rs.getTimestamp("hora_llegada");
        LocalDateTime arrivalTime = null;
        if (arrTs != null) {
            arrivalTime = arrTs.toLocalDateTime();
        }
        Date date = rs.getDate("fecha");
        Time start = rs.getTime("hora_inicio");
        Time end = rs.getTime("hora_fin");
        String docLabel = rs.getString("tipo_documento") + " " + rs.getString("numero_documento");

        Appointment appt = new Appointment(
                rs.getInt("id"),
                rs.getString("numero_turno"),
                rs.getInt("paciente_id"),
                docLabel,
                rs.getString("paciente_nombre"),
                rs.getInt("medico_id"),
                rs.getString("medico_nombre"),
                rs.getInt("especialidad_id"),
                rs.getString("especialidad_nombre"),
                rs.getInt("tipo_consulta_id"),
                rs.getString("tipo_consulta_nombre"),
                null,
                date.toLocalDate(),
                start.toLocalTime(),
                end.toLocalTime(),
                dbToStatus(rs.getString("estado")),
                rs.getBoolean("sin_cita"),
                base,
                discount,
                total,
                rs.getString("notas"),
                arrivalTime
        );
        appt.setClinicalEvaluation(rs.getString("evaluacion_clinica"));
        return appt;
    }

    private AppointmentStatus dbToStatus(String dbValue) {
        if ("EN_ESPERA".equals(dbValue)) {
            return AppointmentStatus.EN_ESPERA;
        }
        if ("EN_CURSO".equals(dbValue)) {
            return AppointmentStatus.EN_CURSO;
        }
        if ("FINALIZADA".equals(dbValue)) {
            return AppointmentStatus.FINALIZADA;
        }
        if ("CANCELADA".equals(dbValue)) {
            return AppointmentStatus.CANCELADA;
        }
        return AppointmentStatus.PROGRAMADA;
    }

    private boolean isActiveStatus(AppointmentStatus status) {
        return status == AppointmentStatus.PROGRAMADA
                || status == AppointmentStatus.EN_ESPERA
                || status == AppointmentStatus.EN_CURSO;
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
