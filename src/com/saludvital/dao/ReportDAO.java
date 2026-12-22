package com.saludvital.dao;

import com.saludvital.model.Appointment;
import com.saludvital.model.ReportSummaryDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// Contrato para los informes gerenciales de Administración
public interface ReportDAO {

    List<Appointment> getPatientAppointmentsReport(String patientDocument);

    BigDecimal getMonthlyAdditionalServicesIncome(int year, int month);

    Map<String, Double> getDoctorOccupancyReport();

    Map<String, Integer> getMostRequestedServices();

    double getCancellationRate();

    ReportSummaryDTO getGeneralSummary(int year, int month);
}
