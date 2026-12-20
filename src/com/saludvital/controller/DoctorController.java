package com.saludvital.controller;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.InvoiceDAO;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.dao.PatientDAO;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.model.AdditionalService;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.Doctor;
import com.saludvital.model.Invoice;
import com.saludvital.model.InvoiceStatus;
import com.saludvital.model.Medication;
import com.saludvital.model.Patient;
import com.saludvital.model.PrescriptionItem;
import com.saludvital.view.components.TableActionListener;
import com.saludvital.view.dialogs.AppointmentDetailDialog;
import com.saludvital.view.dialogs.CalendarDialog;
import com.saludvital.view.panels.DoctorPanel;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

// Controlador MVC para la agenda médica, evaluación clínica, servicios y medicamentos recetados
public class DoctorController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private final DoctorPanel view;
    private final DoctorDAO doctorDAO;
    private final PatientDAO patientDAO;
    private final AppointmentDAO appointmentDAO;
    private final ServiceDAO serviceDAO;
    private final MedicationDAO medicationDAO;
    private final InvoiceDAO invoiceDAO;
    private final Runnable onLogout;

    private Doctor activeDoctor;
    private List<Appointment> agendaAppointments;
    private List<Appointment> historyAppointments;
    private Appointment selectedAppointment;
    private List<AppointmentServiceCharge> currentCharges;
    private List<PrescriptionItem> currentPrescriptions;
    private boolean suppressingSelection;

    public DoctorController(DoctorPanel view, DoctorDAO doctorDAO, PatientDAO patientDAO,
                            AppointmentDAO appointmentDAO, ServiceDAO serviceDAO,
                            MedicationDAO medicationDAO, InvoiceDAO invoiceDAO,
                            Runnable onLogout) {
        this.view = view;
        this.doctorDAO = doctorDAO;
        this.patientDAO = patientDAO;
        this.appointmentDAO = appointmentDAO;
        this.serviceDAO = serviceDAO;
        this.medicationDAO = medicationDAO;
        this.invoiceDAO = invoiceDAO;
        this.onLogout = onLogout;

        this.agendaAppointments = new ArrayList<Appointment>();
        this.historyAppointments = new ArrayList<Appointment>();
        this.currentCharges = new ArrayList<AppointmentServiceCharge>();
        this.currentPrescriptions = new ArrayList<PrescriptionItem>();
        this.suppressingSelection = false;

        initController();
    }

    private void initController() {
        view.loadServicesCatalog(serviceDAO.findAllServices());
        view.loadMedicationsCatalog(medicationDAO.findAll());
        configureHeaderTabs();
        bindAgendaListeners();
        bindClinicalListeners();
        bindHistoryListeners();

        Doctor defaultDoctor = doctorDAO.findById(1);
        if (defaultDoctor != null) {
            setActiveDoctor(defaultDoctor);
        }
        view.showDoctorTab(DoctorPanel.TAB_AGENDA);
    }

    public void setActiveDoctor(Doctor doctor) {
        this.activeDoctor = doctor;
        this.selectedAppointment = null;
        if (doctor != null) {
            view.getHeaderPanel().setUserProfile(doctor.getName(), "Médico");
        }
        view.loadServicesCatalog(serviceDAO.findAllServices());
        view.loadMedicationsCatalog(medicationDAO.findAll());
        view.getAgendaDateField().setText(LocalDate.now().format(DATE_FMT));
        view.getAgendaStatusCombo().setSelectedIndex(0);
        view.getHistoryPatientField().setText("");
        view.getHistoryDateField().setText("");
        view.getHistoryStatusCombo().setSelectedItem(DoctorPanel.STATUS_FINISHED);
        view.getHistoryWarningLabel().setText(" ");
        resetRightPanel();
        loadAgendaAppointments();
        loadHistoryAppointments();
    }

    public void resetSession() {
        this.selectedAppointment = null;
        this.suppressingSelection = true;
        view.getAgendaDateField().setText(LocalDate.now().format(DATE_FMT));
        view.getAgendaStatusCombo().setSelectedIndex(0);
        view.getAgendaWarningLabel().setText(" ");
        view.getHistoryPatientField().setText("");
        view.getHistoryDateField().setText("");
        view.getHistoryStatusCombo().setSelectedItem(DoctorPanel.STATUS_FINISHED);
        view.getHistoryWarningLabel().setText(" ");
        view.getAgendaTable().clearSelection();
        this.suppressingSelection = false;
        resetRightPanel();
        view.showDoctorTab(DoctorPanel.TAB_AGENDA);
    }

    private void configureHeaderTabs() {
        view.getHeaderPanel().addTab(DoctorPanel.TAB_AGENDA, "Mi agenda", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showDoctorTab(DoctorPanel.TAB_AGENDA);
            }
        });
        view.getHeaderPanel().addTab(DoctorPanel.TAB_HISTORY, "Historial de atenciones", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showDoctorTab(DoctorPanel.TAB_HISTORY);
            }
        });
        view.addTabChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (DoctorPanel.TAB_HISTORY.equals(view.getActiveTabId())) {
                    loadHistoryAppointments();
                } else if (DoctorPanel.TAB_AGENDA.equals(view.getActiveTabId())) {
                    view.loadServicesCatalog(serviceDAO.findAllServices());
                    view.loadMedicationsCatalog(medicationDAO.findAll());
                    loadAgendaAppointments();
                }
            }
        });
        view.getHeaderPanel().addLogoutListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (onLogout != null) {
                    onLogout.run();
                }
            }
        });
    }

    private void bindAgendaListeners() {
        view.getAgendaDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pickDateIntoField(view.getAgendaDateField());
            }
        });

        view.getAgendaValidateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAgendaAppointments();
            }
        });

        view.getAgendaStatusCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    loadAgendaAppointments();
                }
            }
        });

        view.getAgendaTable().getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (e.getValueIsAdjusting() || suppressingSelection) {
                    return;
                }
                int row = view.getAgendaTable().getSelectedRow();
                if (row >= 0 && row < agendaAppointments.size()) {
                    selectAppointment(agendaAppointments.get(row));
                }
            }
        });
    }

    private void bindClinicalListeners() {
        view.getStartConsultationButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleStartConsultation();
            }
        });

        view.getSaveAndFinishButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSaveAndFinishConsultation();
            }
        });

        view.getAddServiceButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddServiceCharge();
            }
        });

        view.bindRemoveServiceAction(new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleRemoveServiceCharge(row);
            }
        });

        view.getAddMedicationButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddMedicationPrescription();
            }
        });

        view.bindRemoveMedicationAction(new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleRemoveMedicationPrescription(row);
            }
        });
    }

    private void bindHistoryListeners() {
        view.getHistoryDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pickDateIntoField(view.getHistoryDateField());
            }
        });

        view.getHistoryFilterButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadHistoryAppointments();
            }
        });

        view.getHistoryPatientField().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadHistoryAppointments();
            }
        });

        view.getHistoryStatusCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    loadHistoryAppointments();
                }
            }
        });

        view.getHistoryClearButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.getHistoryPatientField().setText("");
                view.getHistoryDateField().setText("");
                view.getHistoryStatusCombo().setSelectedItem(DoctorPanel.STATUS_FINISHED);
                view.getHistoryWarningLabel().setText(" ");
                loadHistoryAppointments();
            }
        });

        view.bindHistoryDetailAction(new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                openHistoryAppointmentDetail(row);
            }
        });

        view.getHistoryTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = view.getHistoryTable().rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        openHistoryAppointmentDetail(row);
                    }
                }
            }
        });
    }

    // --- Lógica de Mi agenda ---

    private void loadAgendaAppointments() {
        view.getAgendaWarningLabel().setText(" ");
        agendaAppointments.clear();
        DefaultTableModel model = view.getAgendaTableModel();
        model.setRowCount(0);

        if (activeDoctor == null) {
            view.getAgendaCountLabel().setText("(0 citas)");
            return;
        }

        LocalDate filterDate = null;
        String dateText = view.getAgendaDateField().getText().trim();
        if (!dateText.isEmpty()) {
            filterDate = parseDate(dateText);
            if (filterDate == null) {
                view.getAgendaWarningLabel().setText("Fecha inválida. Usa formato dd/MM/yyyy.");
                view.getAgendaCountLabel().setText("(0 citas)");
                return;
            }
        }

        String statusFilter = (String) view.getAgendaStatusCombo().getSelectedItem();
        if (statusFilter == null) {
            statusFilter = DoctorPanel.STATUS_ALL;
        }

        List<Appointment> all = appointmentDAO.findAll();
        for (int i = 0; i < all.size(); i++) {
            Appointment a = all.get(i);
            if (a.getDoctorId() != activeDoctor.getId()) {
                continue;
            }
            if (a.getStatus() == AppointmentStatus.CANCELADA
                    || a.getStatus() == AppointmentStatus.FINALIZADA) {
                continue;
            }
            if (filterDate != null && (a.getDate() == null || !a.getDate().equals(filterDate))) {
                continue;
            }
            if (!matchesStatusFilter(a, statusFilter)) {
                continue;
            }
            agendaAppointments.add(a);
        }

        // Ordenar cronológicamente por fecha y hora
        Collections.sort(agendaAppointments, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a1, Appointment a2) {
                if (a1.getDate() != null && a2.getDate() != null) {
                    int dateCmp = a1.getDate().compareTo(a2.getDate());
                    if (dateCmp != 0) {
                        return dateCmp;
                    }
                }
                if (a1.getStartTime() != null && a2.getStartTime() != null) {
                    return a1.getStartTime().compareTo(a2.getStartTime());
                }
                return 0;
            }
        });

        int rowToReselect = -1;
        for (int i = 0; i < agendaAppointments.size(); i++) {
            Appointment a = agendaAppointments.get(i);
            String timeText = "-";
            if (a.getStartTime() != null) {
                timeText = a.getStartTime().format(TIME_FMT);
            }
            model.addRow(new Object[]{
                timeText,
                a.getPatientName(),
                a.getConsultationTypeName(),
                a.getStatus().getDisplayName()
            });
            if (selectedAppointment != null && a.getId() == selectedAppointment.getId()) {
                rowToReselect = i;
            }
        }

        int count = agendaAppointments.size();
        if (count == 1) {
            view.getAgendaCountLabel().setText("(1 cita)");
        } else {
            view.getAgendaCountLabel().setText("(" + count + " citas)");
        }

        if (rowToReselect >= 0) {
            suppressingSelection = true;
            view.getAgendaTable().setRowSelectionInterval(rowToReselect, rowToReselect);
            suppressingSelection = false;
            selectAppointment(agendaAppointments.get(rowToReselect));
        } else {
            selectedAppointment = null;
            resetRightPanel();
        }
    }

    private boolean matchesStatusFilter(Appointment a, String filter) {
        if (DoctorPanel.STATUS_ALL.equals(filter)) {
            return true;
        }
        if (DoctorPanel.STATUS_SCHEDULED.equals(filter)) {
            return a.getStatus() == AppointmentStatus.PROGRAMADA;
        }
        if (DoctorPanel.STATUS_WAITING.equals(filter)) {
            return a.getStatus() == AppointmentStatus.EN_ESPERA;
        }
        if (DoctorPanel.STATUS_IN_PROGRESS.equals(filter)) {
            return a.getStatus() == AppointmentStatus.EN_CURSO;
        }
        if (DoctorPanel.STATUS_FINISHED.equals(filter)) {
            return a.getStatus() == AppointmentStatus.FINALIZADA;
        }
        return true;
    }

    private void resetRightPanel() {
        view.showPatientBanner(null, null);
        view.setStartConsultationEnabled(false);
        view.setClinicalFormEditable(false);
        view.getEvaluationTextArea().setText("");
        view.getClinicalWarningLabel().setText(" ");
        clearMedicationFormFields();
        view.getServiceQuantitySpinner().setValue(Integer.valueOf(1));
        currentCharges.clear();
        currentPrescriptions.clear();
        view.getAuthorizedServicesTableModel().setRowCount(0);
        view.getPrescribedMedsTableModel().setRowCount(0);
        view.setClinicalOrdersSummary(0, 0);
    }

    private void selectAppointment(Appointment appointment) {
        this.selectedAppointment = appointment;
        Patient patient = patientDAO.findById(appointment.getPatientId());
        view.showPatientBanner(patient, appointment);
        view.getClinicalWarningLabel().setText(" ");

        String evalText = "";
        if (appointment.getClinicalEvaluation() != null) {
            evalText = appointment.getClinicalEvaluation();
        }
        view.getEvaluationTextArea().setText(evalText);

        boolean isScheduled = appointment.getStatus() == AppointmentStatus.PROGRAMADA;
        boolean isWaiting = appointment.getStatus() == AppointmentStatus.EN_ESPERA;
        boolean isInProgress = appointment.getStatus() == AppointmentStatus.EN_CURSO;
        boolean isFutureDate = appointment.getDate() != null
                && appointment.getDate().isAfter(LocalDate.now());
        Appointment otherInProgress = findOtherInProgressAppointment(appointment.getId());

        if (otherInProgress != null) {
            view.setStartConsultationEnabled(false);
            view.setClinicalFormEditable(false);
            view.getClinicalWarningLabel().setText("Tienes una consulta en curso ("
                    + otherInProgress.getTurnNumber() + " \u00B7 "
                    + otherInProgress.getPatientName() + "). Finalízala antes de gestionar otra cita.");
        } else if (isFutureDate && (isScheduled || isWaiting)) {
            view.setStartConsultationEnabled(false);
            view.setClinicalFormEditable(false);
            view.getClinicalWarningLabel().setText("Cita programada para una fecha futura ("
                    + appointment.getDate().format(DATE_FMT)
                    + "). Solo podrás iniciarla el día correspondiente.");
        } else if (isScheduled) {
            view.setStartConsultationEnabled(false);
            view.setClinicalFormEditable(false);
            view.getClinicalWarningLabel().setText(
                    "El paciente aún no ha registrado su llegada en recepción.");
        } else if (isWaiting) {
            view.setStartConsultationEnabled(true);
            view.setClinicalFormEditable(false);
            view.getClinicalWarningLabel().setText(
                    "Paciente en espera. Pulsa 'Iniciar consulta' para habilitar la evaluación y órdenes.");
        } else if (isInProgress) {
            view.setStartConsultationEnabled(false);
            view.setClinicalFormEditable(true);
        } else {
            view.setStartConsultationEnabled(false);
            view.setClinicalFormEditable(false);
            view.getClinicalWarningLabel().setText("Atención finalizada (solo lectura).");
        }

        reloadClinicalOrders();
    }

    private Appointment findOtherInProgressAppointment(int excludeAppointmentId) {
        if (activeDoctor == null) {
            return null;
        }
        List<Appointment> all = appointmentDAO.findAll();
        for (int i = 0; i < all.size(); i++) {
            Appointment a = all.get(i);
            if (a.getDoctorId() == activeDoctor.getId()
                    && a.getStatus() == AppointmentStatus.EN_CURSO
                    && a.getId() != excludeAppointmentId) {
                return a;
            }
        }
        return null;
    }

    private void handleStartConsultation() {
        if (selectedAppointment == null) {
            return;
        }
        if (selectedAppointment.getStatus() == AppointmentStatus.PROGRAMADA) {
            String message = "El paciente aún no ha registrado su llegada en recepción.";
            view.getClinicalWarningLabel().setText(message);
            JOptionPane.showMessageDialog(view, message, "Llegada no registrada", JOptionPane.WARNING_MESSAGE);
            view.setStartConsultationEnabled(false);
            return;
        }
        if (selectedAppointment.getStatus() != AppointmentStatus.EN_ESPERA) {
            return;
        }
        if (selectedAppointment.getDate() != null
                && selectedAppointment.getDate().isAfter(LocalDate.now())) {
            String message = "No puedes iniciar una consulta programada para una fecha futura ("
                    + selectedAppointment.getDate().format(DATE_FMT) + ").";
            view.getClinicalWarningLabel().setText(message);
            JOptionPane.showMessageDialog(view, message, "Fecha futura", JOptionPane.WARNING_MESSAGE);
            view.setStartConsultationEnabled(false);
            return;
        }
        Appointment otherInProgress = findOtherInProgressAppointment(selectedAppointment.getId());
        if (otherInProgress != null) {
            String message = "Ya tienes una consulta en curso ("
                    + otherInProgress.getTurnNumber() + " \u00B7 "
                    + otherInProgress.getPatientName()
                    + "). Finalízala antes de iniciar otra cita.";
            view.getClinicalWarningLabel().setText(message);
            JOptionPane.showMessageDialog(view, message, "Consulta en curso", JOptionPane.WARNING_MESSAGE);
            view.setStartConsultationEnabled(false);
            return;
        }
        appointmentDAO.updateStatus(selectedAppointment.getId(), AppointmentStatus.EN_CURSO);
        selectedAppointment.setStatus(AppointmentStatus.EN_CURSO);
        view.getClinicalWarningLabel().setText(" ");
        loadAgendaAppointments();
    }

    private void handleAddServiceCharge() {
        view.getClinicalWarningLabel().setText(" ");
        if (selectedAppointment == null || selectedAppointment.getStatus() != AppointmentStatus.EN_CURSO) {
            view.getClinicalWarningLabel().setText("Inicia la consulta antes de autorizar servicios adicionales.");
            return;
        }

        AdditionalService service = (AdditionalService) view.getServiceCombo().getSelectedItem();
        if (service == null) {
            view.getClinicalWarningLabel().setText("Selecciona un servicio adicional.");
            return;
        }

        Object spinnerVal = view.getServiceQuantitySpinner().getValue();
        int quantity = 1;
        if (spinnerVal instanceof Number) {
            quantity = ((Number) spinnerVal).intValue();
        }
        if (quantity < 1) {
            view.getClinicalWarningLabel().setText("La cantidad debe ser al menos 1.");
            return;
        }

        // Si el servicio ya está agregado en la cita, sumar la cantidad en la fila existente
        AppointmentServiceCharge existingCharge = findExistingServiceCharge(service.getId());
        if (existingCharge != null) {
            int newQuantity = existingCharge.getQuantity() + quantity;
            serviceDAO.removeCharge(existingCharge.getId());
            AppointmentServiceCharge updated = new AppointmentServiceCharge();
            updated.setAppointmentId(selectedAppointment.getId());
            updated.setPatientId(selectedAppointment.getPatientId());
            updated.setServiceId(service.getId());
            updated.setServiceName(service.getName());
            updated.setQuantity(newQuantity);
            updated.setUnitCost(service.getUnitCost());
            updated.setSubtotal(service.getUnitCost().multiply(BigDecimal.valueOf(newQuantity)));
            updated.setChargedAt(LocalDateTime.now());
            updated.setNotes("Autorizado por " + activeDoctor.getName());
            serviceDAO.addCharge(updated);
        } else {
            AppointmentServiceCharge charge = new AppointmentServiceCharge();
            charge.setAppointmentId(selectedAppointment.getId());
            charge.setPatientId(selectedAppointment.getPatientId());
            charge.setServiceId(service.getId());
            charge.setServiceName(service.getName());
            charge.setQuantity(quantity);
            charge.setUnitCost(service.getUnitCost());
            charge.setSubtotal(service.getUnitCost().multiply(BigDecimal.valueOf(quantity)));
            charge.setChargedAt(LocalDateTime.now());
            charge.setNotes("Autorizado por " + activeDoctor.getName());
            serviceDAO.addCharge(charge);
        }

        view.getServiceQuantitySpinner().setValue(Integer.valueOf(1));
        reloadClinicalOrders();
    }

    private AppointmentServiceCharge findExistingServiceCharge(int serviceId) {
        for (int i = 0; i < currentCharges.size(); i++) {
            AppointmentServiceCharge c = currentCharges.get(i);
            if (c.getServiceId() == serviceId) {
                return c;
            }
        }
        return null;
    }

    private void handleRemoveServiceCharge(int row) {
        if (selectedAppointment == null || selectedAppointment.getStatus() != AppointmentStatus.EN_CURSO) {
            return;
        }
        if (row < 0 || row >= currentCharges.size()) {
            return;
        }
        AppointmentServiceCharge charge = currentCharges.get(row);
        serviceDAO.removeCharge(charge.getId());
        reloadClinicalOrders();
    }

    private void handleAddMedicationPrescription() {
        view.getClinicalWarningLabel().setText(" ");
        if (selectedAppointment == null || selectedAppointment.getStatus() != AppointmentStatus.EN_CURSO) {
            view.getClinicalWarningLabel().setText("Inicia la consulta antes de recetar medicamentos.");
            return;
        }

        Medication med = (Medication) view.getMedicationCombo().getSelectedItem();
        if (med == null) {
            view.getClinicalWarningLabel().setText("Selecciona un medicamento.");
            return;
        }

        String dosage = view.getDosageField().getText().trim();
        String frequency = view.getFrequencyField().getText().trim();
        String duration = view.getDurationField().getText().trim();
        String notes = view.getMedicationNotesField().getText().trim();

        if (dosage.isEmpty() || frequency.isEmpty() || duration.isEmpty()) {
            view.getClinicalWarningLabel().setText("Dosis, frecuencia y duración son obligatorios para recetar.");
            return;
        }

        Object spinnerVal = view.getMedicationQuantitySpinner().getValue();
        int quantity = 1;
        if (spinnerVal instanceof Number) {
            quantity = ((Number) spinnerVal).intValue();
        }
        if (quantity < 1) {
            view.getClinicalWarningLabel().setText("La cantidad debe ser al menos 1.");
            return;
        }

        PrescriptionItem item = new PrescriptionItem();
        item.setAppointmentId(selectedAppointment.getId());
        item.setMedication(med);
        item.setQuantity(quantity);
        item.setDosage(dosage);
        item.setFrequency(frequency);
        item.setDuration(duration);
        item.setNotes(notes);

        medicationDAO.savePrescriptionItem(item);
        selectedAppointment.setPrescriptionItems(
                medicationDAO.findPrescriptionsByAppointment(selectedAppointment.getId()));

        clearMedicationFormFields();
        reloadClinicalOrders();
    }

    private void handleRemoveMedicationPrescription(int row) {
        if (selectedAppointment == null || selectedAppointment.getStatus() != AppointmentStatus.EN_CURSO) {
            return;
        }
        if (row < 0 || row >= currentPrescriptions.size()) {
            return;
        }
        PrescriptionItem item = currentPrescriptions.get(row);
        medicationDAO.removePrescriptionItem(item.getId());
        selectedAppointment.setPrescriptionItems(
                medicationDAO.findPrescriptionsByAppointment(selectedAppointment.getId()));
        reloadClinicalOrders();
    }

    private void clearMedicationFormFields() {
        view.getMedicationQuantitySpinner().setValue(Integer.valueOf(1));
        view.getDosageField().setText("");
        view.getFrequencyField().setText("");
        view.getDurationField().setText("");
        view.getMedicationNotesField().setText("");
    }

    private void reloadClinicalOrders() {
        currentCharges.clear();
        currentPrescriptions.clear();

        DefaultTableModel srvModel = view.getAuthorizedServicesTableModel();
        DefaultTableModel medModel = view.getPrescribedMedsTableModel();
        srvModel.setRowCount(0);
        medModel.setRowCount(0);

        if (selectedAppointment == null) {
            view.setClinicalOrdersSummary(0, 0);
            return;
        }

        boolean editable = selectedAppointment.getStatus() == AppointmentStatus.EN_CURSO
                && findOtherInProgressAppointment(selectedAppointment.getId()) == null;

        List<AppointmentServiceCharge> charges = serviceDAO.findChargesByAppointment(selectedAppointment.getId());
        for (int i = 0; i < charges.size(); i++) {
            AppointmentServiceCharge c = charges.get(i);
            currentCharges.add(c);
            String actionLabel = "Quitar";
            if (!editable) {
                actionLabel = "DISABLED:Bloqueado";
            }
            srvModel.addRow(new Object[]{
                c.getServiceName(),
                c.getQuantity(),
                actionLabel
            });
        }

        List<PrescriptionItem> meds = medicationDAO.findPrescriptionsByAppointment(selectedAppointment.getId());
        for (int i = 0; i < meds.size(); i++) {
            PrescriptionItem item = meds.get(i);
            currentPrescriptions.add(item);
            String medLabel = "-";
            if (item.getMedication() != null) {
                medLabel = item.getMedication().toString();
            }
            String notesLabel = "-";
            if (item.getNotes() != null && !item.getNotes().trim().isEmpty()) {
                notesLabel = item.getNotes().trim();
            }
            String actionLabel = "Quitar";
            if (!editable) {
                actionLabel = "DISABLED:Bloqueado";
            }
            medModel.addRow(new Object[]{
                medLabel,
                item.getQuantity(),
                item.getDosage() + " / " + item.getFrequency(),
                item.getDuration(),
                notesLabel,
                actionLabel
            });
        }

        view.setClinicalOrdersSummary(currentCharges.size(), currentPrescriptions.size());
    }

    private void handleSaveAndFinishConsultation() {
        view.getClinicalWarningLabel().setText(" ");
        if (selectedAppointment == null || selectedAppointment.getStatus() != AppointmentStatus.EN_CURSO) {
            view.getClinicalWarningLabel().setText("Solo puedes finalizar una consulta que esté EN CURSO.");
            return;
        }

        String evaluation = view.getEvaluationTextArea().getText().trim();
        if (evaluation.isEmpty()) {
            view.getClinicalWarningLabel().setText("La evaluación médica y diagnóstico no puede quedar vacía.");
            view.getEvaluationTextArea().requestFocusInWindow();
            return;
        }

        selectedAppointment.setClinicalEvaluation(evaluation);
        selectedAppointment.setStatus(AppointmentStatus.FINALIZADA);
        List<PrescriptionItem> prescriptions = medicationDAO.findPrescriptionsByAppointment(selectedAppointment.getId());
        appointmentDAO.savePrescriptionItems(selectedAppointment.getId(), prescriptions);
        appointmentDAO.update(selectedAppointment);

        // Generar o actualizar factura asociada para cobro en recepción (sin mostrar precios al médico)
        syncInvoiceForAppointment(selectedAppointment, prescriptions);

        JOptionPane.showMessageDialog(view,
                "Evaluación clínica guardada y consulta finalizada correctamente.\n"
                + "Paciente: " + selectedAppointment.getPatientName() + "\n"
                + "Servicios autorizados: " + currentCharges.size()
                + "  •  Medicamentos recetados: " + prescriptions.size(),
                "Atención finalizada",
                JOptionPane.INFORMATION_MESSAGE);

        loadAgendaAppointments();
        loadHistoryAppointments();
    }

    private void syncInvoiceForAppointment(Appointment appt, List<PrescriptionItem> prescriptions) {
        List<AppointmentServiceCharge> charges = serviceDAO.findChargesByAppointment(appt.getId());
        BigDecimal servicesSubtotal = BigDecimal.ZERO;
        for (int i = 0; i < charges.size(); i++) {
            servicesSubtotal = servicesSubtotal.add(charges.get(i).getSubtotal());
        }

        BigDecimal medicationsSubtotal = BigDecimal.ZERO;
        for (int i = 0; i < prescriptions.size(); i++) {
            medicationsSubtotal = medicationsSubtotal.add(prescriptions.get(i).getSubtotal());
        }

        BigDecimal base = appt.getBaseCost();
        BigDecimal discount = appt.getDiscountAmount();
        BigDecimal netConsultation = base.subtract(discount);
        if (netConsultation.compareTo(BigDecimal.ZERO) < 0) {
            netConsultation = BigDecimal.ZERO;
        }
        BigDecimal total = netConsultation.add(servicesSubtotal).add(medicationsSubtotal);

        Invoice existing = invoiceDAO.findByAppointment(appt.getId());
        if (existing != null) {
            existing.setConsultationCost(base);
            existing.setDiscountAmount(discount);
            existing.setServicesSubtotal(servicesSubtotal);
            existing.setMedicationsSubtotal(medicationsSubtotal);
            existing.setTotalAmount(total);
            BigDecimal newPending = total.subtract(existing.getPaidAmount());
            if (newPending.compareTo(BigDecimal.ZERO) < 0) {
                newPending = BigDecimal.ZERO;
            }
            existing.setPendingBalance(newPending);
            existing.setItems(new ArrayList<AppointmentServiceCharge>(charges));
            existing.setPrescriptionItems(new ArrayList<PrescriptionItem>(prescriptions));
            invoiceDAO.update(existing);
            return;
        }

        Invoice invoice = new Invoice();
        invoice.setAppointmentId(appt.getId());
        invoice.setPatientId(appt.getPatientId());
        invoice.setPatientDocument(appt.getPatientDocument());
        invoice.setPatientName(appt.getPatientName());
        invoice.setIssueDate(LocalDateTime.now());
        invoice.setConsultationCost(base);
        invoice.setDiscountAmount(discount);
        invoice.setServicesSubtotal(servicesSubtotal);
        invoice.setMedicationsSubtotal(medicationsSubtotal);
        invoice.setTotalAmount(total);
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setPendingBalance(total);
        invoice.setStatus(InvoiceStatus.PENDIENTE);
        invoice.setPaymentMethod("Pendiente");
        invoice.setItems(new ArrayList<AppointmentServiceCharge>(charges));
        invoice.setPrescriptionItems(new ArrayList<PrescriptionItem>(prescriptions));
        invoiceDAO.save(invoice);
    }

    // --- Lógica de Historial de atenciones ---

    private void loadHistoryAppointments() {
        view.getHistoryWarningLabel().setText(" ");
        historyAppointments.clear();
        DefaultTableModel model = view.getHistoryTableModel();
        model.setRowCount(0);

        if (activeDoctor == null) {
            view.getHistoryCountLabel().setText("(0 registros)");
            return;
        }

        String documentQuery = view.getHistoryPatientField().getText().trim().toLowerCase();
        String dateText = view.getHistoryDateField().getText().trim();
        LocalDate filterDate = null;
        if (!dateText.isEmpty()) {
            filterDate = parseDate(dateText);
            if (filterDate == null) {
                view.getHistoryWarningLabel().setText("Fecha inválida. Usa formato dd/MM/yyyy.");
                view.getHistoryCountLabel().setText("(0 registros)");
                return;
            }
        }

        String statusFilter = (String) view.getHistoryStatusCombo().getSelectedItem();
        if (statusFilter == null) {
            statusFilter = DoctorPanel.STATUS_FINISHED;
        }

        List<Appointment> all = appointmentDAO.findAll();
        for (int i = 0; i < all.size(); i++) {
            Appointment a = all.get(i);
            if (a.getDoctorId() != activeDoctor.getId()) {
                continue;
            }
            if (!matchesHistoryStatusFilter(a, statusFilter)) {
                continue;
            }
            if (filterDate != null && (a.getDate() == null || !a.getDate().equals(filterDate))) {
                continue;
            }
            if (!documentQuery.isEmpty()) {
                boolean matchDoc = a.getPatientDocument() != null
                        && a.getPatientDocument().toLowerCase().contains(documentQuery);
                if (!matchDoc) {
                    continue;
                }
            }
            historyAppointments.add(a);
        }

        // Orden descendente cronológico (lo más reciente arriba)
        Collections.sort(historyAppointments, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a1, Appointment a2) {
                if (a1.getDate() != null && a2.getDate() != null) {
                    int dateCmp = a2.getDate().compareTo(a1.getDate());
                    if (dateCmp != 0) {
                        return dateCmp;
                    }
                } else if (a1.getDate() == null && a2.getDate() != null) {
                    return 1;
                } else if (a1.getDate() != null && a2.getDate() == null) {
                    return -1;
                }
                if (a1.getStartTime() != null && a2.getStartTime() != null) {
                    return a2.getStartTime().compareTo(a1.getStartTime());
                }
                return 0;
            }
        });

        for (int i = 0; i < historyAppointments.size(); i++) {
            Appointment a = historyAppointments.get(i);
            String eval = "-";
            if (a.getClinicalEvaluation() != null && !a.getClinicalEvaluation().trim().isEmpty()) {
                eval = a.getClinicalEvaluation();
            }
            String dateStr = "-";
            if (a.getDate() != null) {
                dateStr = a.getDate().format(DATE_FMT);
            }
            String timeStr = "-";
            if (a.getStartTime() != null) {
                timeStr = a.getStartTime().format(TIME_FMT);
            }
            String docStr = "-";
            if (a.getPatientDocument() != null && !a.getPatientDocument().trim().isEmpty()) {
                docStr = a.getPatientDocument().trim();
            }

            model.addRow(new Object[]{
                dateStr,
                timeStr,
                docStr,
                a.getPatientName(),
                a.getConsultationTypeName(),
                eval,
                a.getStatus().getDisplayName(),
                "Ver detalle"
            });
        }

        int count = historyAppointments.size();
        if (count == 1) {
            view.getHistoryCountLabel().setText("(1 registro)");
        } else {
            view.getHistoryCountLabel().setText("(" + count + " registros)");
        }
    }

    private boolean matchesHistoryStatusFilter(Appointment a, String filter) {
        if (DoctorPanel.STATUS_ALL.equals(filter)) {
            return true;
        }
        if (DoctorPanel.STATUS_FINISHED.equals(filter)) {
            return a.getStatus() == AppointmentStatus.FINALIZADA;
        }
        if (DoctorPanel.STATUS_IN_PROGRESS.equals(filter)) {
            return a.getStatus() == AppointmentStatus.EN_CURSO;
        }
        if (DoctorPanel.STATUS_WAITING.equals(filter)) {
            return a.getStatus() == AppointmentStatus.EN_ESPERA;
        }
        if (DoctorPanel.STATUS_SCHEDULED.equals(filter)) {
            return a.getStatus() == AppointmentStatus.PROGRAMADA;
        }
        if (DoctorPanel.STATUS_CANCELLED.equals(filter)) {
            return a.getStatus() == AppointmentStatus.CANCELADA;
        }
        return true;
    }

    private void openHistoryAppointmentDetail(int row) {
        if (row < 0 || row >= historyAppointments.size()) {
            return;
        }
        Appointment appt = historyAppointments.get(row);
        Patient patient = patientDAO.findById(appt.getPatientId());
        List<AppointmentServiceCharge> charges = serviceDAO.findChargesByAppointment(appt.getId());
        List<PrescriptionItem> prescriptions = medicationDAO.findPrescriptionsByAppointment(appt.getId());
        Window owner = SwingUtilities.getWindowAncestor(view);
        AppointmentDetailDialog dialog = new AppointmentDetailDialog(
                owner, appt, patient, charges, prescriptions);
        dialog.setVisible(true);
    }

    private void pickDateIntoField(javax.swing.JTextField field) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        LocalDate initial = parseDate(field.getText().trim());
        LocalDate picked = CalendarDialog.showDialog(owner, initial, false);
        if (picked != null) {
            field.setText(picked.format(DATE_FMT));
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
