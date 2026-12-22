package com.saludvital.model;

// Médico adscrito al centro con especialidad y consultorio asignado
public class Doctor extends User {

    private int specialtyId;
    private String specialtyName;
    private String medicalLicense;
    private String consultationRoom;
    private boolean available;
    private Integer employeeId;

    public Doctor() {
        super();
        this.available = true;
    }

    public Doctor(int id, String name, String email, String specialty) {
        super(id, name, email);
        this.specialtyName = specialty;
        this.available = true;
    }

    public Doctor(int id, String documentType, String documentNumber, String name,
                  String email, String phone, boolean active, int specialtyId,
                  String specialtyName, String medicalLicense, String consultationRoom,
                  boolean available) {
        super(id, documentType, documentNumber, name, email, phone, active);
        this.specialtyId = specialtyId;
        this.specialtyName = specialtyName;
        this.medicalLicense = medicalLicense;
        this.consultationRoom = consultationRoom;
        this.available = available;
    }

    public int getSpecialtyId() {
        return specialtyId;
    }

    public void setSpecialtyId(int specialtyId) {
        this.specialtyId = specialtyId;
    }

    public String getSpecialtyName() {
        return specialtyName;
    }

    public void setSpecialtyName(String specialtyName) {
        this.specialtyName = specialtyName;
    }

    public String getMedicalLicense() {
        return medicalLicense;
    }

    public void setMedicalLicense(String medicalLicense) {
        this.medicalLicense = medicalLicense;
    }

    public String getConsultationRoom() {
        return consultationRoom;
    }

    public void setConsultationRoom(String consultationRoom) {
        this.consultationRoom = consultationRoom;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    @Override
    public String toString() {
        return getName();
    }
}
