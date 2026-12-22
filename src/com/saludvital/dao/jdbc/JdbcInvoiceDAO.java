package com.saludvital.dao.jdbc;

import com.saludvital.config.DatabaseConnection;
import com.saludvital.dao.InvoiceDAO;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.Invoice;
import com.saludvital.model.InvoiceStatus;
import com.saludvital.model.Medication;
import com.saludvital.model.PaymentRecord;
import com.saludvital.model.PrescriptionItem;
import java.math.BigDecimal;
import com.saludvital.util.JdbcUtil;
import com.saludvital.util.ValidationUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Implementación JDBC para facturas, abonos y sincronización de deudas por paciente
public class JdbcInvoiceDAO implements InvoiceDAO {

    private static final String BASE_SELECT =
            "SELECT f.id, f.numero_factura, f.cita_id, f.paciente_id, "
            + "p.tipo_documento, p.numero_documento, p.nombre AS paciente_nombre, "
            + "f.fecha_emision, f.costo_consulta, f.subtotal_servicios, "
            + "f.subtotal_medicamentos, f.monto_descuento, f.monto_total, "
            + "f.monto_pagado, f.saldo_pendiente, f.estado, f.metodo_pago "
            + "FROM factura f "
            + "INNER JOIN paciente p ON f.paciente_id = p.id ";

    @Override
    public List<Invoice> findAll() {
        List<Invoice> result = new ArrayList<Invoice>();
        String sql = BASE_SELECT + "ORDER BY f.fecha_emision DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapBaseInvoice(rs));
            }
            hydrateInvoicesBatch(conn, result);
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar facturas: " + e.getMessage(), e);
        }
    }

    @Override
    public Invoice findById(int id) {
        String sql = BASE_SELECT + "WHERE f.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            Invoice invoice = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    invoice = mapBaseInvoice(rs);
                }
            }
            if (invoice != null) {
                hydrateInvoiceDetails(conn, invoice);
            }
            return invoice;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar factura por id: " + e.getMessage(), e);
        }
    }

    @Override
    public Invoice findByAppointment(int appointmentId) {
        String sql = BASE_SELECT + "WHERE f.cita_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            Invoice invoice = null;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    invoice = mapBaseInvoice(rs);
                }
            }
            if (invoice != null) {
                hydrateInvoiceDetails(conn, invoice);
            }
            return invoice;
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar factura por cita: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Invoice> findByPatient(int patientId) {
        List<Invoice> result = new ArrayList<Invoice>();
        String sql = BASE_SELECT + "WHERE f.paciente_id = ? ORDER BY f.fecha_emision DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapBaseInvoice(rs));
                }
            }
            for (int i = 0; i < result.size(); i++) {
                hydrateInvoiceDetails(conn, result.get(i));
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar facturas del paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Invoice> findPendingDebts() {
        List<Invoice> result = new ArrayList<Invoice>();
        String sql = BASE_SELECT
                + "WHERE f.estado IN ('PENDIENTE', 'PARCIAL') AND f.saldo_pendiente > 0 "
                + "ORDER BY f.fecha_emision ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapBaseInvoice(rs));
            }
            hydrateInvoicesBatch(conn, result);
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar deudas pendientes: " + e.getMessage(), e);
        }
    }

    @Override
    public BigDecimal getTotalDebtByPatient(int patientId) {
        String sql = "SELECT SUM(saldo_pendiente) FROM factura "
                + "WHERE paciente_id = ? AND estado IN ('PENDIENTE', 'PARCIAL')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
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
            throw new RuntimeException("Error al calcular deuda del paciente: " + e.getMessage(), e);
        }
    }

    @Override
    public Invoice save(Invoice invoice) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String number = invoice.getInvoiceNumber();
                boolean needsNumber = false;
                if (number == null || number.trim().isEmpty()) {
                    number = "TMP-" + System.nanoTime();
                    needsNumber = true;
                }
                LocalDateTime issueDate = invoice.getIssueDate();
                if (issueDate == null) {
                    issueDate = LocalDateTime.now();
                    invoice.setIssueDate(issueDate);
                }

                String insertSql = "INSERT INTO factura (numero_factura, cita_id, paciente_id, "
                        + "fecha_emision, costo_consulta, subtotal_servicios, subtotal_medicamentos, "
                        + "monto_descuento, monto_total, monto_pagado, saldo_pendiente, "
                        + "estado, metodo_pago) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                int generatedId = 0;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, number);
                    ps.setInt(2, invoice.getAppointmentId());
                    ps.setInt(3, invoice.getPatientId());
                    ps.setTimestamp(4, Timestamp.valueOf(issueDate));
                    ps.setBigDecimal(5, ValidationUtil.safeAmount(invoice.getConsultationCost()));
                    ps.setBigDecimal(6, ValidationUtil.safeAmount(invoice.getServicesSubtotal()));
                    ps.setBigDecimal(7, ValidationUtil.safeAmount(invoice.getMedicationsSubtotal()));
                    ps.setBigDecimal(8, ValidationUtil.safeAmount(invoice.getDiscountAmount()));
                    ps.setBigDecimal(9, ValidationUtil.safeAmount(invoice.getTotalAmount()));
                    ps.setBigDecimal(10, ValidationUtil.safeAmount(invoice.getPaidAmount()));
                    ps.setBigDecimal(11, ValidationUtil.safeAmount(invoice.getPendingBalance()));
                    ps.setString(12, invoice.getStatus().name());
                    ps.setString(13, invoice.getPaymentMethod());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedId = keys.getInt(1);
                        }
                    }
                }
                invoice.setId(generatedId);

                if (needsNumber) {
                    String finalNumber = generateUniqueInvoiceNumber(conn, issueDate.getYear(), generatedId);
                    invoice.setInvoiceNumber(finalNumber);
                    try (PreparedStatement psNum = conn.prepareStatement(
                            "UPDATE factura SET numero_factura = ? WHERE id = ?")) {
                        psNum.setString(1, finalNumber);
                        psNum.setInt(2, generatedId);
                        psNum.executeUpdate();
                    }
                }

                recalculatePatientDebt(conn, invoice.getPatientId());
                conn.commit();
                return invoice;
            } catch (SQLException e) {
                JdbcUtil.rollbackQuietly(conn);
                throw new RuntimeException("Error al registrar factura: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                JdbcUtil.rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC: " + e.getMessage(), e);
        }
    }

    private String generateUniqueInvoiceNumber(Connection conn, int year, int startNum)
            throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM factura WHERE numero_factura = ?";
        int num = startNum;
        while (true) {
            String candidate = String.format("FV-%d-%04d", year, num);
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
    public void update(Invoice invoice) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE factura SET costo_consulta = ?, subtotal_servicios = ?, "
                        + "subtotal_medicamentos = ?, monto_descuento = ?, monto_total = ?, "
                        + "monto_pagado = ?, saldo_pendiente = ?, estado = ?, metodo_pago = ? "
                        + "WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setBigDecimal(1, ValidationUtil.safeAmount(invoice.getConsultationCost()));
                    ps.setBigDecimal(2, ValidationUtil.safeAmount(invoice.getServicesSubtotal()));
                    ps.setBigDecimal(3, ValidationUtil.safeAmount(invoice.getMedicationsSubtotal()));
                    ps.setBigDecimal(4, ValidationUtil.safeAmount(invoice.getDiscountAmount()));
                    ps.setBigDecimal(5, ValidationUtil.safeAmount(invoice.getTotalAmount()));
                    ps.setBigDecimal(6, ValidationUtil.safeAmount(invoice.getPaidAmount()));
                    ps.setBigDecimal(7, ValidationUtil.safeAmount(invoice.getPendingBalance()));
                    ps.setString(8, invoice.getStatus().name());
                    ps.setString(9, invoice.getPaymentMethod());
                    ps.setInt(10, invoice.getId());
                    ps.executeUpdate();
                }

                recalculatePatientDebt(conn, invoice.getPatientId());
                conn.commit();
            } catch (SQLException e) {
                JdbcUtil.rollbackQuietly(conn);
                throw new RuntimeException("Error al actualizar factura: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                JdbcUtil.rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC: " + e.getMessage(), e);
        }
    }

    @Override
    public PaymentRecord registerPayment(int invoiceId, PaymentRecord payment) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int patientId = 0;
                BigDecimal totalAmount = BigDecimal.ZERO;
                BigDecimal paidAmount = BigDecimal.ZERO;

                String findInvSql = "SELECT paciente_id, monto_total, monto_pagado "
                        + "FROM factura WHERE id = ?";
                try (PreparedStatement psFind = conn.prepareStatement(findInvSql)) {
                    psFind.setInt(1, invoiceId);
                    try (ResultSet rs = psFind.executeQuery()) {
                        if (!rs.next()) {
                            return null;
                        }
                        patientId = rs.getInt("paciente_id");
                        totalAmount = ValidationUtil.safeAmount(rs.getBigDecimal("monto_total"));
                        paidAmount = ValidationUtil.safeAmount(rs.getBigDecimal("monto_pagado"));
                    }
                }

                LocalDateTime paymentDate = payment.getPaymentDate();
                if (paymentDate == null) {
                    paymentDate = LocalDateTime.now();
                    payment.setPaymentDate(paymentDate);
                }
                BigDecimal payAmount = ValidationUtil.safeAmount(payment.getAmount());
                payment.setInvoiceId(invoiceId);

                String insertPaySql = "INSERT INTO pago (factura_id, empleado_id, fecha_pago, "
                        + "monto, metodo_pago, referencia, registrado_por) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psPay = conn.prepareStatement(insertPaySql, Statement.RETURN_GENERATED_KEYS)) {
                    psPay.setInt(1, invoiceId);
                    if (payment.getRegisteredByEmployeeId() != null) {
                        psPay.setInt(2, payment.getRegisteredByEmployeeId().intValue());
                    } else {
                        psPay.setNull(2, Types.INTEGER);
                    }
                    psPay.setTimestamp(3, Timestamp.valueOf(paymentDate));
                    psPay.setBigDecimal(4, payAmount);
                    psPay.setString(5, payment.getPaymentMethod());
                    psPay.setString(6, payment.getReference());
                    psPay.setString(7, payment.getRegisteredBy());
                    psPay.executeUpdate();
                    try (ResultSet keys = psPay.getGeneratedKeys()) {
                        if (keys.next()) {
                            payment.setId(keys.getInt(1));
                        }
                    }
                }

                BigDecimal newPaid = paidAmount.add(payAmount);
                BigDecimal newPending = totalAmount.subtract(newPaid);
                InvoiceStatus newStatus = InvoiceStatus.PARCIAL;
                if (newPending.compareTo(BigDecimal.ZERO) <= 0) {
                    newPending = BigDecimal.ZERO;
                    newStatus = InvoiceStatus.PAGADA;
                }

                String updateInvSql = "UPDATE factura SET monto_pagado = ?, saldo_pendiente = ?, "
                        + "estado = ?, metodo_pago = ? WHERE id = ?";
                try (PreparedStatement psUpd = conn.prepareStatement(updateInvSql)) {
                    psUpd.setBigDecimal(1, newPaid);
                    psUpd.setBigDecimal(2, newPending);
                    psUpd.setString(3, newStatus.name());
                    psUpd.setString(4, payment.getPaymentMethod());
                    psUpd.setInt(5, invoiceId);
                    psUpd.executeUpdate();
                }

                recalculatePatientDebt(conn, patientId);
                conn.commit();
                return payment;
            } catch (SQLException e) {
                JdbcUtil.rollbackQuietly(conn);
                throw new RuntimeException("Error al registrar pago: " + e.getMessage(), e);
            } catch (RuntimeException e) {
                JdbcUtil.rollbackQuietly(conn);
                throw e;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC: " + e.getMessage(), e);
        }
    }

    private void recalculatePatientDebt(Connection conn, int patientId) throws SQLException {
        BigDecimal totalDebt = BigDecimal.ZERO;
        String sumSql = "SELECT SUM(saldo_pendiente) FROM factura "
                + "WHERE paciente_id = ? AND estado IN ('PENDIENTE', 'PARCIAL')";
        try (PreparedStatement psSum = conn.prepareStatement(sumSql)) {
            psSum.setInt(1, patientId);
            try (ResultSet rs = psSum.executeQuery()) {
                if (rs.next()) {
                    BigDecimal val = rs.getBigDecimal(1);
                    if (val != null) {
                        totalDebt = val;
                    }
                }
            }
        }
        String updPatientSql = "UPDATE paciente SET deuda_actual = ? WHERE id = ?";
        try (PreparedStatement psPat = conn.prepareStatement(updPatientSql)) {
            psPat.setBigDecimal(1, totalDebt);
            psPat.setInt(2, patientId);
            psPat.executeUpdate();
        }
    }

    // Carga cargos, recetas y pagos en 3 consultas simples evitando el problema N+1
    private void hydrateInvoicesBatch(Connection conn, List<Invoice> invoices) throws SQLException {
        if (invoices == null || invoices.isEmpty()) {
            return;
        }

        Map<Integer, List<AppointmentServiceCharge>> chargesByAppt =
                new HashMap<Integer, List<AppointmentServiceCharge>>();
        String chargeSql = "SELECT cs.id, cs.cita_id, cs.paciente_id, cs.servicio_id, s.nombre, "
                + "cs.cantidad, cs.costo_unitario, cs.subtotal, cs.fecha_cargo, cs.notas "
                + "FROM cita_servicio cs "
                + "INNER JOIN servicio s ON cs.servicio_id = s.id "
                + "ORDER BY cs.id";
        try (PreparedStatement ps = conn.prepareStatement(chargeSql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("fecha_cargo");
                LocalDateTime chargedAt = null;
                if (ts != null) {
                    chargedAt = ts.toLocalDateTime();
                }
                int apptId = rs.getInt("cita_id");
                AppointmentServiceCharge charge = new AppointmentServiceCharge(
                        rs.getInt("id"),
                        apptId,
                        rs.getInt("paciente_id"),
                        rs.getInt("servicio_id"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        ValidationUtil.safeAmount(rs.getBigDecimal("costo_unitario")),
                        ValidationUtil.safeAmount(rs.getBigDecimal("subtotal")),
                        chargedAt,
                        rs.getString("notas")
                );
                Integer key = Integer.valueOf(apptId);
                List<AppointmentServiceCharge> list = chargesByAppt.get(key);
                if (list == null) {
                    list = new ArrayList<AppointmentServiceCharge>();
                    chargesByAppt.put(key, list);
                }
                list.add(charge);
            }
        }

        Map<Integer, List<PrescriptionItem>> rxByAppt =
                new HashMap<Integer, List<PrescriptionItem>>();
        String rxSql = "SELECT r.id, r.cita_id, r.medicamento_id, r.cantidad, r.precio_unitario, "
                + "r.dosis, r.frecuencia, r.duracion, r.indicaciones, "
                + "m.nombre, m.concentracion, m.presentacion, m.via_administracion, "
                + "m.descripcion, m.precio_unitario AS med_precio, m.activo "
                + "FROM receta_medicamento r "
                + "INNER JOIN medicamento m ON r.medicamento_id = m.id "
                + "ORDER BY r.id";
        try (PreparedStatement ps = conn.prepareStatement(rxSql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BigDecimal medPrice = ValidationUtil.safeAmount(rs.getBigDecimal("med_precio"));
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
                int apptId = rs.getInt("cita_id");
                PrescriptionItem item = new PrescriptionItem(
                        rs.getInt("id"),
                        apptId,
                        med,
                        rs.getInt("cantidad"),
                        rs.getString("dosis"),
                        rs.getString("frecuencia"),
                        rs.getString("duracion"),
                        rs.getString("indicaciones")
                );
                item.setUnitPrice(histPrice);
                Integer key = Integer.valueOf(apptId);
                List<PrescriptionItem> list = rxByAppt.get(key);
                if (list == null) {
                    list = new ArrayList<PrescriptionItem>();
                    rxByAppt.put(key, list);
                }
                list.add(item);
            }
        }

        Map<Integer, List<PaymentRecord>> paymentsByInvoice =
                new HashMap<Integer, List<PaymentRecord>>();
        String paySql = "SELECT id, factura_id, empleado_id, fecha_pago, monto, "
                + "metodo_pago, referencia, registrado_por "
                + "FROM pago ORDER BY fecha_pago ASC";
        try (PreparedStatement ps = conn.prepareStatement(paySql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("fecha_pago");
                LocalDateTime payDate = null;
                if (ts != null) {
                    payDate = ts.toLocalDateTime();
                }
                int invId = rs.getInt("factura_id");
                PaymentRecord record = new PaymentRecord(
                        rs.getInt("id"),
                        invId,
                        payDate,
                        ValidationUtil.safeAmount(rs.getBigDecimal("monto")),
                        rs.getString("metodo_pago"),
                        rs.getString("referencia"),
                        rs.getString("registrado_por")
                );
                int empId = rs.getInt("empleado_id");
                if (!rs.wasNull()) {
                    record.setRegisteredByEmployeeId(Integer.valueOf(empId));
                }
                Integer key = Integer.valueOf(invId);
                List<PaymentRecord> list = paymentsByInvoice.get(key);
                if (list == null) {
                    list = new ArrayList<PaymentRecord>();
                    paymentsByInvoice.put(key, list);
                }
                list.add(record);
            }
        }

        for (int i = 0; i < invoices.size(); i++) {
            Invoice inv = invoices.get(i);
            Integer apptKey = Integer.valueOf(inv.getAppointmentId());
            Integer invKey = Integer.valueOf(inv.getId());
            List<AppointmentServiceCharge> charges = chargesByAppt.get(apptKey);
            if (charges != null) {
                inv.setItems(charges);
            } else {
                inv.setItems(new ArrayList<AppointmentServiceCharge>());
            }
            List<PrescriptionItem> rx = rxByAppt.get(apptKey);
            if (rx != null) {
                inv.setPrescriptionItems(rx);
            } else {
                inv.setPrescriptionItems(new ArrayList<PrescriptionItem>());
            }
            List<PaymentRecord> pays = paymentsByInvoice.get(invKey);
            if (pays != null) {
                inv.setPayments(pays);
            } else {
                inv.setPayments(new ArrayList<PaymentRecord>());
            }
        }
    }

    private void hydrateInvoiceDetails(Connection conn, Invoice invoice) throws SQLException {
        List<AppointmentServiceCharge> charges = new ArrayList<AppointmentServiceCharge>();
        String chargeSql = "SELECT cs.id, cs.cita_id, cs.paciente_id, cs.servicio_id, s.nombre, "
                + "cs.cantidad, cs.costo_unitario, cs.subtotal, cs.fecha_cargo, cs.notas "
                + "FROM cita_servicio cs "
                + "INNER JOIN servicio s ON cs.servicio_id = s.id "
                + "WHERE cs.cita_id = ? ORDER BY cs.id";
        try (PreparedStatement ps = conn.prepareStatement(chargeSql)) {
            ps.setInt(1, invoice.getAppointmentId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha_cargo");
                    LocalDateTime chargedAt = null;
                    if (ts != null) {
                        chargedAt = ts.toLocalDateTime();
                    }
                    charges.add(new AppointmentServiceCharge(
                            rs.getInt("id"),
                            rs.getInt("cita_id"),
                            rs.getInt("paciente_id"),
                            rs.getInt("servicio_id"),
                            rs.getString("nombre"),
                            rs.getInt("cantidad"),
                            ValidationUtil.safeAmount(rs.getBigDecimal("costo_unitario")),
                            ValidationUtil.safeAmount(rs.getBigDecimal("subtotal")),
                            chargedAt,
                            rs.getString("notas")
                    ));
                }
            }
        }
        invoice.setItems(charges);

        List<PrescriptionItem> prescriptions = new ArrayList<PrescriptionItem>();
        String rxSql = "SELECT r.id, r.cita_id, r.medicamento_id, r.cantidad, r.precio_unitario, "
                + "r.dosis, r.frecuencia, r.duracion, r.indicaciones, "
                + "m.nombre, m.concentracion, m.presentacion, m.via_administracion, "
                + "m.descripcion, m.precio_unitario AS med_precio, m.activo "
                + "FROM receta_medicamento r "
                + "INNER JOIN medicamento m ON r.medicamento_id = m.id "
                + "WHERE r.cita_id = ? ORDER BY r.id";
        try (PreparedStatement ps = conn.prepareStatement(rxSql)) {
            ps.setInt(1, invoice.getAppointmentId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal medPrice = ValidationUtil.safeAmount(rs.getBigDecimal("med_precio"));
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
                    prescriptions.add(item);
                }
            }
        }
        invoice.setPrescriptionItems(prescriptions);

        List<PaymentRecord> payments = new ArrayList<PaymentRecord>();
        String paySql = "SELECT id, factura_id, empleado_id, fecha_pago, monto, "
                + "metodo_pago, referencia, registrado_por "
                + "FROM pago WHERE factura_id = ? ORDER BY fecha_pago ASC";
        try (PreparedStatement ps = conn.prepareStatement(paySql)) {
            ps.setInt(1, invoice.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha_pago");
                    LocalDateTime payDate = null;
                    if (ts != null) {
                        payDate = ts.toLocalDateTime();
                    }
                    PaymentRecord record = new PaymentRecord(
                            rs.getInt("id"),
                            rs.getInt("factura_id"),
                            payDate,
                            ValidationUtil.safeAmount(rs.getBigDecimal("monto")),
                            rs.getString("metodo_pago"),
                            rs.getString("referencia"),
                            rs.getString("registrado_por")
                    );
                    int empId = rs.getInt("empleado_id");
                    if (!rs.wasNull()) {
                        record.setRegisteredByEmployeeId(Integer.valueOf(empId));
                    }
                    payments.add(record);
                }
            }
        }
        invoice.setPayments(payments);
    }

    private Invoice mapBaseInvoice(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("fecha_emision");
        LocalDateTime issueDate = null;
        if (ts != null) {
            issueDate = ts.toLocalDateTime();
        }
        String docLabel = rs.getString("tipo_documento") + " " + rs.getString("numero_documento");
        Invoice invoice = new Invoice(
                rs.getInt("id"),
                rs.getString("numero_factura"),
                rs.getInt("cita_id"),
                rs.getInt("paciente_id"),
                docLabel,
                rs.getString("paciente_nombre"),
                issueDate,
                ValidationUtil.safeAmount(rs.getBigDecimal("costo_consulta")),
                ValidationUtil.safeAmount(rs.getBigDecimal("subtotal_servicios")),
                ValidationUtil.safeAmount(rs.getBigDecimal("monto_descuento")),
                ValidationUtil.safeAmount(rs.getBigDecimal("monto_total")),
                ValidationUtil.safeAmount(rs.getBigDecimal("monto_pagado")),
                ValidationUtil.safeAmount(rs.getBigDecimal("saldo_pendiente")),
                dbToStatus(rs.getString("estado")),
                rs.getString("metodo_pago")
        );
        invoice.setMedicationsSubtotal(ValidationUtil.safeAmount(rs.getBigDecimal("subtotal_medicamentos")));
        return invoice;
    }

    private InvoiceStatus dbToStatus(String dbValue) {
        if ("PARCIAL".equals(dbValue)) {
            return InvoiceStatus.PARCIAL;
        }
        if ("PAGADA".equals(dbValue)) {
            return InvoiceStatus.PAGADA;
        }
        if ("ANULADA".equals(dbValue)) {
            return InvoiceStatus.ANULADA;
        }
        return InvoiceStatus.PENDIENTE;
    }
}
