package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.ReportDAO;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.ReportSummaryDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Implementación JDBC para informes gerenciales usando solo SQL básico
public class JdbcReportDAO implements ReportDAO {

    private static final int DAILY_SLOTS_PER_DOCTOR = 16;
    private static final int OCCUPANCY_WINDOW_DAYS = 15;

    @Override
    public List<Appointment> getPatientAppointmentsReport(String patientDocument) {
        List<Appointment> result = new ArrayList<Appointment>();
        if (patientDocument == null || patientDocument.trim().isEmpty()) {
            return result;
        }
        String pattern = "%" + patientDocument.trim() + "%";
        String sql = "SELECT c.id, c.numero_turno, c.paciente_id, p.tipo_documento, "
                + "p.numero_documento, p.nombre AS paciente_nombre, "
                + "c.medico_id, m.nombre AS medico_nombre, "
                + "c.especialidad_id, e.nombre AS especialidad_nombre, "
                + "c.tipo_consulta_id, tc.nombre AS tipo_consulta_nombre, "
                + "c.fecha, c.hora_inicio, c.hora_fin, c.estado, c.sin_cita, "
                + "c.costo_base, c.monto_descuento, c.costo_total_consulta, "
                + "c.notas, c.evaluacion_clinica, c.hora_llegada "
                + "FROM cita c "
                + "INNER JOIN paciente p ON c.paciente_id = p.id "
                + "INNER JOIN medico m ON c.medico_id = m.id "
                + "INNER JOIN especialidad e ON c.especialidad_id = e.id "
                + "INNER JOIN tipo_consulta tc ON c.tipo_consulta_id = tc.id "
                + "WHERE p.numero_documento ILIKE ? "
                + "ORDER BY c.fecha DESC, c.hora_inicio DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapAppointment(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al generar reporte de citas por paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public BigDecimal getMonthlyAdditionalServicesIncome(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);
        String sql = "SELECT SUM(subtotal) FROM cita_servicio WHERE fecha_cargo BETWEEN ? AND ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(start));
            ps.setTimestamp(2, Timestamp.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    if (total != null) {
                        return total;
                    }
                }
            }
            return BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular ingresos mensuales por servicios: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Double> getDoctorOccupancyReport() {
        Map<String, Double> result = new LinkedHashMap<String, Double>();
        LocalDate start = LocalDate.now().minusDays(7);
        LocalDate end = start.plusDays(OCCUPANCY_WINDOW_DAYS - 1);
        int totalSlots = DAILY_SLOTS_PER_DOCTOR * OCCUPANCY_WINDOW_DAYS;

        Map<Integer, Integer> countsByDoctor = new HashMap<Integer, Integer>();
        String countSql = "SELECT medico_id, COUNT(*) FROM cita "
                + "WHERE estado IN ('PROGRAMADA', 'EN_ESPERA', 'EN_CURSO', 'FINALIZADA') "
                + "AND fecha BETWEEN ? AND ? "
                + "GROUP BY medico_id";
        String doctorSql = "SELECT id, nombre FROM medico ORDER BY nombre";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCount = conn.prepareStatement(countSql)) {
                psCount.setDate(1, Date.valueOf(start));
                psCount.setDate(2, Date.valueOf(end));
                try (ResultSet rsCount = psCount.executeQuery()) {
                    while (rsCount.next()) {
                        countsByDoctor.put(Integer.valueOf(rsCount.getInt(1)),
                                Integer.valueOf(rsCount.getInt(2)));
                    }
                }
            }

            try (PreparedStatement psDoc = conn.prepareStatement(doctorSql);
                 ResultSet rsDoc = psDoc.executeQuery()) {
                while (rsDoc.next()) {
                    int docId = rsDoc.getInt("id");
                    String docName = rsDoc.getString("nombre");
                    int occupied = 0;
                    if (countsByDoctor.containsKey(Integer.valueOf(docId))) {
                        occupied = countsByDoctor.get(Integer.valueOf(docId)).intValue();
                    }
                    double rate = 0.0;
                    if (totalSlots > 0) {
                        rate = (occupied * 100.0) / totalSlots;
                    }
                    result.put(docName, Double.valueOf(rate));
                }
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular ocupación médica: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Integer> getMostRequestedServices() {
        Map<String, Integer> result = new LinkedHashMap<String, Integer>();
        String sql = "SELECT s.nombre, SUM(cs.cantidad) "
                + "FROM cita_servicio cs "
                + "INNER JOIN servicio s ON cs.servicio_id = s.id "
                + "GROUP BY s.nombre "
                + "ORDER BY SUM(cs.cantidad) DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int total = rs.getInt(2);
                if (rs.wasNull()) {
                    total = 0;
                }
                result.put(rs.getString(1), Integer.valueOf(total));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar servicios más solicitados: " + e.getMessage(), e);
        }
    }

    @Override
    public double getCancellationRate() {
        String sql = "SELECT estado, COUNT(*) FROM cita GROUP BY estado";
        int total = 0;
        int cancelled = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String status = rs.getString(1);
                int count = rs.getInt(2);
                total = total + count;
                if ("CANCELADA".equals(status)) {
                    cancelled = cancelled + count;
                }
            }
            if (total == 0) {
                return 0.0;
            }
            return (cancelled * 100.0) / total;
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular tasa de cancelación: " + e.getMessage(), e);
        }
    }

    @Override
    public ReportSummaryDTO getGeneralSummary(int year, int month) {
        ReportSummaryDTO dto = new ReportSummaryDTO();
        dto.setYear(year);
        dto.setMonth(month);

        String sql = "SELECT estado, COUNT(*) FROM cita GROUP BY estado";
        int total = 0;
        int cancelled = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String status = rs.getString(1);
                int count = rs.getInt(2);
                total = total + count;
                if ("CANCELADA".equals(status)) {
                    cancelled = cancelled + count;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al generar resumen general: " + e.getMessage(), e);
        }

        dto.setTotalAppointments(total);
        dto.setCancelledAppointments(cancelled);
        if (total == 0) {
            dto.setCancellationRate(0.0);
        } else {
            dto.setCancellationRate((cancelled * 100.0) / total);
        }
        dto.setAdditionalServicesIncome(getMonthlyAdditionalServicesIncome(year, month));
        dto.setDoctorOccupancy(getDoctorOccupancyReport());
        dto.setMostRequestedServices(getMostRequestedServices());
        return dto;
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
}
