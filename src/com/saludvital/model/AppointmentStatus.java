package com.saludvital.model;

// Estado operativo de una cita médica
public enum AppointmentStatus {
    PROGRAMADA("Programada"),
    EN_ESPERA("En espera"),
    EN_CURSO("En curso"),
    FINALIZADA("Finalizada"),
    CANCELADA("Cancelada");

    private final String displayName;

    AppointmentStatus(String displayName) {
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
