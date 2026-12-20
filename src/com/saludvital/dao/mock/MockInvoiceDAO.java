package com.saludvital.dao.mock;

import com.saludvital.dao.InvoiceDAO;
import com.saludvital.model.Invoice;
import com.saludvital.model.InvoiceStatus;
import com.saludvital.model.PaymentRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de InvoiceDAO
public class MockInvoiceDAO implements InvoiceDAO {

    private final MockDataStore store;

    public MockInvoiceDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<Invoice> findAll() {
        return new ArrayList<Invoice>(store.getInvoices());
    }

    @Override
    public Invoice findById(int id) {
        List<Invoice> list = store.getInvoices();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public Invoice findByAppointment(int appointmentId) {
        List<Invoice> list = store.getInvoices();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getAppointmentId() == appointmentId) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public List<Invoice> findByPatient(int patientId) {
        List<Invoice> result = new ArrayList<Invoice>();
        List<Invoice> list = store.getInvoices();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getPatientId() == patientId) {
                result.add(list.get(i));
            }
        }
        return result;
    }

    @Override
    public List<Invoice> findPendingDebts() {
        List<Invoice> result = new ArrayList<Invoice>();
        List<Invoice> list = store.getInvoices();
        for (int i = 0; i < list.size(); i++) {
            Invoice inv = list.get(i);
            if ((inv.getStatus() == InvoiceStatus.PENDIENTE || inv.getStatus() == InvoiceStatus.PARCIAL)
                    && inv.getPendingBalance().compareTo(BigDecimal.ZERO) > 0) {
                result.add(inv);
            }
        }
        return result;
    }

    @Override
    public BigDecimal getTotalDebtByPatient(int patientId) {
        BigDecimal total = BigDecimal.ZERO;
        List<Invoice> list = store.getInvoices();
        for (int i = 0; i < list.size(); i++) {
            Invoice inv = list.get(i);
            if (inv.getPatientId() == patientId
                    && (inv.getStatus() == InvoiceStatus.PENDIENTE || inv.getStatus() == InvoiceStatus.PARCIAL)) {
                total = total.add(inv.getPendingBalance());
            }
        }
        return total;
    }

    @Override
    public Invoice save(Invoice invoice) {
        int id = store.nextInvoiceId();
        invoice.setId(id);
        if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().trim().isEmpty()) {
            invoice.setInvoiceNumber("FV-2026-0" + id);
        }
        if (invoice.getIssueDate() == null) {
            invoice.setIssueDate(LocalDateTime.now());
        }
        store.getInvoices().add(invoice);
        return invoice;
    }

    @Override
    public void update(Invoice invoice) {
        List<Invoice> list = store.getInvoices();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == invoice.getId()) {
                list.set(i, invoice);
                return;
            }
        }
    }

    @Override
    public PaymentRecord registerPayment(int invoiceId, PaymentRecord payment) {
        Invoice invoice = findById(invoiceId);
        if (invoice == null) {
            return null;
        }
        payment.setId(store.nextPaymentId());
        payment.setInvoiceId(invoiceId);
        if (payment.getPaymentDate() == null) {
            payment.setPaymentDate(LocalDateTime.now());
        }
        store.getPaymentRecords().add(payment);
        invoice.getPayments().add(payment);

        BigDecimal newPaid = invoice.getPaidAmount().add(payment.getAmount());
        BigDecimal newPending = invoice.getTotalAmount().subtract(newPaid);
        if (newPending.compareTo(BigDecimal.ZERO) <= 0) {
            newPending = BigDecimal.ZERO;
            invoice.setStatus(InvoiceStatus.PAGADA);
        } else {
            invoice.setStatus(InvoiceStatus.PARCIAL);
        }
        invoice.setPaidAmount(newPaid);
        invoice.setPendingBalance(newPending);
        invoice.setPaymentMethod(payment.getPaymentMethod());
        return payment;
    }
}
