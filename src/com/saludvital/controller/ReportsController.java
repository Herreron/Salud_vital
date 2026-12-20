package com.saludvital.controller;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.dao.ReportDAO;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.dao.mock.MockDataStore;
import com.saludvital.model.AdditionalService;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.Doctor;
import com.saludvital.model.DoctorScheduleSlot;
import com.saludvital.model.Medication;
import com.saludvital.view.components.UiStyleHelper;
import com.saludvital.view.panels.ReportsPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

// Controlador MVC para generación de los 4 reportes gerenciales
public class ReportsController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DecimalFormat PCT_FMT = new DecimalFormat("0.0");

    private final ReportsPanel view;
    private final CatalogDAO catalogDAO;
    private final ServiceDAO serviceDAO;
    private final MedicationDAO medicationDAO;
    private final DoctorDAO doctorDAO;
    private final AppointmentDAO appointmentDAO;
    private final ReportDAO reportDAO;

    public ReportsController(ReportsPanel view, CatalogDAO catalogDAO, ServiceDAO serviceDAO,
                             MedicationDAO medicationDAO, DoctorDAO doctorDAO,
                             AppointmentDAO appointmentDAO, ReportDAO reportDAO) {
        this.view = view;
        this.catalogDAO = catalogDAO;
        this.serviceDAO = serviceDAO;
        this.medicationDAO = medicationDAO;
        this.doctorDAO = doctorDAO;
        this.appointmentDAO = appointmentDAO;
        this.reportDAO = reportDAO;

        initController();
    }

    private void initController() {
        view.getReportTypeCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    updateFilterStatesForReportType();
                }
            }
        });

        view.getGenerateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateSelectedReport();
            }
        });

        view.getPatientDocField().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateSelectedReport();
            }
        });

        updateFilterStatesForReportType();
        generateCatalogReport();
    }

    public void generateSelectedReport() {
        view.getWarningLabel().setText(" ");
        String selected = (String) view.getReportTypeCombo().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (ReportsPanel.REPORT_CATALOG.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_CATALOG);
            generateCatalogReport();
        } else if (ReportsPanel.REPORT_PATIENT_APPT.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_PATIENT_APPT);
            generatePatientAppointmentsReport();
        } else if (ReportsPanel.REPORT_MONTHLY_INCOME.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_MONTHLY_INCOME);
            generateMonthlyIncomeReport();
        } else if (ReportsPanel.REPORT_STATS.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_STATS);
            generateStatsReport();
        }
    }

    private void updateFilterStatesForReportType() {
        String selected = (String) view.getReportTypeCombo().getSelectedItem();
        view.getWarningLabel().setText(" ");

        boolean needsPatientDoc = ReportsPanel.REPORT_PATIENT_APPT.equals(selected);
        boolean needsMonthYear = ReportsPanel.REPORT_MONTHLY_INCOME.equals(selected);

        view.getPatientDocField().setEnabled(needsPatientDoc);
        view.getMonthCombo().setEnabled(needsMonthYear);
        view.getYearCombo().setEnabled(needsMonthYear);

        if (ReportsPanel.REPORT_CATALOG.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_CATALOG);
        } else if (ReportsPanel.REPORT_PATIENT_APPT.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_PATIENT_APPT);
        } else if (ReportsPanel.REPORT_MONTHLY_INCOME.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_MONTHLY_INCOME);
        } else if (ReportsPanel.REPORT_STATS.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_STATS);
        }
    }

    // Reporte 1: Servicios, especialidades y tipos de consulta con sus costos
    private void generateCatalogReport() {
        DefaultTableModel model = view.getCatalogTableModel();
        model.setRowCount(0);
        int count = 0;

        List<ConsultationType> types = catalogDAO.findAllConsultationTypes();
        for (int i = 0; i < types.size(); i++) {
            ConsultationType t = types.get(i);
            model.addRow(new Object[]{
                "Tipo de consulta",
                "TC-" + t.getId(),
                t.getName(),
                t.getDescription(),
                UiStyleHelper.formatCurrency(t.getBaseCost())
            });
            count = count + 1;
        }

        List<ClinicalSpecialty> specialties = catalogDAO.findAllSpecialties();
        for (int i = 0; i < specialties.size(); i++) {
            ClinicalSpecialty s = specialties.get(i);
            ConsultationType defaultType = catalogDAO.findConsultationTypeById(s.getDefaultConsultationTypeId());
            BigDecimal refCost = BigDecimal.ZERO;
            String detail = s.getDescription();
            if (defaultType != null) {
                refCost = defaultType.getBaseCost();
                detail = detail + " (" + defaultType.getName() + ")";
            }
            model.addRow(new Object[]{
                "Especialidad",
                "ESP-" + s.getId(),
                s.getName(),
                detail,
                UiStyleHelper.formatCurrency(refCost)
            });
            count = count + 1;
        }

        List<AdditionalService> services = serviceDAO.findAllServices();
        for (int i = 0; i < services.size(); i++) {
            AdditionalService srv = services.get(i);
            model.addRow(new Object[]{
                "Servicio adicional",
                srv.getCode(),
                srv.getName(),
                srv.getCategory() + " - " + srv.getDescription(),
                UiStyleHelper.formatCurrency(srv.getUnitCost())
            });
            count = count + 1;
        }

        if (medicationDAO != null) {
            List<Medication> medications = medicationDAO.findAll();
            for (int i = 0; i < medications.size(); i++) {
                Medication med = medications.get(i);
                model.addRow(new Object[]{
                    "Medicamento",
                    "MED-" + med.getId(),
                    med.toString(),
                    med.getAdministrationRoute() + " - " + med.getDescription(),
                    UiStyleHelper.formatCurrency(med.getUnitPrice())
                });
                count = count + 1;
            }
        }

        view.getCatalogCountLabel().setText("(" + count + " registros)");
    }

    // Reporte 2: Citas agendadas por un paciente específico
    private void generatePatientAppointmentsReport() {
        DefaultTableModel model = view.getPatientApptTableModel();
        model.setRowCount(0);

        String doc = view.getPatientDocField().getText().trim();
        if (doc.isEmpty()) {
            view.getWarningLabel().setText("Ingresa un número de documento para consultar las citas del paciente.");
            view.getPatientApptCountLabel().setText("(0 citas)");
            return;
        }

        List<Appointment> appointments = reportDAO.getPatientAppointmentsReport(doc);
        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);
            String dateStr = "-";
            if (a.getDate() != null) {
                dateStr = a.getDate().format(DATE_FMT);
            }
            String timeStr = "-";
            if (a.getStartTime() != null) {
                timeStr = a.getStartTime().format(TIME_FMT);
            }
            model.addRow(new Object[]{
                dateStr,
                timeStr,
                a.getConsultationTypeName(),
                a.getDoctorName(),
                a.getSpecialtyName(),
                a.getStatus().getDisplayName()
            });
        }

        int count = appointments.size();
        if (count == 1) {
            view.getPatientApptCountLabel().setText("(1 cita)");
        } else {
            view.getPatientApptCountLabel().setText("(" + count + " citas)");
        }
        if (count == 0) {
            view.getWarningLabel().setText("No se encontraron citas registradas para el documento '" + doc + "'.");
        }
    }

    // Reporte 3: Ingresos mensuales consolidados por servicio adicional
    private void generateMonthlyIncomeReport() {
        DefaultTableModel model = view.getMonthlyIncomeTableModel();
        model.setRowCount(0);

        int month = view.getMonthCombo().getSelectedIndex() + 1;
        Integer yearObj = (Integer) view.getYearCombo().getSelectedItem();
        int year = 2026;
        if (yearObj != null) {
            year = yearObj.intValue();
        }

        List<AppointmentServiceCharge> allCharges = serviceDAO.findAllCharges();
        Map<String, Integer> qtyByService = new LinkedHashMap<String, Integer>();
        Map<String, BigDecimal> unitByService = new LinkedHashMap<String, BigDecimal>();
        Map<String, BigDecimal> totalByService = new LinkedHashMap<String, BigDecimal>();
        Map<String, String> catByService = new LinkedHashMap<String, String>();

        for (int i = 0; i < allCharges.size(); i++) {
            AppointmentServiceCharge c = allCharges.get(i);
            if (c.getChargedAt() == null) {
                continue;
            }
            if (c.getChargedAt().getYear() != year || c.getChargedAt().getMonthValue() != month) {
                continue;
            }

            String name = c.getServiceName();
            int prevQty = 0;
            if (qtyByService.containsKey(name)) {
                prevQty = qtyByService.get(name);
            }
            qtyByService.put(name, prevQty + c.getQuantity());

            BigDecimal prevTotal = BigDecimal.ZERO;
            if (totalByService.containsKey(name)) {
                prevTotal = totalByService.get(name);
            }
            totalByService.put(name, prevTotal.add(c.getSubtotal()));
            unitByService.put(name, c.getUnitCost());

            AdditionalService srv = serviceDAO.findServiceById(c.getServiceId());
            if (srv != null && srv.getCategory() != null) {
                catByService.put(name, srv.getCategory());
            } else {
                catByService.put(name, "General");
            }
        }

        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> entry : qtyByService.entrySet()) {
            String name = entry.getKey();
            int qty = entry.getValue();
            BigDecimal unit = unitByService.get(name);
            BigDecimal total = totalByService.get(name);
            String category = catByService.get(name);
            grandTotal = grandTotal.add(total);

            model.addRow(new Object[]{
                name,
                category,
                qty,
                UiStyleHelper.formatCurrency(unit),
                UiStyleHelper.formatCurrency(total)
            });
        }

        int distinctCount = qtyByService.size();
        if (distinctCount == 1) {
            view.getMonthlyIncomeCountLabel().setText("(1 servicio)");
        } else {
            view.getMonthlyIncomeCountLabel().setText("(" + distinctCount + " servicios)");
        }
        view.getMonthlyIncomeTotalLabel().setText("Total general del mes: " + UiStyleHelper.formatCurrency(grandTotal));

        if (distinctCount == 0) {
            view.getWarningLabel().setText("No se registraron movimientos por servicios adicionales en el mes seleccionado.");
        }
    }

    // Reporte 4: Ocupación médica, demanda de servicios y tasa de cancelaciones
    private void generateStatsReport() {
        DefaultTableModel occModel = view.getOccupancyTableModel();
        occModel.setRowCount(0);

        List<Doctor> doctors = doctorDAO.findAll();
        List<DoctorScheduleSlot> slots = MockDataStore.getInstance().getScheduleSlots();
        double sumOccupancy = 0.0;

        for (int i = 0; i < doctors.size(); i++) {
            Doctor doc = doctors.get(i);
            int totalSlots = 0;
            int occupiedSlots = 0;
            for (int j = 0; j < slots.size(); j++) {
                DoctorScheduleSlot s = slots.get(j);
                if (s.getDoctorId() == doc.getId()) {
                    totalSlots = totalSlots + 1;
                    if (!s.isAvailable()) {
                        occupiedSlots = occupiedSlots + 1;
                    }
                }
            }
            double pct = 0.0;
            if (totalSlots > 0) {
                pct = (occupiedSlots * 100.0) / totalSlots;
            }
            sumOccupancy = sumOccupancy + pct;
            occModel.addRow(new Object[]{
                doc.getName(),
                doc.getSpecialtyName(),
                occupiedSlots,
                totalSlots,
                PCT_FMT.format(pct) + "%"
            });
        }

        double avgOccupancy = 0.0;
        if (!doctors.isEmpty()) {
            avgOccupancy = sumOccupancy / doctors.size();
        }
        view.getAvgOccupancyKpiLabel().setText(PCT_FMT.format(avgOccupancy) + "%");

        // Tasa de cancelación (evitando división por cero)
        List<Appointment> allAppointments = appointmentDAO.findAll();
        int totalAppts = allAppointments.size();
        double cancelRate = 0.0;
        if (totalAppts > 0) {
            cancelRate = reportDAO.getCancellationRate();
        }
        view.getCancellationRateKpiLabel().setText(PCT_FMT.format(cancelRate) + "%");

        // Ranking de servicios más solicitados (ordenamiento clásico descendente)
        List<AppointmentServiceCharge> allCharges = serviceDAO.findAllCharges();
        Map<String, Integer> qtyMap = new LinkedHashMap<String, Integer>();
        Map<String, BigDecimal> incomeMap = new LinkedHashMap<String, BigDecimal>();

        for (int i = 0; i < allCharges.size(); i++) {
            AppointmentServiceCharge c = allCharges.get(i);
            String name = c.getServiceName();
            int prevQty = 0;
            if (qtyMap.containsKey(name)) {
                prevQty = qtyMap.get(name);
            }
            qtyMap.put(name, prevQty + c.getQuantity());

            BigDecimal prevInc = BigDecimal.ZERO;
            if (incomeMap.containsKey(name)) {
                prevInc = incomeMap.get(name);
            }
            incomeMap.put(name, prevInc.add(c.getSubtotal()));
        }

        List<String> names = new ArrayList<String>(qtyMap.keySet());
        for (int i = 0; i < names.size() - 1; i++) {
            for (int j = i + 1; j < names.size(); j++) {
                int qtyI = qtyMap.get(names.get(i));
                int qtyJ = qtyMap.get(names.get(j));
                if (qtyJ > qtyI) {
                    String temp = names.get(i);
                    names.set(i, names.get(j));
                    names.set(j, temp);
                }
            }
        }

        DefaultTableModel rankModel = view.getServiceRankingTableModel();
        rankModel.setRowCount(0);
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            rankModel.addRow(new Object[]{
                i + 1,
                name,
                qtyMap.get(name),
                UiStyleHelper.formatCurrency(incomeMap.get(name))
            });
        }

        if (!names.isEmpty()) {
            view.getTopServiceKpiLabel().setText(names.get(0));
        } else {
            view.getTopServiceKpiLabel().setText("Sin registros");
        }
    }
}
