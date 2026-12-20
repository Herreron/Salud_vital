package com.saludvital.dao.mock;

import com.saludvital.dao.ReportDAO;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.Doctor;
import com.saludvital.model.DoctorScheduleSlot;
import com.saludvital.model.ReportSummaryDTO;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Implementación mock en memoria de ReportDAO
public class MockReportDAO implements ReportDAO {

    private final MockDataStore store;

    public MockReportDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<Appointment> getPatientAppointmentsReport(String patientDocument) {
        List<Appointment> result = new ArrayList<Appointment>();
        if (patientDocument == null || patientDocument.trim().isEmpty()) {
            return result;
        }
        String normalized = patientDocument.trim().toLowerCase();
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            Appointment a = list.get(i);
            if (a.getPatientDocument() != null
                    && a.getPatientDocument().toLowerCase().contains(normalized)) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public BigDecimal getMonthlyAdditionalServicesIncome(int year, int month) {
        BigDecimal total = BigDecimal.ZERO;
        List<AppointmentServiceCharge> charges = store.getServiceCharges();
        for (int i = 0; i < charges.size(); i++) {
            AppointmentServiceCharge c = charges.get(i);
            if (c.getChargedAt() != null
                    && c.getChargedAt().getYear() == year
                    && c.getChargedAt().getMonthValue() == month) {
                total = total.add(c.getSubtotal());
            }
        }
        return total;
    }

    @Override
    public Map<String, Double> getDoctorOccupancyReport() {
        Map<String, Double> result = new LinkedHashMap<String, Double>();
        List<Doctor> doctors = store.getDoctors();
        List<DoctorScheduleSlot> slots = store.getScheduleSlots();
        for (int i = 0; i < doctors.size(); i++) {
            Doctor doc = doctors.get(i);
            int totalSlots = 0;
            int occupiedSlots = 0;
            for (int j = 0; j < slots.size(); j++) {
                DoctorScheduleSlot slot = slots.get(j);
                if (slot.getDoctorId() == doc.getId()) {
                    totalSlots = totalSlots + 1;
                    if (!slot.isAvailable()) {
                        occupiedSlots = occupiedSlots + 1;
                    }
                }
            }
            double rate = 0.0;
            if (totalSlots > 0) {
                rate = (occupiedSlots * 100.0) / totalSlots;
            }
            result.put(doc.getName(), rate);
        }
        return result;
    }

    @Override
    public Map<String, Integer> getMostRequestedServices() {
        Map<String, Integer> counts = new LinkedHashMap<String, Integer>();
        List<AppointmentServiceCharge> charges = store.getServiceCharges();
        for (int i = 0; i < charges.size(); i++) {
            AppointmentServiceCharge c = charges.get(i);
            String name = c.getServiceName();
            int prev = 0;
            if (counts.containsKey(name)) {
                prev = counts.get(name);
            }
            counts.put(name, prev + c.getQuantity());
        }
        return counts;
    }

    @Override
    public double getCancellationRate() {
        List<Appointment> list = store.getAppointments();
        if (list.isEmpty()) {
            return 0.0;
        }
        int cancelled = 0;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getStatus() == AppointmentStatus.CANCELADA) {
                cancelled = cancelled + 1;
            }
        }
        return (cancelled * 100.0) / list.size();
    }

    @Override
    public ReportSummaryDTO getGeneralSummary(int year, int month) {
        ReportSummaryDTO dto = new ReportSummaryDTO();
        dto.setYear(year);
        dto.setMonth(month);
        List<Appointment> all = store.getAppointments();
        int cancelled = 0;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getStatus() == AppointmentStatus.CANCELADA) {
                cancelled = cancelled + 1;
            }
        }
        dto.setTotalAppointments(all.size());
        dto.setCancelledAppointments(cancelled);
        dto.setCancellationRate(getCancellationRate());
        dto.setAdditionalServicesIncome(getMonthlyAdditionalServicesIncome(year, month));
        dto.setDoctorOccupancy(getDoctorOccupancyReport());
        dto.setMostRequestedServices(getMostRequestedServices());
        return dto;
    }
}
