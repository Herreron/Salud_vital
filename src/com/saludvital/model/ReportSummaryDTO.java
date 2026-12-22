package com.saludvital.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

// DTO con indicadores consolidados para los informes gerenciales de Administración
public class ReportSummaryDTO {

    private int year;
    private int month;
    private int totalAppointments;
    private int cancelledAppointments;
    private double cancellationRate;
    private BigDecimal additionalServicesIncome;
    private Map<String, Double> doctorOccupancy;
    private Map<String, Integer> mostRequestedServices;

    public ReportSummaryDTO() {
        this.additionalServicesIncome = BigDecimal.ZERO;
        this.doctorOccupancy = new LinkedHashMap<String, Double>();
        this.mostRequestedServices = new LinkedHashMap<String, Integer>();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getTotalAppointments() {
        return totalAppointments;
    }

    public void setTotalAppointments(int totalAppointments) {
        this.totalAppointments = totalAppointments;
    }

    public int getCancelledAppointments() {
        return cancelledAppointments;
    }

    public void setCancelledAppointments(int cancelledAppointments) {
        this.cancelledAppointments = cancelledAppointments;
    }

    public double getCancellationRate() {
        return cancellationRate;
    }

    public void setCancellationRate(double cancellationRate) {
        this.cancellationRate = cancellationRate;
    }

    public BigDecimal getAdditionalServicesIncome() {
        return additionalServicesIncome;
    }

    public void setAdditionalServicesIncome(BigDecimal additionalServicesIncome) {
        this.additionalServicesIncome = additionalServicesIncome;
    }

    public Map<String, Double> getDoctorOccupancy() {
        return doctorOccupancy;
    }

    public void setDoctorOccupancy(Map<String, Double> doctorOccupancy) {
        this.doctorOccupancy = doctorOccupancy;
    }

    public Map<String, Integer> getMostRequestedServices() {
        return mostRequestedServices;
    }

    public void setMostRequestedServices(Map<String, Integer> mostRequestedServices) {
        this.mostRequestedServices = mostRequestedServices;
    }
}
