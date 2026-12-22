package com.saludvital.model;

// Roles de empleados habilitados para iniciar sesión
public enum UserRole {
    RECEPTIONIST("Recepción"),
    DOCTOR("Médico"),
    ADMINISTRATOR("Administrador"),
    DIRECTOR("Dirección");

    private final String displayName;

    UserRole(String displayName) {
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
