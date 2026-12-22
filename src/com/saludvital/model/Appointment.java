package com.saludvital.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Cita médica agendada o turno inmediato sin cita previa
public class Appointment {

    private int id;
    private String turnNumber;
    private int patientId;
    private String patientDocument;
    private String patientName;
    private int doctorId;
    private String doctorName;
    private int specialtyId;
    private String specialtyName;
    private int consultationTypeId;
    private String consultationTypeName;
    private Integer scheduleSlotId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentStatus status;
    private boolean walkIn;
    private BigDecimal baseCost;
    private BigDecimal discountAmount;
    private BigDecimal totalConsultationCost;
    private String notes;
    private String clinicalEvaluation;
    private LocalDateTime arrivalTime;
    private List<PrescriptionItem> prescriptionItems;

    public Appointment() {
        this.status = AppointmentStatus.PROGRAMADA;
        this.baseCost = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.totalConsultationCost = BigDecimal.ZERO;
        this.prescriptionItems = new ArrayList<PrescriptionItem>();
    }

    public Appointment(int id, String turnNumber, int patientId, String patientDocument,
                       String patientName, int doctorId, String doctorName, int specialtyId,
                       String specialtyName, int consultationTypeId, String consultationTypeName,
                       Integer scheduleSlotId, LocalDate date, LocalTime startTime,
                       LocalTime endTime, AppointmentStatus status, boolean walkIn,
                       BigDecimal baseCost, BigDecimal discountAmount,
                       BigDecimal totalConsultationCost, String notes, LocalDateTime arrivalTime) {
        this.id = id;
        this.turnNumber = turnNumber;
        this.patientId = patientId;
        this.patientDocument = patientDocument;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialtyId = specialtyId;
        this.specialtyName = specialtyName;
        this.consultationTypeId = consultationTypeId;
        this.consultationTypeName = consultationTypeName;
        this.scheduleSlotId = scheduleSlotId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.walkIn = walkIn;
        this.baseCost = baseCost;
        this.discountAmount = discountAmount;
        this.totalConsultationCost = totalConsultationCost;
        this.notes = notes;
        this.arrivalTime = arrivalTime;
        this.prescriptionItems = new ArrayList<PrescriptionItem>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTurnNumber() {
        return turnNumber;
    }

    public void setTurnNumber(String turnNumber) {
        this.turnNumber = turnNumber;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public String getPatientDocument() {
        return patientDocument;
    }

    public void setPatientDocument(String patientDocument) {
        this.patientDocument = patientDocument;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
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

    public int getConsultationTypeId() {
        return consultationTypeId;
    }

    public void setConsultationTypeId(int consultationTypeId) {
        this.consultationTypeId = consultationTypeId;
    }

    public String getConsultationTypeName() {
        return consultationTypeName;
    }

    public void setConsultationTypeName(String consultationTypeName) {
        this.consultationTypeName = consultationTypeName;
    }

    public Integer getScheduleSlotId() {
        return scheduleSlotId;
    }

    public void setScheduleSlotId(Integer scheduleSlotId) {
        this.scheduleSlotId = scheduleSlotId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public boolean isWalkIn() {
        return walkIn;
    }

    public void setWalkIn(boolean walkIn) {
        this.walkIn = walkIn;
    }

    public BigDecimal getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(BigDecimal baseCost) {
        this.baseCost = baseCost;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalConsultationCost() {
        return totalConsultationCost;
    }

    public void setTotalConsultationCost(BigDecimal totalConsultationCost) {
        this.totalConsultationCost = totalConsultationCost;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getClinicalEvaluation() {
        return clinicalEvaluation;
    }

    public void setClinicalEvaluation(String clinicalEvaluation) {
        this.clinicalEvaluation = clinicalEvaluation;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public List<PrescriptionItem> getPrescriptionItems() {
        return prescriptionItems;
    }

    public void setPrescriptionItems(List<PrescriptionItem> prescriptionItems) {
        if (prescriptionItems != null) {
            this.prescriptionItems = prescriptionItems;
        } else {
            this.prescriptionItems = new ArrayList<PrescriptionItem>();
        }
    }
}
