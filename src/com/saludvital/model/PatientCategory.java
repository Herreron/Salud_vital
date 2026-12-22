package com.saludvital.model;

// Categoría de facturación del paciente dentro del centro médico
public enum PatientCategory {
    AFFILIATED("Afiliado"),
    PRIVATE("Particular"),
    CORPORATE_AGREEMENT("Convenio empresarial");

    private final String displayName;

    PatientCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
