package com.saludvital.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Factura emitida al finalizar una consulta incluyendo servicios adicionales y abonos
public class Invoice {

    private int id;
    private String invoiceNumber;
    private int appointmentId;
    private int patientId;
    private String patientDocument;
    private String patientName;
    private LocalDateTime issueDate;
    private BigDecimal consultationCost;
    private BigDecimal servicesSubtotal;
    private BigDecimal medicationsSubtotal;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal pendingBalance;
    private InvoiceStatus status;
    private String paymentMethod;
    private List<AppointmentServiceCharge> items;
    private List<PrescriptionItem> prescriptionItems;
    private List<PaymentRecord> payments;

    public Invoice() {
        this.consultationCost = BigDecimal.ZERO;
        this.servicesSubtotal = BigDecimal.ZERO;
        this.medicationsSubtotal = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
        this.paidAmount = BigDecimal.ZERO;
        this.pendingBalance = BigDecimal.ZERO;
        this.status = InvoiceStatus.PENDIENTE;
        this.items = new ArrayList<AppointmentServiceCharge>();
        this.prescriptionItems = new ArrayList<PrescriptionItem>();
        this.payments = new ArrayList<PaymentRecord>();
    }

    public Invoice(int id, String invoiceNumber, int appointmentId, int patientId,
                   String patientDocument, String patientName, LocalDateTime issueDate,
                   BigDecimal consultationCost, BigDecimal servicesSubtotal,
                   BigDecimal discountAmount, BigDecimal totalAmount, BigDecimal paidAmount,
                   BigDecimal pendingBalance, InvoiceStatus status, String paymentMethod) {
        this();
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.patientDocument = patientDocument;
        this.patientName = patientName;
        this.issueDate = issueDate;
        this.consultationCost = consultationCost;
        this.servicesSubtotal = servicesSubtotal;
        this.discountAmount = discountAmount;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.pendingBalance = pendingBalance;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public String getPatientDocument() {
        return patientDocument;
    }

    public void setPatientDocument(String patientDocument) {
        this.patientDocument = patientDocument;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    public BigDecimal getConsultationCost() {
        return consultationCost;
    }

    public void setConsultationCost(BigDecimal consultationCost) {
        this.consultationCost = consultationCost;
    }

    public BigDecimal getServicesSubtotal() {
        return servicesSubtotal;
    }

    public void setServicesSubtotal(BigDecimal servicesSubtotal) {
        this.servicesSubtotal = servicesSubtotal;
    }

    public BigDecimal getMedicationsSubtotal() {
        return medicationsSubtotal;
    }

    public void setMedicationsSubtotal(BigDecimal medicationsSubtotal) {
        this.medicationsSubtotal = medicationsSubtotal;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public BigDecimal getPendingBalance() {
        return pendingBalance;
    }

    public void setPendingBalance(BigDecimal pendingBalance) {
        this.pendingBalance = pendingBalance;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public List<AppointmentServiceCharge> getItems() {
        return items;
    }

    public void setItems(List<AppointmentServiceCharge> items) {
        this.items = items;
    }

    public List<PrescriptionItem> getPrescriptionItems() {
        return prescriptionItems;
    }

    public void setPrescriptionItems(List<PrescriptionItem> prescriptionItems) {
        if (prescriptionItems != null) {
            this.prescriptionItems = prescriptionItems;
        } else {
            this.prescriptionItems = new ArrayList<PrescriptionItem>();
        }
    }

    public List<PaymentRecord> getPayments() {
        return payments;
    }

    public void setPayments(List<PaymentRecord> payments) {
        this.payments = payments;
    }
}
