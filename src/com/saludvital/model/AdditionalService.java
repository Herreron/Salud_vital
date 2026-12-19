package com.saludvital.model;

import java.math.BigDecimal;

// Servicio adicional prestado por el centro médico (laboratorio, rayos X, etc.)
public class AdditionalService {

    private int id;
    private String code;
    private String name;
    private String category;
    private BigDecimal unitCost;
    private String description;
    private boolean active;

    public AdditionalService() {
        this.unitCost = BigDecimal.ZERO;
        this.active = true;
    }

    public AdditionalService(int id, String code, String name, String category,
                             BigDecimal unitCost, String description, boolean active) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.category = category;
        this.unitCost = unitCost;
        this.description = description;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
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
