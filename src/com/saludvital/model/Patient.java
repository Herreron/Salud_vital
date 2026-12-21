package com.saludvital.model;

import java.time.LocalDate;
import java.time.Period;

// Paciente del centro médico con categoría de afiliación y relación reflexiva de codeudoría
public class Patient extends User {

    private LocalDate birthDate;
    private String address;
    private PatientCategory category;
    private Integer insurerId;
    private String insurerName;
    private String affiliationType;
    private String affiliationStatus;
    private Integer agreementId;
    private String agreementName;
    private String employeeCode;
    private String medicalRecordNumber;
    private Integer guarantorPatientId;

    public Patient() {
        super();
        this.category = PatientCategory.PRIVATE;
    }

    public Patient(int id, String name, String email, String medicalRecord) {
        super(id, name, email);
        this.medicalRecordNumber = medicalRecord;
        this.category = PatientCategory.PRIVATE;
    }

    public Patient(int id, String documentType, String documentNumber, String name,
                   String email, String phone, boolean active, LocalDate birthDate,
                   String address, PatientCategory category, Integer insurerId,
                   String insurerName, String affiliationType, String affiliationStatus,
                   Integer agreementId, String agreementName, String employeeCode,
                   String medicalRecordNumber, Integer guarantorPatientId) {
        super(id, documentType, documentNumber, name, email, phone, active);
        this.birthDate = birthDate;
        this.address = address;
        this.category = category;
        this.insurerId = insurerId;
        this.insurerName = insurerName;
        this.affiliationType = affiliationType;
        this.affiliationStatus = affiliationStatus;
        this.agreementId = agreementId;
        this.agreementName = agreementName;
        this.employeeCode = employeeCode;
        this.medicalRecordNumber = medicalRecordNumber;
        this.guarantorPatientId = guarantorPatientId;
    }

    public int getAge() {
        if (birthDate == null) {
            return 0;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public PatientCategory getCategory() {
        return category;
    }

    public void setCategory(PatientCategory category) {
        this.category = category;
    }

    public Integer getInsurerId() {
        return insurerId;
    }

    public void setInsurerId(Integer insurerId) {
        this.insurerId = insurerId;
    }

    public String getInsurerName() {
        return insurerName;
    }

    public void setInsurerName(String insurerName) {
        this.insurerName = insurerName;
    }

    public String getAffiliationType() {
        return affiliationType;
    }

    public void setAffiliationType(String affiliationType) {
        this.affiliationType = affiliationType;
    }

    public String getAffiliationStatus() {
        return affiliationStatus;
    }

    public void setAffiliationStatus(String affiliationStatus) {
        this.affiliationStatus = affiliationStatus;
    }

    public Integer getAgreementId() {
        return agreementId;
    }

    public void setAgreementId(Integer agreementId) {
        this.agreementId = agreementId;
    }

    public String getAgreementName() {
        return agreementName;
    }

    public void setAgreementName(String agreementName) {
        this.agreementName = agreementName;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getMedicalRecordNumber() {
        return medicalRecordNumber;
    }

    public void setMedicalRecordNumber(String medicalRecordNumber) {
        this.medicalRecordNumber = medicalRecordNumber;
    }

    public Integer getGuarantorPatientId() {
        return guarantorPatientId;
    }

    public void setGuarantorPatientId(Integer guarantorPatientId) {
        this.guarantorPatientId = guarantorPatientId;
    }
}
