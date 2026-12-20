package com.saludvital.controller;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.dao.InvoiceDAO;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.dao.PatientDAO;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Invoice;
import com.saludvital.model.InvoiceStatus;
import com.saludvital.model.Medication;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import com.saludvital.model.PaymentRecord;
import com.saludvital.model.PrescriptionItem;
import com.saludvital.model.Insurer;
import com.saludvital.view.components.TableActionListener;
import com.saludvital.view.components.UiStyleHelper;
import com.saludvital.view.dialogs.CalendarDialog;
import com.saludvital.view.dialogs.PatientFormDialog;
import com.saludvital.view.panels.BillingPanel;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

// Controlador MVC para búsqueda de facturas, cobro total/parcial, cambio en efectivo y deudas
public class BillingController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    private final BillingPanel view;
    private final PatientDAO patientDAO;
    private final CatalogDAO catalogDAO;
    private final AppointmentDAO appointmentDAO;
    private final InvoiceDAO invoiceDAO;
    private final ServiceDAO serviceDAO;
    private final MedicationDAO medicationDAO;
    private final Runnable onPatientOrDebtUpdated;
    private Runnable onPatientChanged;
    private String activeCashierName;

    private Patient currentPatient;
    private String lastSearchedDocType;
    private String lastSearchedDocNumber;

    private List<Invoice> displayedInvoices;
    private int selectedInvoiceRow;
    private Invoice activeInvoiceForPayment;
    private String activeSpecialtyName;

    public BillingController(BillingPanel view, PatientDAO patientDAO, CatalogDAO catalogDAO,
                             AppointmentDAO appointmentDAO, InvoiceDAO invoiceDAO,
                             ServiceDAO serviceDAO, MedicationDAO medicationDAO,
                             Runnable onPatientOrDebtUpdated) {
        this.view = view;
        this.patientDAO = patientDAO;
        this.catalogDAO = catalogDAO;
        this.appointmentDAO = appointmentDAO;
        this.invoiceDAO = invoiceDAO;
        this.serviceDAO = serviceDAO;
        this.medicationDAO = medicationDAO;
        this.onPatientOrDebtUpdated = onPatientOrDebtUpdated;
        this.activeCashierName = "Recepción";

        this.displayedInvoices = new ArrayList<Invoice>();
        this.selectedInvoiceRow = -1;
        this.activeInvoiceForPayment = null;
        this.activeSpecialtyName = "";

        initController();
    }

    private void initController() {
        bindSearchListeners();
        bindFilterListeners();
        bindPaymentListeners();
        view.bindInvoiceActionColumn(new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleInvoiceRowToggle(row);
            }
        });
        view.showBillingCard(BillingPanel.CARD_SEARCH_INVOICE);
    }

    public void setActiveCashierName(String activeCashierName) {
        if (activeCashierName != null && !activeCashierName.trim().isEmpty()) {
            this.activeCashierName = activeCashierName.trim();
        } else {
            this.activeCashierName = "Recepción";
        }
    }

    public void setOnPatientChanged(Runnable onPatientChanged) {
        this.onPatientChanged = onPatientChanged;
    }

    public Patient getCurrentPatient() {
        return currentPatient;
    }

    // Permite sincronizar el paciente activo cuando se cambia desde Registro clínico
    public void syncPatient(Patient patient) {
        if (patient == null) {
            clearSession();
            return;
        }
        this.currentPatient = patient;
        this.lastSearchedDocType = patient.getDocumentType();
        this.lastSearchedDocNumber = patient.getDocumentNumber();
        view.loadSearchFieldsForPatient(patient);
        refreshPatientBanner();
        view.showBillingCard(BillingPanel.CARD_SEARCH_INVOICE);
        loadFilteredInvoices(false);
    }

    public void clearSession() {
        this.currentPatient = null;
        this.lastSearchedDocType = null;
        this.lastSearchedDocNumber = null;
        this.activeInvoiceForPayment = null;
        this.displayedInvoices.clear();
        this.selectedInvoiceRow = -1;
        view.clearSearchFields();
    }

    public void resetSession() {
        clearSession();
        this.activeCashierName = "Recepción";
    }

    private void bindSearchListeners() {
        view.addSearchListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearchPatient();
            }
        });

        view.addClearSearchListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearSession();
                notifyPatientChanged();
            }
        });

        view.addUpdatePatientListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleOpenPatientDialog(currentPatient);
            }
        });

        view.addRegisterPatientListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleOpenPatientDialog(null);
            }
        });
    }

    private void bindFilterListeners() {
        view.getStatusFilterCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    loadFilteredInvoices(false);
                }
            }
        });

        view.getFilterDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Window owner = SwingUtilities.getWindowAncestor(view);
                LocalDate initial = parseDate(view.getFilterDateField().getText().trim());
                LocalDate picked = CalendarDialog.showDialog(owner, initial, false);
                if (picked != null) {
                    view.getFilterDateField().setText(picked.format(DATE_FMT));
                }
            }
        });

        view.getValidateFilterButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadFilteredInvoices(true);
            }
        });

        view.getFilterCodeField().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadFilteredInvoices(true);
            }
        });

        view.getChooseInvoiceButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleOpenPayInvoice();
            }
        });
    }

    private void bindPaymentListeners() {
        view.getBackToSearchButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                activeInvoiceForPayment = null;
                view.showBillingCard(BillingPanel.CARD_SEARCH_INVOICE);
                loadFilteredInvoices(false);
            }
        });

        ActionListener recalcListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recalculatePaymentState();
            }
        };
        view.addPaymentMethodListener(recalcListener);
        view.addPaymentModeListener(recalcListener);

        DocumentListener docListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recalculatePaymentState();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recalculatePaymentState();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recalculatePaymentState();
            }
        };
        view.addTextFieldChangeListener(view.getPartialAmountField(), docListener);
        view.addTextFieldChangeListener(view.getCashReceivedField(), docListener);

        view.getMarkDebtButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleMarkPendingDebt();
            }
        });

        view.getPayButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleConfirmPayment();
            }
        });
    }

    // --- Búsqueda y ficha del paciente ---

    private void handleSearchPatient() {
        String docType = view.getSelectedDocumentTypeCode();
        String docNumber = view.getDocumentNumberInput();
        if (docNumber.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Ingresa un número de documento para buscar al paciente.",
                    "Campo requerido",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        lastSearchedDocType = docType;
        lastSearchedDocNumber = docNumber;

        Patient found = patientDAO.findByDocumentTypeAndNumber(docType, docNumber);
        if (found == null) {
            currentPatient = null;
            displayedInvoices.clear();
            selectedInvoiceRow = -1;
            view.getInvoiceTableModel().setRowCount(0);
            view.getInvoiceCountLabel().setText("(0 facturas)");
            view.getSelectedInvoiceLabel().setText("Factura seleccionada: Ninguna");
            view.getChooseInvoiceButton().setEnabled(false);
            view.setNotFoundMessage(docType, docNumber);
            view.showBillingCard(BillingPanel.CARD_SEARCH_INVOICE);
            notifyPatientChanged();
            return;
        }

        currentPatient = found;
        refreshPatientBanner();
        view.showBillingCard(BillingPanel.CARD_SEARCH_INVOICE);
        loadFilteredInvoices(false);
        notifyPatientChanged();
    }

    private void refreshPatientBanner() {
        if (currentPatient == null) {
            view.showPatientHeader(BillingPanel.HEADER_NONE);
            return;
        }
        String extra = buildPatientCategoryExtra(currentPatient);
        BigDecimal debt = invoiceDAO.getTotalDebtByPatient(currentPatient.getId());
        view.displayPatient(currentPatient, extra, debt);
    }

    private String buildPatientCategoryExtra(Patient patient) {
        if (patient.getCategory() == PatientCategory.CORPORATE_AGREEMENT
                && patient.getAgreementId() != null) {
            InsuranceAgreement ag = catalogDAO.findAgreementById(patient.getAgreementId());
            if (ag != null) {
                String pct = ag.getDiscountPercentage().stripTrailingZeros().toPlainString();
                return ag.getCompanyName() + " - " + pct + "% desc.";
            }
        } else if (patient.getCategory() == PatientCategory.AFFILIATED
                && patient.getInsurerName() != null) {
            return patient.getInsurerName();
        }
        return "";
    }

    private void handleOpenPatientDialog(Patient existing) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        List<Insurer> insurers = catalogDAO.findAllInsurers();
        List<InsuranceAgreement> agreements = catalogDAO.findActiveAgreements();

        PatientFormDialog dialog = new PatientFormDialog(
                owner, existing, insurers, agreements, lastSearchedDocType, lastSearchedDocNumber);
        dialog.setExistingPatients(patientDAO.findAll());
        dialog.setVisible(true);

        if (!dialog.isConfirmed()) {
            return;
        }
        Patient result = dialog.getResultPatient();
        if (existing == null) {
            currentPatient = patientDAO.save(result);
            refreshPatientBanner();
            loadFilteredInvoices(false);
        } else {
            patientDAO.update(result);
            currentPatient = result;
            refreshPatientBanner();
        }
        notifyPatientChanged();
        notifyExternalListener();
    }

    // --- Vista SEARCH_INVOICE ---

    private void loadFilteredInvoices(boolean showEmptyWarning) {
        view.getSearchWarningLabel().setText(" ");
        displayedInvoices.clear();
        selectedInvoiceRow = -1;
        view.getChooseInvoiceButton().setEnabled(false);
        view.getSelectedInvoiceLabel().setText("Factura seleccionada: Ninguna");

        String statusFilter = (String) view.getStatusFilterCombo().getSelectedItem();
        if (statusFilter == null) {
            statusFilter = BillingPanel.STATUS_ALL;
        }
        String dateText = view.getFilterDateField().getText().trim();
        LocalDate filterDate = null;
        if (!dateText.isEmpty()) {
            filterDate = parseDate(dateText);
            if (filterDate == null) {
                view.getSearchWarningLabel().setText("Formato de fecha inválido. Usa dd/MM/yyyy.");
                view.getInvoiceTableModel().setRowCount(0);
                view.getInvoiceCountLabel().setText("(0 facturas)");
                return;
            }
        }
        String codeQuery = view.getFilterCodeField().getText().trim().toLowerCase();

        List<Invoice> source;
        if (currentPatient != null) {
            source = invoiceDAO.findByPatient(currentPatient.getId());
        } else if (!codeQuery.isEmpty() || filterDate != null) {
            source = invoiceDAO.findAll();
        } else {
            view.getInvoiceTableModel().setRowCount(0);
            view.getInvoiceCountLabel().setText("(0 facturas)");
            if (showEmptyWarning) {
                view.getSearchWarningLabel().setText("Busca un paciente o escribe un código de factura.");
            }
            return;
        }

        DefaultTableModel model = view.getInvoiceTableModel();
        model.setRowCount(0);

        for (int i = 0; i < source.size(); i++) {
            Invoice inv = source.get(i);
            if (!matchesStatusFilter(inv, statusFilter)) {
                continue;
            }
            if (filterDate != null && !matchesDateFilter(inv, filterDate)) {
                continue;
            }
            Appointment appt = appointmentDAO.findById(inv.getAppointmentId());
            if (!codeQuery.isEmpty() && !matchesCodeFilter(inv, appt, codeQuery)) {
                continue;
            }

            String specialtyName = "Consulta médica";
            if (appt != null && appt.getSpecialtyName() != null) {
                specialtyName = appt.getSpecialtyName();
            }

            String dateStr = "-";
            if (inv.getIssueDate() != null) {
                dateStr = inv.getIssueDate().toLocalDate().format(DATE_FMT);
            }

            String actionLabel = "Elegir";
            if (inv.getStatus() == InvoiceStatus.PAGADA) {
                actionLabel = "DISABLED:Pagada";
            } else if (inv.getStatus() == InvoiceStatus.ANULADA) {
                actionLabel = "DISABLED:Anulada";
            }

            displayedInvoices.add(inv);
            model.addRow(new Object[]{
                dateStr,
                specialtyName,
                inv.getInvoiceNumber(),
                UiStyleHelper.formatCurrency(inv.getPendingBalance()),
                inv.getStatus().getDisplayName(),
                actionLabel
            });
        }

        int count = displayedInvoices.size();
        if (count == 1) {
            view.getInvoiceCountLabel().setText("(1 factura)");
        } else {
            view.getInvoiceCountLabel().setText("(" + count + " facturas)");
        }

        if (count == 0 && showEmptyWarning) {
            view.getSearchWarningLabel().setText("No se encontraron facturas con los filtros seleccionados.");
        }
    }

    private boolean matchesStatusFilter(Invoice inv, String statusFilter) {
        if (BillingPanel.STATUS_ALL.equals(statusFilter)) {
            return true;
        }
        if (BillingPanel.STATUS_ACTIVE.equals(statusFilter)) {
            return inv.getStatus() == InvoiceStatus.PENDIENTE || inv.getStatus() == InvoiceStatus.PARCIAL;
        }
        if (BillingPanel.STATUS_PAID.equals(statusFilter)) {
            return inv.getStatus() == InvoiceStatus.PAGADA;
        }
        if (BillingPanel.STATUS_DEBT.equals(statusFilter)) {
            return inv.getStatus() != InvoiceStatus.ANULADA
                    && inv.getPendingBalance() != null
                    && inv.getPendingBalance().compareTo(BigDecimal.ZERO) > 0;
        }
        return true;
    }

    private boolean matchesDateFilter(Invoice inv, LocalDate filterDate) {
        if (inv.getIssueDate() == null) {
            return false;
        }
        return inv.getIssueDate().toLocalDate().equals(filterDate);
    }

    private boolean matchesCodeFilter(Invoice inv, Appointment appt, String query) {
        if (inv.getInvoiceNumber() != null && inv.getInvoiceNumber().toLowerCase().contains(query)) {
            return true;
        }
        if (appt != null && appt.getTurnNumber() != null
                && appt.getTurnNumber().toLowerCase().contains(query)) {
            return true;
        }
        return String.valueOf(inv.getAppointmentId()).equals(query);
    }

    private void handleInvoiceRowToggle(int row) {
        if (row < 0 || row >= displayedInvoices.size()) {
            return;
        }
        Invoice inv = displayedInvoices.get(row);
        if (inv.getStatus() == InvoiceStatus.PAGADA || inv.getStatus() == InvoiceStatus.ANULADA) {
            return;
        }

        if (selectedInvoiceRow == row) {
            selectedInvoiceRow = -1;
            resetInvoiceTableButtons();
            view.getSelectedInvoiceLabel().setText("Factura seleccionada: Ninguna");
            view.getChooseInvoiceButton().setEnabled(false);
        } else {
            selectedInvoiceRow = row;
            applySingleSelectionOnInvoiceTable(row);
            view.getSelectedInvoiceLabel().setText("Factura seleccionada: #" + inv.getInvoiceNumber()
                    + " \u00B7 Saldo: " + UiStyleHelper.formatCurrency(inv.getPendingBalance()));
            view.getChooseInvoiceButton().setEnabled(true);
        }
    }

    private void resetInvoiceTableButtons() {
        DefaultTableModel model = view.getInvoiceTableModel();
        for (int i = 0; i < displayedInvoices.size(); i++) {
            Invoice inv = displayedInvoices.get(i);
            if (inv.getStatus() == InvoiceStatus.PAGADA) {
                model.setValueAt("DISABLED:Pagada", i, 5);
            } else if (inv.getStatus() == InvoiceStatus.ANULADA) {
                model.setValueAt("DISABLED:Anulada", i, 5);
            } else {
                model.setValueAt("Elegir", i, 5);
            }
        }
        view.getInvoiceTable().clearSelection();
    }

    private void applySingleSelectionOnInvoiceTable(int chosenRow) {
        DefaultTableModel model = view.getInvoiceTableModel();
        JTable table = view.getInvoiceTable();
        for (int i = 0; i < displayedInvoices.size(); i++) {
            Invoice inv = displayedInvoices.get(i);
            if (i == chosenRow) {
                model.setValueAt("\u2713 Elegido", i, 5);
            } else if (inv.getStatus() == InvoiceStatus.PAGADA) {
                model.setValueAt("DISABLED:Pagada", i, 5);
            } else if (inv.getStatus() == InvoiceStatus.ANULADA) {
                model.setValueAt("DISABLED:Anulada", i, 5);
            } else {
                model.setValueAt("Elegir", i, 5);
            }
        }
        table.setRowSelectionInterval(chosenRow, chosenRow);
    }

    // --- Vista PAY_INVOICE ---

    private void handleOpenPayInvoice() {
        if (selectedInvoiceRow < 0 || selectedInvoiceRow >= displayedInvoices.size()) {
            return;
        }
        Invoice inv = displayedInvoices.get(selectedInvoiceRow);
        activeInvoiceForPayment = inv;

        // Si se buscó por código sin paciente cargado, sincronizar paciente de la factura
        if (currentPatient == null) {
            Patient found = patientDAO.findById(inv.getPatientId());
            if (found != null) {
                currentPatient = found;
                view.loadSearchFieldsForPatient(found);
                refreshPatientBanner();
            }
        }

        Appointment appt = appointmentDAO.findById(inv.getAppointmentId());
        activeSpecialtyName = "Consulta médica";
        if (appt != null && appt.getSpecialtyName() != null) {
            activeSpecialtyName = appt.getSpecialtyName();
        }

        List<AppointmentServiceCharge> charges = inv.getItems();
        if (charges == null || charges.isEmpty()) {
            charges = serviceDAO.findChargesByAppointment(inv.getAppointmentId());
        }

        List<PrescriptionItem> prescriptions = inv.getPrescriptionItems();
        if (prescriptions == null || prescriptions.isEmpty()) {
            prescriptions = medicationDAO.findPrescriptionsByAppointment(inv.getAppointmentId());
        }

        // Sincronizar precios vigentes del catálogo de medicamentos y recalcular total si la factura sigue pendiente
        BigDecimal medsSubtotal = BigDecimal.ZERO;
        for (int i = 0; i < prescriptions.size(); i++) {
            PrescriptionItem p = prescriptions.get(i);
            if (p.getMedication() != null && medicationDAO != null) {
                Medication catalogMed = medicationDAO.findById(p.getMedication().getId());
                if (catalogMed != null) {
                    p.setMedication(catalogMed);
                }
            }
            medsSubtotal = medsSubtotal.add(p.getSubtotal());
        }

        if (inv.getStatus() != InvoiceStatus.PAGADA && inv.getStatus() != InvoiceStatus.ANULADA) {
            BigDecimal servicesSubtotal = BigDecimal.ZERO;
            for (int i = 0; i < charges.size(); i++) {
                servicesSubtotal = servicesSubtotal.add(charges.get(i).getSubtotal());
            }
            BigDecimal netConsult = inv.getConsultationCost().subtract(inv.getDiscountAmount());
            if (netConsult.compareTo(BigDecimal.ZERO) < 0) {
                netConsult = BigDecimal.ZERO;
            }
            BigDecimal recalculatedTotal = netConsult.add(servicesSubtotal).add(medsSubtotal);
            inv.setServicesSubtotal(servicesSubtotal);
            inv.setMedicationsSubtotal(medsSubtotal);
            inv.setTotalAmount(recalculatedTotal);
            BigDecimal pending = recalculatedTotal.subtract(inv.getPaidAmount());
            if (pending.compareTo(BigDecimal.ZERO) < 0) {
                pending = BigDecimal.ZERO;
            }
            inv.setPendingBalance(pending);
            inv.setItems(charges);
            inv.setPrescriptionItems(prescriptions);
            invoiceDAO.update(inv);
        }

        view.populatePayDetails(inv, activeSpecialtyName, charges, prescriptions);
        recalculatePaymentState();
        view.showBillingCard(BillingPanel.CARD_PAY_INVOICE);
    }

    private void recalculatePaymentState() {
        if (activeInvoiceForPayment == null) {
            view.getPayButton().setEnabled(false);
            return;
        }

        BigDecimal pending = activeInvoiceForPayment.getPendingBalance();
        boolean isPartial = view.isPartialPaymentSelected();
        boolean isCash = BillingPanel.METHOD_CASH.equals(view.getSelectedPaymentMethod());

        view.getPartialAmountField().setEnabled(isPartial);
        view.getCashReceivedField().setEnabled(isCash);
        view.getPayWarningLabel().setText(" ");

        BigDecimal amountToPay = pending;
        boolean valid = true;

        if (isPartial) {
            String abonaText = view.getPartialAmountField().getText().trim();
            if (abonaText.isEmpty()) {
                view.getRemainingBalanceLabel().setText("Resta: " + UiStyleHelper.formatCurrency(pending));
                view.getPayWarningLabel().setText("Ingresa el monto a abonar para pago parcial.");
                valid = false;
            } else {
                BigDecimal abona = parseMoney(abonaText);
                if (abona == null || abona.compareTo(BigDecimal.ZERO) <= 0) {
                    view.getRemainingBalanceLabel().setText("Resta: -");
                    view.getPayWarningLabel().setText("El abono debe ser un valor numérico mayor a 0.");
                    valid = false;
                } else if (abona.compareTo(pending) > 0) {
                    view.getRemainingBalanceLabel().setText("Resta: -");
                    view.getPayWarningLabel().setText("El abono no puede ser mayor al saldo pendiente ("
                            + UiStyleHelper.formatCurrency(pending) + ").");
                    valid = false;
                } else {
                    amountToPay = abona;
                    BigDecimal resta = pending.subtract(abona);
                    view.getRemainingBalanceLabel().setText("Resta: " + UiStyleHelper.formatCurrency(resta));
                }
            }
        } else {
            view.getRemainingBalanceLabel().setText("Resta: $0");
        }

        if (isCash) {
            String cashText = view.getCashReceivedField().getText().trim();
            if (!valid) {
                view.getChangeLabel().setText("Cambio: -");
            } else if (cashText.isEmpty()) {
                view.getChangeLabel().setText("Cambio: $0");
                view.getPayWarningLabel().setText("Ingresa el efectivo recibido para calcular el cambio.");
                valid = false;
            } else {
                BigDecimal cashReceived = parseMoney(cashText);
                if (cashReceived == null || cashReceived.compareTo(BigDecimal.ZERO) < 0) {
                    view.getChangeLabel().setText("Cambio: -");
                    view.getPayWarningLabel().setText("El efectivo recibido debe ser un valor válido no negativo.");
                    valid = false;
                } else if (cashReceived.compareTo(amountToPay) < 0) {
                    view.getChangeLabel().setText("Cambio: -");
                    view.getPayWarningLabel().setText("El efectivo recibido es menor al monto a pagar ("
                            + UiStyleHelper.formatCurrency(amountToPay) + ").");
                    valid = false;
                } else {
                    BigDecimal change = cashReceived.subtract(amountToPay);
                    view.getChangeLabel().setText("Cambio: " + UiStyleHelper.formatCurrency(change));
                }
            }
        } else {
            view.getChangeLabel().setText("Cambio: N/A");
        }

        view.getPayButton().setEnabled(valid);
    }

    private void handleMarkPendingDebt() {
        if (activeInvoiceForPayment == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "¿Confirmas dejar pendiente la factura #" + activeInvoiceForPayment.getInvoiceNumber()
                        + " con saldo de " + UiStyleHelper.formatCurrency(activeInvoiceForPayment.getPendingBalance())
                        + " como deuda del paciente?",
                "Registrar deuda pendiente",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (activeInvoiceForPayment.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            activeInvoiceForPayment.setStatus(InvoiceStatus.PARCIAL);
        } else {
            activeInvoiceForPayment.setStatus(InvoiceStatus.PENDIENTE);
        }
        invoiceDAO.update(activeInvoiceForPayment);
        refreshPatientBanner();
        notifyExternalListener();

        JOptionPane.showMessageDialog(view,
                "Deuda registrada para " + activeInvoiceForPayment.getPatientName() + ".\n"
                + "Factura: #" + activeInvoiceForPayment.getInvoiceNumber() + "\n"
                + "Saldo pendiente: " + UiStyleHelper.formatCurrency(activeInvoiceForPayment.getPendingBalance()),
                "Deuda registrada",
                JOptionPane.INFORMATION_MESSAGE);

        activeInvoiceForPayment = null;
        view.showBillingCard(BillingPanel.CARD_SEARCH_INVOICE);
        loadFilteredInvoices(false);
    }

    private void handleConfirmPayment() {
        recalculatePaymentState();
        if (activeInvoiceForPayment == null || !view.getPayButton().isEnabled()) {
            return;
        }

        BigDecimal pending = activeInvoiceForPayment.getPendingBalance();
        boolean isPartial = view.isPartialPaymentSelected();
        BigDecimal paymentAmount = pending;
        if (isPartial) {
            paymentAmount = parseMoney(view.getPartialAmountField().getText().trim());
        }

        String method = view.getSelectedPaymentMethod();
        BigDecimal change = BigDecimal.ZERO;
        if (BillingPanel.METHOD_CASH.equals(method)) {
            BigDecimal received = parseMoney(view.getCashReceivedField().getText().trim());
            change = received.subtract(paymentAmount);
        }

        PaymentRecord record = new PaymentRecord();
        record.setPaymentDate(LocalDateTime.now());
        record.setAmount(paymentAmount);
        record.setPaymentMethod(method);
        record.setReference("REC-" + System.currentTimeMillis() % 100000);
        record.setRegisteredBy(activeCashierName);

        PaymentRecord savedPayment = invoiceDAO.registerPayment(activeInvoiceForPayment.getId(), record);
        Invoice updated = invoiceDAO.findById(activeInvoiceForPayment.getId());

        refreshPatientBanner();
        notifyExternalListener();

        String receipt = "COMPROBANTE DE PAGO - SALUDVITAL\n"
                + "----------------------------------------\n"
                + "Factura: #" + updated.getInvoiceNumber() + "\n"
                + "Referencia: " + savedPayment.getReference() + "\n"
                + "Fecha: " + savedPayment.getPaymentDate().format(DATETIME_FMT) + "\n"
                + "Paciente: " + updated.getPatientName() + "\n"
                + "Especialidad: " + activeSpecialtyName + "\n"
                + "Método de pago: " + method + "\n"
                + "Monto pagado: " + UiStyleHelper.formatCurrency(paymentAmount) + "\n";

        if (BillingPanel.METHOD_CASH.equals(method)) {
            receipt = receipt + "Cambio entregado: " + UiStyleHelper.formatCurrency(change) + "\n";
        }
        receipt = receipt
                + "Saldo restante: " + UiStyleHelper.formatCurrency(updated.getPendingBalance()) + "\n"
                + "Estado factura: " + updated.getStatus().getDisplayName();

        JOptionPane.showMessageDialog(view, receipt, "Pago registrado", JOptionPane.INFORMATION_MESSAGE);

        activeInvoiceForPayment = null;
        view.showBillingCard(BillingPanel.CARD_SEARCH_INVOICE);
        loadFilteredInvoices(false);
    }

    private void notifyExternalListener() {
        if (onPatientOrDebtUpdated != null) {
            onPatientOrDebtUpdated.run();
        }
    }

    private void notifyPatientChanged() {
        if (onPatientChanged != null) {
            onPatientChanged.run();
        }
    }

    private BigDecimal parseMoney(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String cleaned = raw.replace("$", "").replace(".", "").replace(",", "").replace(" ", "");
        if (cleaned.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text, DATE_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
