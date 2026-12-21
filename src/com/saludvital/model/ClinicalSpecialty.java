package com.saludvital.model;

// Catálogo de especialidades clínicas disponibles
public class ClinicalSpecialty {

    private int id;
    private String name;
    private String description;
    private int defaultConsultationTypeId;
    private boolean active;

    public ClinicalSpecialty() {
        this.active = true;
    }

    public ClinicalSpecialty(int id, String name, String description,
                             int defaultConsultationTypeId, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.defaultConsultationTypeId = defaultConsultationTypeId;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDefaultConsultationTypeId() {
        return defaultConsultationTypeId;
    }

    public void setDefaultConsultationTypeId(int defaultConsultationTypeId) {
        this.defaultConsultationTypeId = defaultConsultationTypeId;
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
