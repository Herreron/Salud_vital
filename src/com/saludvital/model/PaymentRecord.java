package com.saludvital.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Registro de pago o abono aplicado a una factura
public class PaymentRecord {

    private int id;
    private int invoiceId;
    private LocalDateTime paymentDate;
    private BigDecimal amount;
    private String paymentMethod;
    private String reference;
    private String registeredBy;
    private Integer registeredByEmployeeId;

    public PaymentRecord() {
        this.amount = BigDecimal.ZERO;
    }

    public PaymentRecord(int id, int invoiceId, LocalDateTime paymentDate, BigDecimal amount,
                         String paymentMethod, String reference, String registeredBy) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.reference = reference;
        this.registeredBy = registeredBy;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getRegisteredBy() {
        return registeredBy;
    }

    public void setRegisteredBy(String registeredBy) {
        this.registeredBy = registeredBy;
    }

    public Integer getRegisteredByEmployeeId() {
        return registeredByEmployeeId;
    }

    public void setRegisteredByEmployeeId(Integer registeredByEmployeeId) {
        this.registeredByEmployeeId = registeredByEmployeeId;
    }
}
