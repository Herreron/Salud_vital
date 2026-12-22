package com.saludvital.model;

import java.time.LocalDate;

// Empleado del centro médico con credenciales, rol y supervisor (relación reflexiva)
public class Employee extends User {

    private String username;
    private String password;
    private UserRole role;
    private Integer supervisorId;
    private String supervisorName;
    private String department;
    private LocalDate hireDate;
    private Integer linkedDoctorId;
    private String medicalLicense;
    private String workShift;

    public Employee() {
        super();
    }

    public Employee(int id, String documentType, String documentNumber, String name,
                    String email, String phone, boolean active, String username,
                    String password, UserRole role, Integer supervisorId,
                    String supervisorName, String department, LocalDate hireDate,
                    Integer linkedDoctorId) {
        super(id, documentType, documentNumber, name, email, phone, active);
        this.username = username;
        this.password = password;
        this.role = role;
        this.supervisorId = supervisorId;
        this.supervisorName = supervisorName;
        this.department = department;
        this.hireDate = hireDate;
        this.linkedDoctorId = linkedDoctorId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Integer getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Integer supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Integer getLinkedDoctorId() {
        return linkedDoctorId;
    }

    public void setLinkedDoctorId(Integer linkedDoctorId) {
        this.linkedDoctorId = linkedDoctorId;
    }

    public String getMedicalLicense() {
        return medicalLicense;
    }

    public void setMedicalLicense(String medicalLicense) {
        this.medicalLicense = medicalLicense;
    }

    public String getWorkShift() {
        return workShift;
    }

    public void setWorkShift(String workShift) {
        this.workShift = workShift;
    }

    @Override
    public String toString() {
        if (role != null) {
            return getName() + " - " + role.getDisplayName();
        }
        return getName();
    }
}
