package com.saludvital.controller;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.InvoiceDAO;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.dao.PatientDAO;
import com.saludvital.dao.ReportDAO;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.model.AdditionalService;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.Doctor;
import com.saludvital.model.Invoice;
import com.saludvital.model.Medication;
import com.saludvital.model.Patient;
import com.saludvital.model.PaymentRecord;
import com.saludvital.model.PrescriptionItem;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.table.DefaultTableModel;

// Controlador MVC para generación de los 8 reportes gerenciales
public class ReportsController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);
    private static final DecimalFormat PCT_FMT = new DecimalFormat("0.0");

    private final ReportsPanel view;
    private final CatalogDAO catalogDAO;
    private final ServiceDAO serviceDAO;
    private final MedicationDAO medicationDAO;
    private final DoctorDAO doctorDAO;
    private final PatientDAO patientDAO;
    private final AppointmentDAO appointmentDAO;
    private final InvoiceDAO invoiceDAO;
    private final ReportDAO reportDAO;

    public ReportsController(ReportsPanel view, CatalogDAO catalogDAO, ServiceDAO serviceDAO,
                             MedicationDAO medicationDAO, DoctorDAO doctorDAO,
                             PatientDAO patientDAO, AppointmentDAO appointmentDAO,
                             InvoiceDAO invoiceDAO, ReportDAO reportDAO) {
        this.view = view;
        this.catalogDAO = catalogDAO;
        this.serviceDAO = serviceDAO;
        this.medicationDAO = medicationDAO;
        this.doctorDAO = doctorDAO;
        this.patientDAO = patientDAO;
        this.appointmentDAO = appointmentDAO;
        this.invoiceDAO = invoiceDAO;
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
        } else if (ReportsPanel.REPORT_DEBTS.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_DEBTS);
            generateDebtsReport();
        } else if (ReportsPanel.REPORT_REVENUE.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_REVENUE);
            generateRevenueReport();
        } else if (ReportsPanel.REPORT_SPECIALTY_DEMAND.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_SPECIALTY_DEMAND);
            generateSpecialtyDemandReport();
        } else if (ReportsPanel.REPORT_MEDICATIONS.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_MEDICATIONS);
            generateMedicationsReport();
        }
    }

    private void updateFilterStatesForReportType() {
        String selected = (String) view.getReportTypeCombo().getSelectedItem();
        view.getWarningLabel().setText(" ");

        boolean needsPatientDoc = ReportsPanel.REPORT_PATIENT_APPT.equals(selected);
        boolean needsMonthYear = ReportsPanel.REPORT_MONTHLY_INCOME.equals(selected)
                || ReportsPanel.REPORT_REVENUE.equals(selected)
                || ReportsPanel.REPORT_MEDICATIONS.equals(selected);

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
        } else if (ReportsPanel.REPORT_DEBTS.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_DEBTS);
        } else if (ReportsPanel.REPORT_REVENUE.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_REVENUE);
        } else if (ReportsPanel.REPORT_SPECIALTY_DEMAND.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_SPECIALTY_DEMAND);
        } else if (ReportsPanel.REPORT_MEDICATIONS.equals(selected)) {
            view.showReportCard(ReportsPanel.CARD_MEDICATIONS);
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

        // El porcentaje de ocupación lo calcula el DAO (nombre del médico -> porcentaje)
        Map<String, Double> occupancyByDoctor = reportDAO.getDoctorOccupancyReport();
        List<Doctor> doctors = doctorDAO.findAll();
        double sumOccupancy = 0.0;

        for (Map.Entry<String, Double> entry : occupancyByDoctor.entrySet()) {
            String doctorName = entry.getKey();
            double pct = entry.getValue().doubleValue();

            // La especialidad se toma del catálogo de médicos
            String specialty = "-";
            for (int i = 0; i < doctors.size(); i++) {
                Doctor doc = doctors.get(i);
                if (doctorName.equals(doc.getName()) && doc.getSpecialtyName() != null) {
                    specialty = doc.getSpecialtyName();
                    break;
                }
            }

            sumOccupancy = sumOccupancy + pct;
            occModel.addRow(new Object[]{
                doctorName,
                specialty,
                PCT_FMT.format(pct) + "%"
            });
        }

        double avgOccupancy = 0.0;
        if (!occupancyByDoctor.isEmpty()) {
            avgOccupancy = sumOccupancy / occupancyByDoctor.size();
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

    // Reporte 5: Cartera y deudas pendientes ordenadas por saldo descendente
    private void generateDebtsReport() {
        DefaultTableModel model = view.getDebtsTableModel();
        model.setRowCount(0);

        List<Invoice> pending = invoiceDAO.findPendingDebts();
        List<Patient> patients = patientDAO.findAll();
        Map<Integer, String> categoryByPatient = new HashMap<Integer, String>();
        for (int i = 0; i < patients.size(); i++) {
            Patient p = patients.get(i);
            if (p.getCategory() != null) {
                categoryByPatient.put(Integer.valueOf(p.getId()), p.getCategory().getDisplayName());
            } else {
                categoryByPatient.put(Integer.valueOf(p.getId()), "Particular");
            }
        }

        // Ordenamiento clásico descendente por saldo pendiente
        List<Invoice> sorted = new ArrayList<Invoice>(pending);
        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = i + 1; j < sorted.size(); j++) {
                BigDecimal balI = safeAmount(sorted.get(i).getPendingBalance());
                BigDecimal balJ = safeAmount(sorted.get(j).getPendingBalance());
                if (balJ.compareTo(balI) > 0) {
                    Invoice temp = sorted.get(i);
                    sorted.set(i, sorted.get(j));
                    sorted.set(j, temp);
                }
            }
        }

        BigDecimal totalDebt = BigDecimal.ZERO;
        Set<Integer> debtorIds = new HashSet<Integer>();
        for (int i = 0; i < sorted.size(); i++) {
            Invoice inv = sorted.get(i);
            BigDecimal balance = safeAmount(inv.getPendingBalance());
            totalDebt = totalDebt.add(balance);
            debtorIds.add(Integer.valueOf(inv.getPatientId()));

            String dateStr = "-";
            if (inv.getIssueDate() != null) {
                dateStr = inv.getIssueDate().toLocalDate().format(DATE_FMT);
            }
            String categoryLabel = "Particular";
            if (categoryByPatient.containsKey(Integer.valueOf(inv.getPatientId()))) {
                categoryLabel = categoryByPatient.get(Integer.valueOf(inv.getPatientId()));
            }
            model.addRow(new Object[]{
                inv.getInvoiceNumber(),
                dateStr,
                inv.getPatientDocument(),
                inv.getPatientName(),
                categoryLabel,
                UiStyleHelper.formatCurrency(inv.getTotalAmount()),
                UiStyleHelper.formatCurrency(inv.getPaidAmount()),
                UiStyleHelper.formatCurrency(balance),
                inv.getStatus().getDisplayName()
            });
        }

        view.getTotalDebtKpiLabel().setText(UiStyleHelper.formatCurrency(totalDebt));
        view.getDebtorsCountKpiLabel().setText(String.valueOf(debtorIds.size()));
        view.getPendingInvoicesKpiLabel().setText(String.valueOf(sorted.size()));

        if (sorted.isEmpty()) {
            view.getWarningLabel().setText("No existen facturas con saldo pendiente actualmente.");
        }
    }

    // Reporte 6: Facturación y recaudos mensuales por método de pago y categoría
    private void generateRevenueReport() {
        DefaultTableModel methodModel = view.getPaymentMethodTableModel();
        DefaultTableModel catModel = view.getCategoryRevenueTableModel();
        methodModel.setRowCount(0);
        catModel.setRowCount(0);

        int month = view.getMonthCombo().getSelectedIndex() + 1;
        Integer yearObj = (Integer) view.getYearCombo().getSelectedItem();
        int year = 2026;
        if (yearObj != null) {
            year = yearObj.intValue();
        }

        List<Invoice> invoices = invoiceDAO.findAll();
        List<Patient> patients = patientDAO.findAll();
        Map<Integer, String> categoryByPatient = new HashMap<Integer, String>();
        for (int i = 0; i < patients.size(); i++) {
            Patient p = patients.get(i);
            if (p.getCategory() != null) {
                categoryByPatient.put(Integer.valueOf(p.getId()), p.getCategory().getDisplayName());
            } else {
                categoryByPatient.put(Integer.valueOf(p.getId()), "Particular");
            }
        }

        BigDecimal monthBilled = BigDecimal.ZERO;
        BigDecimal monthCollected = BigDecimal.ZERO;
        BigDecimal monthPending = BigDecimal.ZERO;

        Map<String, Integer> payCountByMethod = new LinkedHashMap<String, Integer>();
        Map<String, BigDecimal> payTotalByMethod = new LinkedHashMap<String, BigDecimal>();

        Map<String, Integer> invCountByCat = new LinkedHashMap<String, Integer>();
        Map<String, BigDecimal> billedByCat = new LinkedHashMap<String, BigDecimal>();
        Map<String, BigDecimal> paidByCat = new LinkedHashMap<String, BigDecimal>();
        Map<String, BigDecimal> pendingByCat = new LinkedHashMap<String, BigDecimal>();

        for (int i = 0; i < invoices.size(); i++) {
            Invoice inv = invoices.get(i);
            if (inv.getIssueDate() != null
                    && inv.getIssueDate().getYear() == year
                    && inv.getIssueDate().getMonthValue() == month) {
                BigDecimal invTotal = safeAmount(inv.getTotalAmount());
                BigDecimal invPaid = safeAmount(inv.getPaidAmount());
                BigDecimal invPending = safeAmount(inv.getPendingBalance());
                monthBilled = monthBilled.add(invTotal);
                monthPending = monthPending.add(invPending);

                String cat = "Particular";
                if (categoryByPatient.containsKey(Integer.valueOf(inv.getPatientId()))) {
                    cat = categoryByPatient.get(Integer.valueOf(inv.getPatientId()));
                }
                int prevCnt = 0;
                if (invCountByCat.containsKey(cat)) {
                    prevCnt = invCountByCat.get(cat).intValue();
                }
                invCountByCat.put(cat, Integer.valueOf(prevCnt + 1));

                BigDecimal prevBilled = BigDecimal.ZERO;
                if (billedByCat.containsKey(cat)) {
                    prevBilled = billedByCat.get(cat);
                }
                billedByCat.put(cat, prevBilled.add(invTotal));

                BigDecimal prevPaid = BigDecimal.ZERO;
                if (paidByCat.containsKey(cat)) {
                    prevPaid = paidByCat.get(cat);
                }
                paidByCat.put(cat, prevPaid.add(invPaid));

                BigDecimal prevPend = BigDecimal.ZERO;
                if (pendingByCat.containsKey(cat)) {
                    prevPend = pendingByCat.get(cat);
                }
                pendingByCat.put(cat, prevPend.add(invPending));
            }

            List<PaymentRecord> payments = inv.getPayments();
            if (payments != null) {
                for (int j = 0; j < payments.size(); j++) {
                    PaymentRecord pay = payments.get(j);
                    if (pay.getPaymentDate() == null) {
                        continue;
                    }
                    if (pay.getPaymentDate().getYear() != year
                            || pay.getPaymentDate().getMonthValue() != month) {
                        continue;
                    }
                    BigDecimal amt = safeAmount(pay.getAmount());
                    monthCollected = monthCollected.add(amt);

                    String method = "Otro";
                    if (pay.getPaymentMethod() != null && !pay.getPaymentMethod().trim().isEmpty()) {
                        method = pay.getPaymentMethod().trim();
                    }
                    int prevCount = 0;
                    if (payCountByMethod.containsKey(method)) {
                        prevCount = payCountByMethod.get(method).intValue();
                    }
                    payCountByMethod.put(method, Integer.valueOf(prevCount + 1));

                    BigDecimal prevAmt = BigDecimal.ZERO;
                    if (payTotalByMethod.containsKey(method)) {
                        prevAmt = payTotalByMethod.get(method);
                    }
                    payTotalByMethod.put(method, prevAmt.add(amt));
                }
            }
        }

        // Ordenar métodos por total recaudado descendente
        List<String> methods = new ArrayList<String>(payTotalByMethod.keySet());
        for (int i = 0; i < methods.size() - 1; i++) {
            for (int j = i + 1; j < methods.size(); j++) {
                if (payTotalByMethod.get(methods.get(j)).compareTo(payTotalByMethod.get(methods.get(i))) > 0) {
                    String temp = methods.get(i);
                    methods.set(i, methods.get(j));
                    methods.set(j, temp);
                }
            }
        }

        for (int i = 0; i < methods.size(); i++) {
            String method = methods.get(i);
            BigDecimal sum = payTotalByMethod.get(method);
            double pct = 0.0;
            if (monthCollected.compareTo(BigDecimal.ZERO) > 0) {
                pct = (sum.doubleValue() * 100.0) / monthCollected.doubleValue();
            }
            methodModel.addRow(new Object[]{
                method,
                payCountByMethod.get(method),
                UiStyleHelper.formatCurrency(sum),
                PCT_FMT.format(pct) + "%"
            });
        }

        for (Map.Entry<String, Integer> entry : invCountByCat.entrySet()) {
            String cat = entry.getKey();
            catModel.addRow(new Object[]{
                cat,
                entry.getValue(),
                UiStyleHelper.formatCurrency(billedByCat.get(cat)),
                UiStyleHelper.formatCurrency(paidByCat.get(cat)),
                UiStyleHelper.formatCurrency(pendingByCat.get(cat))
            });
        }

        view.getMonthBilledKpiLabel().setText(UiStyleHelper.formatCurrency(monthBilled));
        view.getMonthCollectedKpiLabel().setText(UiStyleHelper.formatCurrency(monthCollected));
        view.getMonthPendingKpiLabel().setText(UiStyleHelper.formatCurrency(monthPending));

        if (invCountByCat.isEmpty() && payCountByMethod.isEmpty()) {
            view.getWarningLabel().setText("No se registraron facturas ni recaudos en el mes seleccionado.");
        }
    }

    // Reporte 7: Demanda por especialidad y productividad por médico
    private void generateSpecialtyDemandReport() {
        DefaultTableModel specModel = view.getSpecialtySummaryTableModel();
        DefaultTableModel docModel = view.getDoctorProductivityTableModel();
        specModel.setRowCount(0);
        docModel.setRowCount(0);

        List<ClinicalSpecialty> specialties = catalogDAO.findAllSpecialties();
        List<Doctor> doctors = doctorDAO.findAll();
        List<Appointment> appointments = appointmentDAO.findAll();

        Map<Integer, Integer> doctorCountBySpec = new HashMap<Integer, Integer>();
        for (int i = 0; i < doctors.size(); i++) {
            int sid = doctors.get(i).getSpecialtyId();
            int prev = 0;
            if (doctorCountBySpec.containsKey(Integer.valueOf(sid))) {
                prev = doctorCountBySpec.get(Integer.valueOf(sid)).intValue();
            }
            doctorCountBySpec.put(Integer.valueOf(sid), Integer.valueOf(prev + 1));
        }

        Map<Integer, Integer> specTotal = new HashMap<Integer, Integer>();
        Map<Integer, Integer> specFinished = new HashMap<Integer, Integer>();
        Map<Integer, Integer> specCancelled = new HashMap<Integer, Integer>();

        Map<Integer, Integer> docTotal = new HashMap<Integer, Integer>();
        Map<Integer, Integer> docFinished = new HashMap<Integer, Integer>();
        Map<Integer, Integer> docActive = new HashMap<Integer, Integer>();

        int globalFinished = 0;
        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);
            Integer specKey = Integer.valueOf(a.getSpecialtyId());
            Integer docKey = Integer.valueOf(a.getDoctorId());

            incrementMap(specTotal, specKey);
            incrementMap(docTotal, docKey);

            if (a.getStatus() == AppointmentStatus.FINALIZADA) {
                incrementMap(specFinished, specKey);
                incrementMap(docFinished, docKey);
                globalFinished = globalFinished + 1;
            } else if (a.getStatus() == AppointmentStatus.CANCELADA) {
                incrementMap(specCancelled, specKey);
            } else {
                incrementMap(docActive, docKey);
            }
        }

        String topSpecialty = "Sin registros";
        int maxSpecAppts = 0;
        for (int i = 0; i < specialties.size(); i++) {
            ClinicalSpecialty s = specialties.get(i);
            Integer key = Integer.valueOf(s.getId());
            int medCount = getMapCount(doctorCountBySpec, key);
            int total = getMapCount(specTotal, key);
            int finished = getMapCount(specFinished, key);
            int cancelled = getMapCount(specCancelled, key);
            double cancelPct = 0.0;
            if (total > 0) {
                cancelPct = (cancelled * 100.0) / total;
            }
            if (total > maxSpecAppts) {
                maxSpecAppts = total;
                topSpecialty = s.getName();
            }
            specModel.addRow(new Object[]{
                s.getName(),
                medCount,
                total,
                finished,
                cancelled,
                PCT_FMT.format(cancelPct) + "%"
            });
        }

        // Ordenar médicos por total de citas descendente
        List<Doctor> sortedDocs = new ArrayList<Doctor>(doctors);
        for (int i = 0; i < sortedDocs.size() - 1; i++) {
            for (int j = i + 1; j < sortedDocs.size(); j++) {
                int totI = getMapCount(docTotal, Integer.valueOf(sortedDocs.get(i).getId()));
                int totJ = getMapCount(docTotal, Integer.valueOf(sortedDocs.get(j).getId()));
                if (totJ > totI) {
                    Doctor temp = sortedDocs.get(i);
                    sortedDocs.set(i, sortedDocs.get(j));
                    sortedDocs.set(j, temp);
                }
            }
        }

        for (int i = 0; i < sortedDocs.size(); i++) {
            Doctor doc = sortedDocs.get(i);
            Integer key = Integer.valueOf(doc.getId());
            String specName = "-";
            if (doc.getSpecialtyName() != null) {
                specName = doc.getSpecialtyName();
            }
            docModel.addRow(new Object[]{
                doc.getName(),
                specName,
                getMapCount(docTotal, key),
                getMapCount(docFinished, key),
                getMapCount(docActive, key)
            });
        }

        view.getTotalApptsKpiLabel().setText(String.valueOf(appointments.size()));
        view.getFinishedApptsKpiLabel().setText(String.valueOf(globalFinished));
        view.getTopSpecialtyKpiLabel().setText(topSpecialty);
    }

    // Reporte 8: Ranking mensual de consumo de medicamentos recetados
    private void generateMedicationsReport() {
        DefaultTableModel model = view.getMedicationsUsageTableModel();
        model.setRowCount(0);

        if (medicationDAO == null) {
            return;
        }

        int month = view.getMonthCombo().getSelectedIndex() + 1;
        Integer yearObj = (Integer) view.getYearCombo().getSelectedItem();
        int year = 2026;
        if (yearObj != null) {
            year = yearObj.intValue();
        }

        List<Appointment> appointments = appointmentDAO.findAll();
        Set<Integer> monthApptIds = new HashSet<Integer>();
        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);
            if (a.getDate() != null
                    && a.getDate().getYear() == year
                    && a.getDate().getMonthValue() == month) {
                monthApptIds.add(Integer.valueOf(a.getId()));
            }
        }

        List<PrescriptionItem> allRx = medicationDAO.findAllPrescriptions();
        Map<String, String> presentationByMed = new LinkedHashMap<String, String>();
        Map<String, String> routeByMed = new LinkedHashMap<String, String>();
        Map<String, Integer> rxCountByMed = new LinkedHashMap<String, Integer>();
        Map<String, Integer> unitsByMed = new LinkedHashMap<String, Integer>();
        Map<String, BigDecimal> valueByMed = new LinkedHashMap<String, BigDecimal>();

        int totalUnits = 0;
        BigDecimal totalValue = BigDecimal.ZERO;

        for (int i = 0; i < allRx.size(); i++) {
            PrescriptionItem item = allRx.get(i);
            if (!monthApptIds.contains(Integer.valueOf(item.getAppointmentId()))) {
                continue;
            }
            Medication med = item.getMedication();
            if (med == null) {
                continue;
            }
            String name = med.toString();
            String pres = "-";
            if (med.getPresentation() != null) {
                pres = med.getPresentation();
            }
            String route = "-";
            if (med.getAdministrationRoute() != null) {
                route = med.getAdministrationRoute();
            }
            presentationByMed.put(name, pres);
            routeByMed.put(name, route);

            int prevRx = 0;
            if (rxCountByMed.containsKey(name)) {
                prevRx = rxCountByMed.get(name).intValue();
            }
            rxCountByMed.put(name, Integer.valueOf(prevRx + 1));

            int prevUnits = 0;
            if (unitsByMed.containsKey(name)) {
                prevUnits = unitsByMed.get(name).intValue();
            }
            unitsByMed.put(name, Integer.valueOf(prevUnits + item.getQuantity()));
            totalUnits = totalUnits + item.getQuantity();

            BigDecimal subtotal = safeAmount(item.getSubtotal());
            BigDecimal prevVal = BigDecimal.ZERO;
            if (valueByMed.containsKey(name)) {
                prevVal = valueByMed.get(name);
            }
            valueByMed.put(name, prevVal.add(subtotal));
            totalValue = totalValue.add(subtotal);
        }

        List<String> medNames = new ArrayList<String>(unitsByMed.keySet());
        for (int i = 0; i < medNames.size() - 1; i++) {
            for (int j = i + 1; j < medNames.size(); j++) {
                if (unitsByMed.get(medNames.get(j)).intValue() > unitsByMed.get(medNames.get(i)).intValue()) {
                    String temp = medNames.get(i);
                    medNames.set(i, medNames.get(j));
                    medNames.set(j, temp);
                }
            }
        }

        for (int i = 0; i < medNames.size(); i++) {
            String name = medNames.get(i);
            model.addRow(new Object[]{
                i + 1,
                name,
                presentationByMed.get(name),
                routeByMed.get(name),
                rxCountByMed.get(name),
                unitsByMed.get(name),
                UiStyleHelper.formatCurrency(valueByMed.get(name))
            });
        }

        view.getTotalUnitsMedsKpiLabel().setText(String.valueOf(totalUnits));
        view.getDistinctMedsKpiLabel().setText(String.valueOf(medNames.size()));
        view.getMedsValueKpiLabel().setText(UiStyleHelper.formatCurrency(totalValue));

        if (medNames.isEmpty()) {
            view.getWarningLabel().setText("No se registraron medicamentos recetados en el mes seleccionado.");
        }
    }

    private void incrementMap(Map<Integer, Integer> map, Integer key) {
        int prev = 0;
        if (map.containsKey(key)) {
            prev = map.get(key).intValue();
        }
        map.put(key, Integer.valueOf(prev + 1));
    }

    private int getMapCount(Map<Integer, Integer> map, Integer key) {
        if (map.containsKey(key)) {
            return map.get(key).intValue();
        }
        return 0;
    }

    private BigDecimal safeAmount(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value;
    }
}
