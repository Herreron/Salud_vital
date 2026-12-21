package com.saludvital.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Convenio empresarial con porcentaje de descuento y vigencia
public class InsuranceAgreement {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private String companyName;
    private String nit;
    private String contact;
    private BigDecimal discountPercentage;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private String benefits;
    private boolean active;

    public InsuranceAgreement() {
        this.discountPercentage = BigDecimal.ZERO;
        this.active = true;
    }

    public InsuranceAgreement(int id, String companyName, String nit, BigDecimal discountPercentage,
                              LocalDate validFrom, LocalDate validUntil, String benefits, boolean active) {
        this.id = id;
        this.companyName = companyName;
        this.nit = nit;
        this.discountPercentage = discountPercentage;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.benefits = benefits;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isCurrentlyValid() {
        if (!active) {
            return false;
        }
        LocalDate today = LocalDate.now();
        if (validFrom != null && today.isBefore(validFrom)) {
            return false;
        }
        if (validUntil != null && today.isAfter(validUntil)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        String discountText = "0";
        if (discountPercentage != null) {
            discountText = discountPercentage.stripTrailingZeros().toPlainString();
        }
        if (validUntil != null) {
            return companyName + " (" + discountText + "% desc. - Vigente hasta "
                    + validUntil.format(DATE_FORMATTER) + ")";
        }
        return companyName + " (" + discountText + "% desc.)";
    }
}
