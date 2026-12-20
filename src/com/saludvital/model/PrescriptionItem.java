package com.saludvital.model;

import java.math.BigDecimal;

// Ítem de medicamento recetado asociado a una cita médica
public class PrescriptionItem {

    private int id;
    private int appointmentId;
    private Integer medicationId;
    private Medication medication;
    private BigDecimal unitPrice;
    private int quantity;
    private String dosage;
    private String frequency;
    private String duration;
    private String notes;

    public PrescriptionItem() {
        this.quantity = 1;
    }

    public PrescriptionItem(int id, int appointmentId, Medication medication,
                            int quantity, String dosage, String frequency,
                            String duration, String notes) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.medication = medication;
        if (medication != null) {
            this.medicationId = Integer.valueOf(medication.getId());
            if (medication.getUnitPrice() != null) {
                this.unitPrice = medication.getUnitPrice();
            }
        }
        if (quantity >= 1) {
            this.quantity = quantity;
        } else {
            this.quantity = 1;
        }
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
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

    public Integer getMedicationId() {
        return medicationId;
    }

    public void setMedicationId(Integer medicationId) {
        this.medicationId = medicationId;
    }

    public Medication getMedication() {
        return medication;
    }

    public void setMedication(Medication medication) {
        this.medication = medication;
        if (medication != null) {
            this.medicationId = Integer.valueOf(medication.getId());
            if (this.unitPrice == null && medication.getUnitPrice() != null) {
                this.unitPrice = medication.getUnitPrice();
            }
        }
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity >= 1) {
            this.quantity = quantity;
        } else {
            this.quantity = 1;
        }
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public BigDecimal getSubtotal() {
        BigDecimal effectivePrice = null;
        if (unitPrice != null) {
            effectivePrice = unitPrice;
        } else if (medication != null) {
            effectivePrice = medication.getUnitPrice();
        }
        if (effectivePrice == null) {
            return BigDecimal.ZERO;
        }
        return effectivePrice.multiply(BigDecimal.valueOf(quantity));
    }
}
