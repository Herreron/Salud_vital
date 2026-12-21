package com.saludvital.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Cargo de un servicio adicional registrado con fecha y hora para una cita o paciente
public class AppointmentServiceCharge {

    private int id;
    private int appointmentId;
    private int patientId;
    private int serviceId;
    private String serviceName;
    private int quantity;
    private BigDecimal unitCost;
    private BigDecimal subtotal;
    private LocalDateTime chargedAt;
    private String notes;

    public AppointmentServiceCharge() {
        this.quantity = 1;
        this.unitCost = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
    }

    public AppointmentServiceCharge(int id, int appointmentId, int patientId, int serviceId,
                                    String serviceName, int quantity, BigDecimal unitCost,
                                    BigDecimal subtotal, LocalDateTime chargedAt, String notes) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.subtotal = subtotal;
        this.chargedAt = chargedAt;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public LocalDateTime getChargedAt() {
        return chargedAt;
    }

    public void setChargedAt(LocalDateTime chargedAt) {
        this.chargedAt = chargedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
