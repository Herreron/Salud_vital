package com.saludvital.controller;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.PatientDAO;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.Doctor;
import com.saludvital.model.DoctorScheduleSlot;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import com.saludvital.view.components.TableActionListener;
import com.saludvital.view.components.UiStyleHelper;
import com.saludvital.view.dialogs.CalendarDialog;
import com.saludvital.view.dialogs.PatientFormDialog;
import com.saludvital.view.panels.ReceptionPanel;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

// Controlador MVC para el flujo de recepción (citas, reagendamiento, cancelación, llegada y sin cita)
public class ReceptionController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final long MIN_HOURS_ANTICIPATION_MINUTES = 360L;

    private static final String[] SPANISH_DAYS = {
        "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"
    };

    private final ReceptionPanel view;
    private final PatientDAO patientDAO;
    private final CatalogDAO catalogDAO;
    private final DoctorDAO doctorDAO;
    private final AppointmentDAO appointmentDAO;
    private final Runnable onLogout;

    private Patient currentPatient;
    private String lastSearchedDocType;
    private String lastSearchedDocNumber;
    private BillingController billingController;

    private boolean suppressingFilterEvents;

    // Estado carta SCHEDULE
    private List<DoctorScheduleSlot> schedDisplayedSlots;
    private int schedSelectedSlotRow;

    // Estado carta RESCHEDULE_SELECT
    private List<Appointment> reschDisplayedAppointments;
    private int reschSelectedAppointmentRow;
    private Appointment appointmentToReschedule;

    // Estado carta RESCHEDULE_NEW_SLOT
    private List<DoctorScheduleSlot> reschNewDisplayedSlots;
    private int reschNewSelectedSlotRow;

    // Estado carta CANCEL
    private List<Appointment> cancelDisplayedAppointments;
    private int cancelSelectedAppointmentRow;

    // Estado carta ARRIVAL_WALKIN
    private List<Appointment> arrivalTodayAppointments;
    private List<DoctorScheduleSlot> walkInAvailableSlots;

    public ReceptionController(ReceptionPanel view, PatientDAO patientDAO,
                               CatalogDAO catalogDAO, DoctorDAO doctorDAO,
                               AppointmentDAO appointmentDAO, Runnable onLogout) {
        this.view = view;
        this.patientDAO = patientDAO;
        this.catalogDAO = catalogDAO;
        this.doctorDAO = doctorDAO;
        this.appointmentDAO = appointmentDAO;
        this.onLogout = onLogout;

        this.schedDisplayedSlots = new ArrayList<DoctorScheduleSlot>();
        this.schedSelectedSlotRow = -1;
        this.reschDisplayedAppointments = new ArrayList<Appointment>();
        this.reschSelectedAppointmentRow = -1;
        this.reschNewDisplayedSlots = new ArrayList<DoctorScheduleSlot>();
        this.reschNewSelectedSlotRow = -1;
        this.cancelDisplayedAppointments = new ArrayList<Appointment>();
        this.cancelSelectedAppointmentRow = -1;
        this.arrivalTodayAppointments = new ArrayList<Appointment>();
        this.walkInAvailableSlots = new ArrayList<DoctorScheduleSlot>();

        initController();
    }

    private void initController() {
        view.loadSpecialties(catalogDAO.findAllSpecialties());
        configureHeaderTabs();
        configureTableActions();
        bindSearchListeners();
        bindScheduleListeners();
        bindRescheduleSelectListeners();
        bindRescheduleNewSlotListeners();
        bindCancelListeners();
        bindArrivalWalkInListeners();
        view.showModuleTab(ReceptionPanel.TAB_CLINICAL);
        view.showWorkflowCard(ReceptionPanel.CARD_EMPTY);
    }

    public void setBillingController(BillingController billingController) {
        this.billingController = billingController;
    }

    public void refreshPatientBannerFromExternal() {
        refreshPatientBanner();
    }

    public void refreshCatalogs() {
        suppressingFilterEvents = true;
        view.loadSpecialties(catalogDAO.findAllSpecialties());
        view.loadDoctorsIntoCombo(view.getSchedDoctorCombo(), null, false);
        suppressingFilterEvents = false;
    }

    public void syncPatientFromBilling(Patient patient) {
        if (patient == null) {
            currentPatient = null;
            lastSearchedDocType = null;
            lastSearchedDocNumber = null;
            appointmentToReschedule = null;
            view.clearSearchFields();
            resetScheduleState();
            resetRescheduleSelectState();
            resetRescheduleNewState();
            resetCancelState();
            return;
        }
        currentPatient = patient;
        lastSearchedDocType = patient.getDocumentType();
        lastSearchedDocNumber = patient.getDocumentNumber();
        view.loadSearchFieldsForPatient(patient);
        refreshPatientBanner();
        openWorkflowForSelectedReason();
    }

    public void resetSession() {
        currentPatient = null;
        lastSearchedDocType = null;
        lastSearchedDocNumber = null;
        appointmentToReschedule = null;
        view.clearSearchFields();
        resetScheduleState();
        resetRescheduleSelectState();
        resetRescheduleNewState();
        resetCancelState();
        arrivalTodayAppointments.clear();
        walkInAvailableSlots.clear();
        view.getArrivalTodayTableModel().setRowCount(0);
        view.getWalkInTableModel().setRowCount(0);
        view.getArrivalMessageLabel().setText(" ");
        view.getWalkInMessageLabel().setText(" ");
        view.getHistoryTableModel().setRowCount(0);
        view.getHistoryCountLabel().setText("(0 citas)");
        view.getHistoryMessageLabel().setText(" ");
        refreshCatalogs();
        view.showModuleTab(ReceptionPanel.TAB_CLINICAL);
    }

    private void configureHeaderTabs() {
        view.getHeaderPanel().addTab(ReceptionPanel.TAB_CLINICAL, "Registro clínico", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshCatalogs();
                refreshPatientBanner();
                view.showModuleTab(ReceptionPanel.TAB_CLINICAL);
            }
        });
        view.getHeaderPanel().addTab(ReceptionPanel.TAB_BILLING, "$ Facturación", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (billingController != null) {
                    billingController.syncPatient(currentPatient);
                }
                view.showModuleTab(ReceptionPanel.TAB_BILLING);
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

    private void configureTableActions() {
        view.bindActionColumn(view.getSchedTable(), 3, new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleScheduleSlotToggle(row);
            }
        });

        view.bindActionColumn(view.getReschSelectTable(), 3, new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleRescheduleAppointmentToggle(row);
            }
        });

        view.bindActionColumn(view.getReschNewTable(), 3, new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleRescheduleNewSlotToggle(row);
            }
        });

        view.bindActionColumn(view.getCancelTable(), 3, new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleCancelAppointmentToggle(row);
            }
        });

        view.bindActionColumn(view.getArrivalTodayTable(), 4, new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleRegisterArrival(row);
            }
        });

        view.bindActionColumn(view.getWalkInTable(), 4, new TableActionListener() {
            @Override
            public void onAction(int row, int column, Object currentValue) {
                handleAssignUrgencyTurn(row);
            }
        });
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
                currentPatient = null;
                lastSearchedDocType = null;
                lastSearchedDocNumber = null;
                appointmentToReschedule = null;
                view.clearSearchFields();
                resetScheduleState();
                resetRescheduleSelectState();
                resetRescheduleNewState();
                resetCancelState();
                arrivalTodayAppointments.clear();
                walkInAvailableSlots.clear();
                view.getArrivalTodayTableModel().setRowCount(0);
                view.getWalkInTableModel().setRowCount(0);
                view.getArrivalMessageLabel().setText(" ");
                view.getWalkInMessageLabel().setText(" ");
                if (billingController != null) {
                    billingController.clearSession();
                }
            }
        });

        view.addReasonChangeListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && currentPatient != null) {
                    openWorkflowForSelectedReason();
                }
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

    private void bindScheduleListeners() {
        view.getSchedSpecialtyCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents) {
                    handleScheduleSpecialtyChanged();
                }
            }
        });

        view.getSchedDoctorCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents) {
                    invalidateScheduleSelection();
                }
            }
        });

        view.getSchedTimeCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents) {
                    invalidateScheduleSelection();
                }
            }
        });

        view.addTextFieldChangeListener(view.getSchedDateField(), new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!suppressingFilterEvents) {
                    invalidateScheduleSelection();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!suppressingFilterEvents) {
                    invalidateScheduleSelection();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!suppressingFilterEvents) {
                    invalidateScheduleSelection();
                }
            }
        });

        view.getSchedDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pickDateIntoField(view.getSchedDateField(), true);
            }
        });

        view.getSchedValidateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleScheduleValidate();
            }
        });

        view.getSchedConfirmButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleConfirmNewAppointment();
            }
        });
    }

    private void bindRescheduleSelectListeners() {
        view.getReschSelectDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pickDateIntoField(view.getReschSelectDateField(), true);
            }
        });

        view.getReschSelectValidateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadRescheduleCandidates(true);
            }
        });

        view.getReschSelectContinueButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleProceedToNewSlot();
            }
        });
    }

    private void bindRescheduleNewSlotListeners() {
        view.getReschBackButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showWorkflowCard(ReceptionPanel.CARD_RESCHEDULE_SELECT);
                loadRescheduleCandidates(false);
            }
        });

        view.getReschNewDoctorCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents) {
                    invalidateReschNewSelection();
                }
            }
        });

        view.getReschNewTimeCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents) {
                    invalidateReschNewSelection();
                }
            }
        });

        view.addTextFieldChangeListener(view.getReschNewDateField(), new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!suppressingFilterEvents) {
                    invalidateReschNewSelection();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!suppressingFilterEvents) {
                    invalidateReschNewSelection();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!suppressingFilterEvents) {
                    invalidateReschNewSelection();
                }
            }
        });

        view.getReschNewDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pickDateIntoField(view.getReschNewDateField(), true);
            }
        });

        view.getReschNewValidateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRescheduleNewValidate();
            }
        });

        view.getReschNewConfirmButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleConfirmReschedule();
            }
        });
    }

    private void bindCancelListeners() {
        view.getCancelDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pickDateIntoField(view.getCancelDateField(), true);
            }
        });

        view.getCancelValidateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCancelCandidates(true);
            }
        });

        view.getCancelConfirmButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleConfirmCancelAppointment();
            }
        });
    }

    private void bindArrivalWalkInListeners() {
        view.getWalkInSearchButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadUrgencyAvailableSlots();
            }
        });

        view.getWalkInSpecialtyCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents
                        && currentPatient != null
                        && ReceptionPanel.REASON_URGENCY.equals(view.getSelectedReason())) {
                    loadUrgencyAvailableSlots();
                }
            }
        });

        view.getHistoryFilterButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadPatientHistoryAppointments();
            }
        });

        view.getHistorySpecialtyCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents
                        && currentPatient != null
                        && ReceptionPanel.REASON_HISTORY.equals(view.getSelectedReason())) {
                    loadPatientHistoryAppointments();
                }
            }
        });

        view.getHistoryStatusCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingFilterEvents
                        && currentPatient != null
                        && ReceptionPanel.REASON_HISTORY.equals(view.getSelectedReason())) {
                    loadPatientHistoryAppointments();
                }
            }
        });
    }

    // --- Gestión de pacientes ---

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
            view.setNotFoundMessage(docType, docNumber);
            view.showWorkflowCard(ReceptionPanel.CARD_EMPTY);
            return;
        }

        currentPatient = found;
        refreshPatientBanner();
        openWorkflowForSelectedReason();
    }

    private void refreshPatientBanner() {
        if (currentPatient == null) {
            view.showPatientHeader(ReceptionPanel.HEADER_NONE);
            return;
        }
        String extra = buildPatientCategoryExtra(currentPatient);
        view.displayPatient(currentPatient, extra);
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
                owner,
                existing,
                insurers,
                agreements,
                lastSearchedDocType,
                lastSearchedDocNumber
        );
        dialog.setExistingPatients(patientDAO.findAll());
        dialog.setVisible(true);

        if (!dialog.isConfirmed()) {
            return;
        }

        Patient result = dialog.getResultPatient();
        if (existing == null) {
            currentPatient = patientDAO.save(result);
            JOptionPane.showMessageDialog(view,
                    "Paciente registrado correctamente con historia " + currentPatient.getMedicalRecordNumber() + ".",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshPatientBanner();
            openWorkflowForSelectedReason();
        } else {
            patientDAO.update(result);
            currentPatient = result;
            JOptionPane.showMessageDialog(view,
                    "Datos del paciente actualizados correctamente.",
                    "Actualización exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshPatientBanner();
            updateScheduleCostEstimate();
        }
    }

    private void openWorkflowForSelectedReason() {
        String reason = view.getSelectedReason();
        if (reason.equals(ReceptionPanel.REASON_SCHEDULE)) {
            resetScheduleState();
            view.showWorkflowCard(ReceptionPanel.CARD_SCHEDULE);
        } else if (reason.equals(ReceptionPanel.REASON_RESCHEDULE)) {
            resetRescheduleSelectState();
            view.showWorkflowCard(ReceptionPanel.CARD_RESCHEDULE_SELECT);
            loadRescheduleCandidates(false);
        } else if (reason.equals(ReceptionPanel.REASON_CANCEL)) {
            resetCancelState();
            view.showWorkflowCard(ReceptionPanel.CARD_CANCEL);
            loadCancelCandidates(false);
        } else if (reason.equals(ReceptionPanel.REASON_ARRIVAL)) {
            view.showWorkflowCard(ReceptionPanel.CARD_ARRIVAL);
            loadArrivalTodayAppointments();
        } else if (reason.equals(ReceptionPanel.REASON_HISTORY)) {
            view.showWorkflowCard(ReceptionPanel.CARD_HISTORY);
            loadPatientHistoryAppointments();
        } else {
            view.showWorkflowCard(ReceptionPanel.CARD_URGENCY);
            loadUrgencyAvailableSlots();
        }
    }

    // --- Carta HISTORY (historial rápido de citas del paciente) ---

    private void loadPatientHistoryAppointments() {
        DefaultTableModel model = view.getHistoryTableModel();
        model.setRowCount(0);
        view.getHistoryMessageLabel().setText(" ");
        if (currentPatient == null) {
            view.getHistoryCountLabel().setText("(0 citas)");
            return;
        }

        Object specObj = view.getHistorySpecialtyCombo().getSelectedItem();
        Integer filterSpecId = null;
        if (specObj instanceof ClinicalSpecialty) {
            filterSpecId = Integer.valueOf(((ClinicalSpecialty) specObj).getId());
        }
        String statusFilter = (String) view.getHistoryStatusCombo().getSelectedItem();

        List<Appointment> all = appointmentDAO.findByPatient(currentPatient.getId());
        Collections.sort(all, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a1, Appointment a2) {
                if (a1.getDate() != null && a2.getDate() != null) {
                    int dateCmp = a2.getDate().compareTo(a1.getDate());
                    if (dateCmp != 0) {
                        return dateCmp;
                    }
                }
                if (a1.getStartTime() != null && a2.getStartTime() != null) {
                    return a2.getStartTime().compareTo(a1.getStartTime());
                }
                return 0;
            }
        });

        int count = 0;
        for (int i = 0; i < all.size(); i++) {
            Appointment a = all.get(i);
            if (filterSpecId != null && a.getSpecialtyId() != filterSpecId.intValue()) {
                continue;
            }
            if (statusFilter != null && !ReceptionPanel.ALL_OPTION.equals(statusFilter)) {
                if (!a.getStatus().getDisplayName().equalsIgnoreCase(statusFilter)) {
                    continue;
                }
            }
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
                a.getSpecialtyName(),
                a.getConsultationTypeName(),
                a.getDoctorName(),
                a.getStatus().getDisplayName()
            });
            count = count + 1;
        }

        if (count == 1) {
            view.getHistoryCountLabel().setText("(1 cita)");
        } else {
            view.getHistoryCountLabel().setText("(" + count + " citas)");
        }
        if (count == 0) {
            view.getHistoryMessageLabel().setText("No se encontraron citas para los filtros seleccionados.");
        }
    }

    // --- Carta SCHEDULE ---

    private void resetScheduleState() {
        suppressingFilterEvents = true;
        view.getSchedSpecialtyCombo().setSelectedIndex(0);
        view.loadDoctorsIntoCombo(view.getSchedDoctorCombo(), null, false);
        view.getSchedDateField().setText("");
        view.getSchedTimeCombo().setSelectedIndex(0);
        view.getSchedWarningLabel().setText(" ");
        view.getSchedCostLabel().setText(" ");
        schedDisplayedSlots.clear();
        schedSelectedSlotRow = -1;
        view.getSchedTableModel().setRowCount(0);
        view.getSchedCountLabel().setText("(0 Turnos disponibles)");
        view.getSchedSelectedLabel().setText("Turno seleccionado: Ninguno");
        view.getSchedConfirmButton().setEnabled(false);
        suppressingFilterEvents = false;
    }

    private void handleScheduleSpecialtyChanged() {
        invalidateScheduleSelection();
        Object selected = view.getSchedSpecialtyCombo().getSelectedItem();
        if (selected instanceof ClinicalSpecialty) {
            ClinicalSpecialty spec = (ClinicalSpecialty) selected;
            List<Doctor> doctors = doctorDAO.findBySpecialty(spec.getId());
            suppressingFilterEvents = true;
            view.loadDoctorsIntoCombo(view.getSchedDoctorCombo(), doctors, true);
            suppressingFilterEvents = false;
            view.getSchedWarningLabel().setText(" ");
            updateScheduleCostEstimate();
        } else {
            suppressingFilterEvents = true;
            view.loadDoctorsIntoCombo(view.getSchedDoctorCombo(), null, false);
            suppressingFilterEvents = false;
            view.getSchedCostLabel().setText(" ");
        }
    }

    private void invalidateScheduleSelection() {
        schedSelectedSlotRow = -1;
        view.getSchedConfirmButton().setEnabled(false);
        view.getSchedSelectedLabel().setText("Turno seleccionado: Ninguno");
        DefaultTableModel model = view.getSchedTableModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt("Elegir", i, 3);
        }
        view.getSchedTable().clearSelection();
    }

    private void updateScheduleCostEstimate() {
        if (currentPatient == null) {
            view.getSchedCostLabel().setText(" ");
            return;
        }
        Object selected = view.getSchedSpecialtyCombo().getSelectedItem();
        if (!(selected instanceof ClinicalSpecialty)) {
            view.getSchedCostLabel().setText(" ");
            return;
        }
        ClinicalSpecialty specialty = (ClinicalSpecialty) selected;
        ConsultationType type = catalogDAO.findConsultationTypeById(specialty.getDefaultConsultationTypeId());
        String typeName = "Consulta General";
        if (type != null) {
            typeName = type.getName();
        }
        BigDecimal[] costs = calculateCostValues(type, currentPatient);
        view.getSchedCostLabel().setText("Costo estimado (" + typeName + "): "
                + "Base " + UiStyleHelper.formatCurrency(costs[0])
                + "  |  Descuento " + UiStyleHelper.formatCurrency(costs[1])
                + "  |  Total estimado: " + UiStyleHelper.formatCurrency(costs[2]));
    }

    private void handleScheduleValidate() {
        view.getSchedWarningLabel().setText(" ");
        Object selectedSpec = view.getSchedSpecialtyCombo().getSelectedItem();
        if (!(selectedSpec instanceof ClinicalSpecialty)) {
            view.getSchedWarningLabel().setText("Primero selecciona una especialidad.");
            return;
        }

        String dateText = view.getSchedDateField().getText().trim();
        if (dateText.isEmpty()) {
            view.getSchedWarningLabel().setText("Selecciona una fecha para consultar disponibilidad.");
            return;
        }

        LocalDate date = parseDate(dateText);
        if (date == null) {
            view.getSchedWarningLabel().setText("Formato de fecha inválido. Usa dd/MM/yyyy.");
            return;
        }

        if (date.isBefore(LocalDate.now())) {
            view.getSchedWarningLabel().setText("No se pueden agendar citas en fechas pasadas.");
            return;
        }

        ClinicalSpecialty specialty = (ClinicalSpecialty) selectedSpec;
        Doctor selectedDoctor = extractSelectedDoctor(view.getSchedDoctorCombo());
        LocalTime selectedTime = parseComboTime(view.getSchedTimeCombo().getSelectedItem());
        if (date.equals(LocalDate.now()) && selectedTime != null && selectedTime.isBefore(LocalTime.now())) {
            view.getSchedWarningLabel().setText("No se pueden agendar citas en horas que ya pasaron.");
            return;
        }

        schedDisplayedSlots = queryFilteredSlots(specialty.getId(), selectedDoctor, date, selectedTime);
        populateSlotTable(view.getSchedTableModel(), schedDisplayedSlots);
        updateTurnCountLabel(view.getSchedCountLabel(), schedDisplayedSlots.size());
        schedSelectedSlotRow = -1;
        view.getSchedConfirmButton().setEnabled(false);
        view.getSchedSelectedLabel().setText("Turno seleccionado: Ninguno");

        if (schedDisplayedSlots.isEmpty()) {
            view.getSchedWarningLabel().setText("No hay turnos disponibles para los filtros seleccionados.");
        } else if (schedDisplayedSlots.size() == 1) {
            selectScheduleSlotRow(0);
        }
    }

    private void handleScheduleSlotToggle(int row) {
        if (row < 0 || row >= schedDisplayedSlots.size()) {
            return;
        }
        if (schedSelectedSlotRow == row) {
            invalidateScheduleSelection();
        } else {
            selectScheduleSlotRow(row);
        }
    }

    private void selectScheduleSlotRow(int row) {
        schedSelectedSlotRow = row;
        applySingleSelectionToTable(view.getSchedTable(), view.getSchedTableModel(), row, 3);
        DoctorScheduleSlot slot = schedDisplayedSlots.get(row);
        view.getSchedSelectedLabel().setText("Turno seleccionado: "
                + slot.getDate().format(DATE_FMT) + " \u00B7 "
                + slot.getStartTime().format(TIME_FMT) + " \u00B7 "
                + slot.getDoctorName());
        view.getSchedConfirmButton().setEnabled(true);
    }

    private void handleConfirmNewAppointment() {
        if (currentPatient == null || schedSelectedSlotRow < 0 || schedSelectedSlotRow >= schedDisplayedSlots.size()) {
            return;
        }
        DoctorScheduleSlot slot = schedDisplayedSlots.get(schedSelectedSlotRow);
        ClinicalSpecialty specialty = catalogDAO.findSpecialtyById(slot.getSpecialtyId());
        ConsultationType type = catalogDAO.findConsultationTypeById(specialty.getDefaultConsultationTypeId());
        int typeId = 1;
        String typeName = "Consulta General";
        if (type != null) {
            typeId = type.getId();
            typeName = type.getName();
        }
        BigDecimal[] costs = calculateCostValues(type, currentPatient);

        Appointment appointment = new Appointment();
        appointment.setPatientId(currentPatient.getId());
        appointment.setPatientDocument(currentPatient.getDocumentType() + " " + currentPatient.getDocumentNumber());
        appointment.setPatientName(currentPatient.getName());
        appointment.setDoctorId(slot.getDoctorId());
        appointment.setDoctorName(slot.getDoctorName());
        appointment.setSpecialtyId(slot.getSpecialtyId());
        appointment.setSpecialtyName(slot.getSpecialtyName());
        appointment.setConsultationTypeId(typeId);
        appointment.setConsultationTypeName(typeName);
        appointment.setScheduleSlotId(slot.getId());
        appointment.setDate(slot.getDate());
        appointment.setStartTime(slot.getStartTime());
        appointment.setEndTime(slot.getEndTime());
        appointment.setStatus(AppointmentStatus.PROGRAMADA);
        appointment.setWalkIn(false);
        appointment.setBaseCost(costs[0]);
        appointment.setDiscountAmount(costs[1]);
        appointment.setTotalConsultationCost(costs[2]);
        appointment.setNotes("Cita agendada desde recepción");

        try {
            Appointment saved = appointmentDAO.save(appointment);
            doctorDAO.markSlotAvailability(slot.getId(), false);

            JOptionPane.showMessageDialog(view,
                    "Cita confirmada (" + saved.getTurnNumber() + ")\n"
                    + "Paciente: " + saved.getPatientName() + "\n"
                    + "Fecha: " + saved.getDate().format(DATE_FMT) + " " + saved.getStartTime().format(TIME_FMT) + "\n"
                    + "Doctor: " + saved.getDoctorName() + "\n"
                    + "Total estimado: " + UiStyleHelper.formatCurrency(saved.getTotalConsultationCost()),
                    "Cita agendada",
                    JOptionPane.INFORMATION_MESSAGE);

            handleScheduleValidate();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(view,
                    "No se pudo guardar la cita:\n" + ex.getMessage(),
                    "Error al agendar cita",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Carta RESCHEDULE_SELECT ---

    private void resetRescheduleSelectState() {
        view.getReschSelectDateField().setText("");
        view.getReschSelectWarningLabel().setText(" ");
        reschDisplayedAppointments.clear();
        reschSelectedAppointmentRow = -1;
        appointmentToReschedule = null;
        view.getReschSelectTableModel().setRowCount(0);
        view.getReschSelectCountLabel().setText("(0 citas activas)");
        view.getReschSelectSummaryLabel().setText("Cita seleccionada: Ninguna");
        view.getReschSelectContinueButton().setEnabled(false);
    }

    private void loadRescheduleCandidates(boolean validateDateInput) {
        view.getReschSelectWarningLabel().setText(" ");
        reschSelectedAppointmentRow = -1;
        view.getReschSelectContinueButton().setEnabled(false);
        view.getReschSelectSummaryLabel().setText("Cita seleccionada: Ninguna");

        if (currentPatient == null) {
            return;
        }

        LocalDate filterDate = null;
        String dateText = view.getReschSelectDateField().getText().trim();
        if (!dateText.isEmpty()) {
            filterDate = parseDate(dateText);
            if (filterDate == null && validateDateInput) {
                view.getReschSelectWarningLabel().setText("Formato de fecha inválido. Usa dd/MM/yyyy.");
                return;
            }
        }

        reschDisplayedAppointments = filterPatientPendingAppointments(currentPatient.getId(), filterDate);
        populateAppointmentTable(view.getReschSelectTableModel(), reschDisplayedAppointments);
        view.getReschSelectCountLabel().setText("(" + reschDisplayedAppointments.size() + " citas activas)");
        if (reschDisplayedAppointments.isEmpty() && validateDateInput) {
            view.getReschSelectWarningLabel().setText("No se encontraron citas activas para esa fecha.");
        }
    }

    private void handleRescheduleAppointmentToggle(int row) {
        if (row < 0 || row >= reschDisplayedAppointments.size()) {
            return;
        }
        Appointment appt = reschDisplayedAppointments.get(row);
        if (!meetsSixHourRule(appt)) {
            view.getReschSelectWarningLabel().setText(
                    "Esta cita no cumple la regla de 6 horas de anticipación para reagendar.");
            return;
        }
        view.getReschSelectWarningLabel().setText(" ");
        if (reschSelectedAppointmentRow == row) {
            reschSelectedAppointmentRow = -1;
            clearTableSelectionButton(view.getReschSelectTable(), view.getReschSelectTableModel(), 3);
            view.getReschSelectSummaryLabel().setText("Cita seleccionada: Ninguna");
            view.getReschSelectContinueButton().setEnabled(false);
        } else {
            reschSelectedAppointmentRow = row;
            applySingleSelectionToTable(view.getReschSelectTable(), view.getReschSelectTableModel(), row, 3);
            view.getReschSelectSummaryLabel().setText("Cita seleccionada: "
                    + appt.getDate().format(DATE_FMT) + " \u00B7 "
                    + appt.getStartTime().format(TIME_FMT) + " \u00B7 "
                    + appt.getDoctorName());
            view.getReschSelectContinueButton().setEnabled(true);
        }
    }

    private void handleProceedToNewSlot() {
        if (reschSelectedAppointmentRow < 0 || reschSelectedAppointmentRow >= reschDisplayedAppointments.size()) {
            return;
        }
        appointmentToReschedule = reschDisplayedAppointments.get(reschSelectedAppointmentRow);
        resetRescheduleNewState();
        List<Doctor> doctors = doctorDAO.findBySpecialty(appointmentToReschedule.getSpecialtyId());
        suppressingFilterEvents = true;
        view.loadDoctorsIntoCombo(view.getReschNewDoctorCombo(), doctors, true);
        suppressingFilterEvents = false;
        view.getReschCurrentApptLabel().setText("Reagendando cita actual: "
                + appointmentToReschedule.getSpecialtyName() + " \u00B7 "
                + appointmentToReschedule.getDate().format(DATE_FMT) + " "
                + appointmentToReschedule.getStartTime().format(TIME_FMT) + " con "
                + appointmentToReschedule.getDoctorName());
        view.showWorkflowCard(ReceptionPanel.CARD_RESCHEDULE_NEW_SLOT);
    }

    // --- Carta RESCHEDULE_NEW_SLOT ---

    private void resetRescheduleNewState() {
        suppressingFilterEvents = true;
        view.getReschNewDateField().setText("");
        view.getReschNewTimeCombo().setSelectedIndex(0);
        view.getReschNewWarningLabel().setText(" ");
        reschNewDisplayedSlots.clear();
        reschNewSelectedSlotRow = -1;
        view.getReschNewTableModel().setRowCount(0);
        view.getReschNewCountLabel().setText("(0 Turnos disponibles)");
        view.getReschNewSelectedLabel().setText("Turno seleccionado: Ninguno");
        view.getReschNewConfirmButton().setEnabled(false);
        suppressingFilterEvents = false;
    }

    private void invalidateReschNewSelection() {
        reschNewSelectedSlotRow = -1;
        view.getReschNewConfirmButton().setEnabled(false);
        view.getReschNewSelectedLabel().setText("Turno seleccionado: Ninguno");
        DefaultTableModel model = view.getReschNewTableModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt("Elegir", i, 3);
        }
        view.getReschNewTable().clearSelection();
    }

    private void handleRescheduleNewValidate() {
        view.getReschNewWarningLabel().setText(" ");
        if (appointmentToReschedule == null) {
            return;
        }
        String dateText = view.getReschNewDateField().getText().trim();
        if (dateText.isEmpty()) {
            view.getReschNewWarningLabel().setText("Selecciona una fecha para consultar disponibilidad.");
            return;
        }
        LocalDate date = parseDate(dateText);
        if (date == null) {
            view.getReschNewWarningLabel().setText("Formato de fecha inválido. Usa dd/MM/yyyy.");
            return;
        }
        if (date.isBefore(LocalDate.now())) {
            view.getReschNewWarningLabel().setText("No se pueden reagendar citas en fechas pasadas.");
            return;
        }
        if (!date.isAfter(appointmentToReschedule.getDate())) {
            view.getReschNewWarningLabel().setText("La nueva fecha debe ser posterior a la fecha de la cita actual.");
            return;
        }

        Doctor selectedDoctor = extractSelectedDoctor(view.getReschNewDoctorCombo());
        LocalTime selectedTime = parseComboTime(view.getReschNewTimeCombo().getSelectedItem());
        if (date.equals(LocalDate.now()) && selectedTime != null && selectedTime.isBefore(LocalTime.now())) {
            view.getReschNewWarningLabel().setText("No se pueden reagendar citas en horas que ya pasaron.");
            return;
        }
        reschNewDisplayedSlots = queryFilteredSlots(
                appointmentToReschedule.getSpecialtyId(), selectedDoctor, date, selectedTime);
        populateSlotTable(view.getReschNewTableModel(), reschNewDisplayedSlots);
        updateTurnCountLabel(view.getReschNewCountLabel(), reschNewDisplayedSlots.size());
        reschNewSelectedSlotRow = -1;
        view.getReschNewConfirmButton().setEnabled(false);
        view.getReschNewSelectedLabel().setText("Turno seleccionado: Ninguno");

        if (reschNewDisplayedSlots.isEmpty()) {
            view.getReschNewWarningLabel().setText("No hay turnos disponibles para los filtros seleccionados.");
        } else if (reschNewDisplayedSlots.size() == 1) {
            selectReschNewSlotRow(0);
        }
    }

    private void handleRescheduleNewSlotToggle(int row) {
        if (row < 0 || row >= reschNewDisplayedSlots.size()) {
            return;
        }
        if (reschNewSelectedSlotRow == row) {
            invalidateReschNewSelection();
        } else {
            selectReschNewSlotRow(row);
        }
    }

    private void selectReschNewSlotRow(int row) {
        reschNewSelectedSlotRow = row;
        applySingleSelectionToTable(view.getReschNewTable(), view.getReschNewTableModel(), row, 3);
        DoctorScheduleSlot slot = reschNewDisplayedSlots.get(row);
        view.getReschNewSelectedLabel().setText("Turno seleccionado: "
                + slot.getDate().format(DATE_FMT) + " \u00B7 "
                + slot.getStartTime().format(TIME_FMT) + " \u00B7 "
                + slot.getDoctorName());
        view.getReschNewConfirmButton().setEnabled(true);
    }

    private void handleConfirmReschedule() {
        if (appointmentToReschedule == null || reschNewSelectedSlotRow < 0
                || reschNewSelectedSlotRow >= reschNewDisplayedSlots.size()) {
            return;
        }
        DoctorScheduleSlot newSlot = reschNewDisplayedSlots.get(reschNewSelectedSlotRow);
        if (!newSlot.getDate().isAfter(appointmentToReschedule.getDate())
                || newSlot.getDate().isBefore(LocalDate.now())) {
            invalidateReschNewSelection();
            view.getReschNewWarningLabel().setText("La nueva fecha debe ser posterior a la fecha de la cita actual y no puede estar en el pasado.");
            return;
        }
        Integer oldSlotId = appointmentToReschedule.getScheduleSlotId();
        if (oldSlotId != null) {
            doctorDAO.markSlotAvailability(oldSlotId, true);
        }
        appointmentToReschedule.setDoctorId(newSlot.getDoctorId());
        appointmentToReschedule.setDoctorName(newSlot.getDoctorName());
        appointmentToReschedule.setScheduleSlotId(newSlot.getId());
        appointmentToReschedule.setDate(newSlot.getDate());
        appointmentToReschedule.setStartTime(newSlot.getStartTime());
        appointmentToReschedule.setEndTime(newSlot.getEndTime());
        appointmentToReschedule.setNotes("Cita reagendada desde recepción");
        try {
            appointmentDAO.update(appointmentToReschedule);
            doctorDAO.markSlotAvailability(newSlot.getId(), false);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(view,
                    "No se pudo reagendar la cita:\n" + ex.getMessage(),
                    "Error al reagendar cita",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(view,
                "Cita reagendada correctamente.\nNuevo horario: "
                + newSlot.getDate().format(DATE_FMT) + " " + newSlot.getStartTime().format(TIME_FMT)
                + " con " + newSlot.getDoctorName() + ".",
                "Reagendamiento exitoso",
                JOptionPane.INFORMATION_MESSAGE);

        appointmentToReschedule = null;
        view.showWorkflowCard(ReceptionPanel.CARD_RESCHEDULE_SELECT);
        loadRescheduleCandidates(false);
    }

    // --- Carta CANCEL ---

    private void resetCancelState() {
        view.getCancelDateField().setText("");
        view.getCancelWarningLabel().setText(" ");
        cancelDisplayedAppointments.clear();
        cancelSelectedAppointmentRow = -1;
        view.getCancelTableModel().setRowCount(0);
        view.getCancelCountLabel().setText("(0 citas activas)");
        view.getCancelSummaryLabel().setText("Cita seleccionada: Ninguna");
        view.getCancelConfirmButton().setEnabled(false);
    }

    private void loadCancelCandidates(boolean validateDateInput) {
        view.getCancelWarningLabel().setText(" ");
        cancelSelectedAppointmentRow = -1;
        view.getCancelConfirmButton().setEnabled(false);
        view.getCancelSummaryLabel().setText("Cita seleccionada: Ninguna");

        if (currentPatient == null) {
            return;
        }

        LocalDate filterDate = null;
        String dateText = view.getCancelDateField().getText().trim();
        if (!dateText.isEmpty()) {
            filterDate = parseDate(dateText);
            if (filterDate == null && validateDateInput) {
                view.getCancelWarningLabel().setText("Formato de fecha inválido. Usa dd/MM/yyyy.");
                return;
            }
        }

        cancelDisplayedAppointments = filterPatientPendingAppointments(currentPatient.getId(), filterDate);
        populateAppointmentTable(view.getCancelTableModel(), cancelDisplayedAppointments);
        view.getCancelCountLabel().setText("(" + cancelDisplayedAppointments.size() + " citas activas)");
        if (cancelDisplayedAppointments.isEmpty() && validateDateInput) {
            view.getCancelWarningLabel().setText("No se encontraron citas activas para esa fecha.");
        }
    }

    private void handleCancelAppointmentToggle(int row) {
        if (row < 0 || row >= cancelDisplayedAppointments.size()) {
            return;
        }
        Appointment appt = cancelDisplayedAppointments.get(row);
        if (!meetsSixHourRule(appt)) {
            view.getCancelWarningLabel().setText(
                    "Esta cita no cumple la regla de 6 horas de anticipación para cancelar.");
            return;
        }
        view.getCancelWarningLabel().setText(" ");
        if (cancelSelectedAppointmentRow == row) {
            cancelSelectedAppointmentRow = -1;
            clearTableSelectionButton(view.getCancelTable(), view.getCancelTableModel(), 3);
            view.getCancelSummaryLabel().setText("Cita seleccionada: Ninguna");
            view.getCancelConfirmButton().setEnabled(false);
        } else {
            cancelSelectedAppointmentRow = row;
            applySingleSelectionToTable(view.getCancelTable(), view.getCancelTableModel(), row, 3);
            view.getCancelSummaryLabel().setText("Cita seleccionada: "
                    + appt.getDate().format(DATE_FMT) + " \u00B7 "
                    + appt.getStartTime().format(TIME_FMT) + " \u00B7 "
                    + appt.getDoctorName());
            view.getCancelConfirmButton().setEnabled(true);
        }
    }

    private void handleConfirmCancelAppointment() {
        if (cancelSelectedAppointmentRow < 0 || cancelSelectedAppointmentRow >= cancelDisplayedAppointments.size()) {
            return;
        }
        Appointment appt = cancelDisplayedAppointments.get(cancelSelectedAppointmentRow);
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "¿Confirmas cancelar la cita del " + appt.getDate().format(DATE_FMT)
                        + " a las " + appt.getStartTime().format(TIME_FMT)
                        + " con " + appt.getDoctorName() + "?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        appointmentDAO.updateStatus(appt.getId(), AppointmentStatus.CANCELADA);
        if (appt.getScheduleSlotId() != null) {
            doctorDAO.markSlotAvailability(appt.getScheduleSlotId(), true);
        }

        JOptionPane.showMessageDialog(view,
                "La cita fue marcada como CANCELADA y se liberó el horario.",
                "Cita cancelada",
                JOptionPane.INFORMATION_MESSAGE);
        loadCancelCandidates(false);
    }

    // --- Cartas ARRIVAL y URGENCY ---

    private void loadArrivalTodayAppointments() {
        arrivalTodayAppointments.clear();
        DefaultTableModel model = view.getArrivalTodayTableModel();
        model.setRowCount(0);
        view.getArrivalMessageLabel().setText(" ");

        if (currentPatient == null) {
            return;
        }

        LocalDate today = LocalDate.now();
        List<Appointment> all = appointmentDAO.findByPatient(currentPatient.getId());
        for (int i = 0; i < all.size(); i++) {
            Appointment a = all.get(i);
            if (a.getDate() != null && a.getDate().equals(today)
                    && a.getStatus() != AppointmentStatus.CANCELADA) {
                arrivalTodayAppointments.add(a);
            }
        }
        Collections.sort(arrivalTodayAppointments, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a1, Appointment a2) {
                if (a1.getStartTime() == null && a2.getStartTime() == null) {
                    return 0;
                }
                if (a1.getStartTime() == null) {
                    return 1;
                }
                if (a2.getStartTime() == null) {
                    return -1;
                }
                return a1.getStartTime().compareTo(a2.getStartTime());
            }
        });
        for (int i = 0; i < arrivalTodayAppointments.size(); i++) {
            Appointment appointment = arrivalTodayAppointments.get(i);
            String actionLabel = "Registrar llegada";
            if (appointment.getStatus() != AppointmentStatus.PROGRAMADA) {
                actionLabel = "DISABLED:" + appointment.getStatus().getDisplayName();
            }
            model.addRow(new Object[]{
                appointment.getStartTime().format(TIME_FMT),
                appointment.getSpecialtyName(),
                appointment.getDoctorName(),
                appointment.getStatus().getDisplayName(),
                actionLabel
            });
        }
        view.getArrivalCountLabel().setText("(" + arrivalTodayAppointments.size() + " citas hoy)");
        if (arrivalTodayAppointments.isEmpty()) {
            view.getArrivalMessageLabel().setText(
                    "El paciente no tiene citas programadas para hoy. Si requiere atención inmediata, selecciona 'Urgencia'.");
        }
    }

    private void handleRegisterArrival(int row) {
        if (row < 0 || row >= arrivalTodayAppointments.size()) {
            return;
        }
        Appointment appt = arrivalTodayAppointments.get(row);
        if (appt.getStatus() != AppointmentStatus.PROGRAMADA) {
            return;
        }
        appointmentDAO.registerArrival(appt.getId(), LocalDateTime.now());
        loadArrivalTodayAppointments();
        view.getArrivalMessageLabel().setText(
                "Llegada registrada: cita " + appt.getTurnNumber() + " ahora está EN ESPERA.");
    }

    private void loadUrgencyAvailableSlots() {
        walkInAvailableSlots.clear();
        DefaultTableModel model = view.getWalkInTableModel();
        model.setRowCount(0);
        view.getWalkInMessageLabel().setText(" ");

        Object selected = view.getWalkInSpecialtyCombo().getSelectedItem();
        if (!(selected instanceof ClinicalSpecialty)) {
            return;
        }
        ClinicalSpecialty spec = (ClinicalSpecialty) selected;
        LocalTime now = LocalTime.now();
        List<DoctorScheduleSlot> slots = doctorDAO.findAvailableSlotsBySpecialty(spec.getId(), LocalDate.now());
        for (int i = 0; i < slots.size(); i++) {
            DoctorScheduleSlot slot = slots.get(i);
            if (slot.getEndTime() != null && !slot.getEndTime().isAfter(now)) {
                continue;
            }
            walkInAvailableSlots.add(slot);
            model.addRow(new Object[]{
                slot.getDoctorName(),
                slot.getSpecialtyName(),
                slot.getConsultationRoom(),
                slot.getStartTime().format(TIME_FMT),
                "Asignar urgencia"
            });
            if (walkInAvailableSlots.size() >= 10) {
                break;
            }
        }
        if (walkInAvailableSlots.isEmpty()) {
            view.getWalkInMessageLabel().setText("No hay médicos disponibles hoy para atención por urgencia en esta especialidad.");
        }
    }

    private void handleAssignUrgencyTurn(int row) {
        if (currentPatient == null || row < 0 || row >= walkInAvailableSlots.size()) {
            return;
        }
        DoctorScheduleSlot slot = walkInAvailableSlots.get(row);
        ClinicalSpecialty specialty = catalogDAO.findSpecialtyById(slot.getSpecialtyId());
        ConsultationType type = catalogDAO.findConsultationTypeById(specialty.getDefaultConsultationTypeId());
        int typeId = 1;
        String typeName = "Consulta General";
        if (type != null) {
            typeId = type.getId();
            typeName = type.getName();
        }
        BigDecimal[] costs = calculateCostValues(type, currentPatient);

        Appointment urgencyAppt = new Appointment();
        urgencyAppt.setPatientId(currentPatient.getId());
        urgencyAppt.setPatientDocument(currentPatient.getDocumentType() + " " + currentPatient.getDocumentNumber());
        urgencyAppt.setPatientName(currentPatient.getName());
        urgencyAppt.setDoctorId(slot.getDoctorId());
        urgencyAppt.setDoctorName(slot.getDoctorName());
        urgencyAppt.setSpecialtyId(slot.getSpecialtyId());
        urgencyAppt.setSpecialtyName(slot.getSpecialtyName());
        urgencyAppt.setConsultationTypeId(typeId);
        urgencyAppt.setConsultationTypeName(typeName);
        urgencyAppt.setScheduleSlotId(slot.getId());
        urgencyAppt.setDate(slot.getDate());
        urgencyAppt.setStartTime(slot.getStartTime());
        urgencyAppt.setEndTime(slot.getEndTime());
        urgencyAppt.setStatus(AppointmentStatus.EN_ESPERA);
        urgencyAppt.setWalkIn(true);
        urgencyAppt.setArrivalTime(LocalDateTime.now());
        urgencyAppt.setBaseCost(costs[0]);
        urgencyAppt.setDiscountAmount(costs[1]);
        urgencyAppt.setTotalConsultationCost(costs[2]);
        urgencyAppt.setNotes("Atención prioritaria por urgencia");

        try {
            Appointment saved = appointmentDAO.save(urgencyAppt);
            doctorDAO.markSlotAvailability(slot.getId(), false);

            loadUrgencyAvailableSlots();
            view.getWalkInMessageLabel().setText(
                    "Turno de urgencia asignado (" + saved.getTurnNumber() + "): "
                    + saved.getPatientName() + " pasó a EN ESPERA con " + saved.getDoctorName() + ".");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(view,
                    "No se pudo asignar el turno de urgencia:\n" + ex.getMessage(),
                    "Error en urgencia",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Utilidades internas ---

    private void pickDateIntoField(JTextField field, boolean blockPastDates) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        LocalDate initial = parseDate(field.getText().trim());
        LocalDate picked = CalendarDialog.showDialog(owner, initial, blockPastDates);
        if (picked != null) {
            field.setText(picked.format(DATE_FMT));
        }
    }

    private List<DoctorScheduleSlot> queryFilteredSlots(int specialtyId, Doctor doctor,
                                                        LocalDate date, LocalTime time) {
        List<DoctorScheduleSlot> raw;
        if (doctor != null) {
            raw = doctorDAO.findAvailableSlots(doctor.getId(), date);
        } else {
            raw = doctorDAO.findAvailableSlotsBySpecialty(specialtyId, date);
        }
        List<DoctorScheduleSlot> filtered = new ArrayList<DoctorScheduleSlot>();
        boolean isToday = date.equals(LocalDate.now());
        LocalTime now = LocalTime.now();
        for (int i = 0; i < raw.size(); i++) {
            DoctorScheduleSlot slot = raw.get(i);
            if (isToday && slot.getStartTime() != null && slot.getStartTime().isBefore(now)) {
                continue;
            }
            if (time == null || slot.getStartTime().equals(time)) {
                filtered.add(slot);
            }
        }
        Collections.sort(filtered, new Comparator<DoctorScheduleSlot>() {
            @Override
            public int compare(DoctorScheduleSlot s1, DoctorScheduleSlot s2) {
                int dateCmp = s1.getDate().compareTo(s2.getDate());
                if (dateCmp != 0) {
                    return dateCmp;
                }
                return s1.getStartTime().compareTo(s2.getStartTime());
            }
        });
        return filtered;
    }

    private List<Appointment> filterPatientPendingAppointments(int patientId, LocalDate filterDate) {
        List<Appointment> active = appointmentDAO.findActiveByPatient(patientId);
        List<Appointment> result = new ArrayList<Appointment>();
        for (int i = 0; i < active.size(); i++) {
            Appointment a = active.get(i);
            if (filterDate == null || (a.getDate() != null && a.getDate().equals(filterDate))) {
                result.add(a);
            }
        }
        Collections.sort(result, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a1, Appointment a2) {
                int dateCmp = a1.getDate().compareTo(a2.getDate());
                if (dateCmp != 0) {
                    return dateCmp;
                }
                return a1.getStartTime().compareTo(a2.getStartTime());
            }
        });
        return result;
    }

    private void populateSlotTable(DefaultTableModel model, List<DoctorScheduleSlot> slots) {
        model.setRowCount(0);
        for (int i = 0; i < slots.size(); i++) {
            DoctorScheduleSlot slot = slots.get(i);
            model.addRow(new Object[]{
                formatDateDayHtml(slot.getDate()),
                slot.getStartTime().format(TIME_FMT),
                slot.getDoctorName(),
                "Elegir"
            });
        }
    }

    private void populateAppointmentTable(DefaultTableModel model, List<Appointment> appointments) {
        model.setRowCount(0);
        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);
            model.addRow(new Object[]{
                formatDateDayHtml(a.getDate()),
                a.getStartTime().format(TIME_FMT),
                a.getDoctorName(),
                "Elegir"
            });
        }
    }

    private String formatDateDayHtml(LocalDate date) {
        int idx = date.getDayOfWeek().getValue() - 1;
        return "<html><b>" + date.format(DATE_FMT)
                + "</b><br><span style='color:#6B7280;font-size:10px;'>"
                + SPANISH_DAYS[idx] + "</span></html>";
    }

    private void applySingleSelectionToTable(JTable table, DefaultTableModel model,
                                             int selectedRow, int actionColumn) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (i == selectedRow) {
                model.setValueAt("Elegido", i, actionColumn);
            } else {
                model.setValueAt("Elegir", i, actionColumn);
            }
        }
        table.setRowSelectionInterval(selectedRow, selectedRow);
    }

    private void clearTableSelectionButton(JTable table, DefaultTableModel model, int actionColumn) {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt("Elegir", i, actionColumn);
        }
        table.clearSelection();
    }

    private void updateTurnCountLabel(javax.swing.JLabel label, int count) {
        if (count == 1) {
            label.setText("(1 Turno disponible)");
        } else {
            label.setText("(" + count + " Turnos disponibles)");
        }
    }

    private boolean meetsSixHourRule(Appointment appointment) {
        LocalDateTime apptDateTime = LocalDateTime.of(appointment.getDate(), appointment.getStartTime());
        long minutesAhead = Duration.between(LocalDateTime.now(), apptDateTime).toMinutes();
        return minutesAhead >= MIN_HOURS_ANTICIPATION_MINUTES;
    }

    private Doctor extractSelectedDoctor(javax.swing.JComboBox<Object> combo) {
        Object item = combo.getSelectedItem();
        if (item instanceof Doctor) {
            return (Doctor) item;
        }
        return null;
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

    private LocalTime parseComboTime(Object item) {
        if (item == null) {
            return null;
        }
        String text = item.toString().trim();
        if (text.isEmpty() || text.equals(ReceptionPanel.ALL_OPTION)) {
            return null;
        }
        try {
            return LocalTime.parse(text, TIME_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // Retorna arreglo [valorBase, descuento, totalEstimado]
    private BigDecimal[] calculateCostValues(ConsultationType type, Patient patient) {
        BigDecimal base = BigDecimal.ZERO;
        if (type != null && type.getBaseCost() != null) {
            base = type.getBaseCost();
        }

        BigDecimal discount = BigDecimal.ZERO;
        if (patient != null && patient.getCategory() == PatientCategory.CORPORATE_AGREEMENT
                && patient.getAgreementId() != null) {
            InsuranceAgreement ag = catalogDAO.findAgreementById(patient.getAgreementId());
            if (ag != null && ag.getDiscountPercentage() != null) {
                discount = base.multiply(ag.getDiscountPercentage())
                        .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
            }
        } else if (patient != null && patient.getCategory() == PatientCategory.AFFILIATED
                && patient.getInsurerId() != null) {
            Insurer ins = catalogDAO.findInsurerById(patient.getInsurerId());
            if (ins != null && ins.getCopayPercentage() != null) {
                discount = base.multiply(ins.getCopayPercentage())
                        .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
            }
        }

        BigDecimal total = base.subtract(discount);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        return new BigDecimal[]{base, discount, total};
    }
}
