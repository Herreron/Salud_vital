package com.saludvital.model;

import java.math.BigDecimal;

// Catálogo de aseguradoras o EPS para pacientes afiliados
public class Insurer {

    private int id;
    private String code;
    private String name;
    private BigDecimal copayPercentage;
    private boolean active;

    public Insurer() {
        this.copayPercentage = BigDecimal.ZERO;
        this.active = true;
    }

    public Insurer(int id, String code, String name, BigDecimal copayPercentage, boolean active) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.copayPercentage = copayPercentage;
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

    public BigDecimal getCopayPercentage() {
        return copayPercentage;
    }

    public void setCopayPercentage(BigDecimal copayPercentage) {
        this.copayPercentage = copayPercentage;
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
