package com.saludvital.model;

import java.math.BigDecimal;

// Tipo de consulta con tarifa base y duración estimada
public class ConsultationType {

    private int id;
    private String name;
    private BigDecimal baseCost;
    private int durationMinutes;
    private String description;
    private boolean active;

    public ConsultationType() {
        this.baseCost = BigDecimal.ZERO;
        this.active = true;
    }

    public ConsultationType(int id, String name, BigDecimal baseCost, int durationMinutes,
                            String description, boolean active) {
        this.id = id;
        this.name = name;
        this.baseCost = baseCost;
        this.durationMinutes = durationMinutes;
        this.description = description;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(BigDecimal baseCost) {
        this.baseCost = baseCost;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return name;
    }
}
