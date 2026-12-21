package com.saludvital.dao;

import com.saludvital.model.Invoice;
import com.saludvital.model.PaymentRecord;
import java.math.BigDecimal;
import java.util.List;

// Contrato para generar facturas, registrar pagos/abonos y controlar deudas pendientes
public interface InvoiceDAO {

    List<Invoice> findAll();

    Invoice findById(int id);

    Invoice findByAppointment(int appointmentId);

    List<Invoice> findByPatient(int patientId);

    List<Invoice> findPendingDebts();

    BigDecimal getTotalDebtByPatient(int patientId);

    Invoice save(Invoice invoice);

    void update(Invoice invoice);

    PaymentRecord registerPayment(int invoiceId, PaymentRecord payment);
}
