package com.saludvital.model;

import java.math.BigDecimal;

// Catálogo de medicamentos disponibles para prescripción médica
public class Medication {

    private int id;
    private String name;
    private String concentration;
    private String presentation;
    private String administrationRoute;
    private String description;
    private BigDecimal unitPrice;
    private boolean active;

    public Medication() {
        this.unitPrice = BigDecimal.ZERO;
        this.active = true;
    }

    public Medication(int id, String name, String concentration, String presentation,
                      String administrationRoute, String description,
                      BigDecimal unitPrice, boolean active) {
        this.id = id;
        this.name = name;
        this.concentration = concentration;
        this.presentation = presentation;
        this.administrationRoute = administrationRoute;
        this.description = description;
        if (unitPrice != null) {
            this.unitPrice = unitPrice;
        } else {
            this.unitPrice = BigDecimal.ZERO;
        }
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

    public String getConcentration() {
        return concentration;
    }

    public void setConcentration(String concentration) {
        this.concentration = concentration;
    }

    public String getPresentation() {
        return presentation;
    }

    public void setPresentation(String presentation) {
        this.presentation = presentation;
    }

    public String getAdministrationRoute() {
        return administrationRoute;
    }

    public void setAdministrationRoute(String administrationRoute) {
        this.administrationRoute = administrationRoute;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice != null) {
            this.unitPrice = unitPrice;
        } else {
            this.unitPrice = BigDecimal.ZERO;
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // Muestra nombre, concentración y presentación sin precio para uso clínico
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (name != null) {
            sb.append(name);
        }
        if (concentration != null && !concentration.trim().isEmpty()) {
            sb.append(" ").append(concentration.trim());
        }
        if (presentation != null && !presentation.trim().isEmpty()) {
            sb.append(" (").append(presentation.trim()).append(")");
        }
        return sb.toString();
    }
}
