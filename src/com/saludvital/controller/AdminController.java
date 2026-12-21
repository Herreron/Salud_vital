package com.saludvital.controller;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.InvoiceDAO;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.dao.PatientDAO;
import com.saludvital.dao.ReportDAO;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.dao.UserDAO;
import com.saludvital.model.AdditionalService;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.Doctor;
import com.saludvital.model.Employee;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import com.saludvital.model.Medication;
import com.saludvital.model.Patient;
import com.saludvital.model.PatientCategory;
import com.saludvital.model.PrescriptionItem;
import com.saludvital.model.UserRole;
import com.saludvital.view.components.UiStyleHelper;
import com.saludvital.view.dialogs.CalendarDialog;
import com.saludvital.view.dialogs.PatientFormDialog;
import com.saludvital.view.panels.AdminPanel;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

// Controlador MVC para administración de catálogos, convenios, EPS, personal, pacientes y reportes
public class AdminController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AdminPanel view;
    private final CatalogDAO catalogDAO;
    private final ServiceDAO serviceDAO;
    private final MedicationDAO medicationDAO;
    private final UserDAO userDAO;
    private final DoctorDAO doctorDAO;
    private final PatientDAO patientDAO;
    private final AppointmentDAO appointmentDAO;
    private final InvoiceDAO invoiceDAO;
    private final ReportDAO reportDAO;
    private final Runnable onLogout;

    private ReportsController reportsController;

    // Estado de Catálogos y Tarifas
    private List<ConsultationType> consultationTypesList;
    private List<ClinicalSpecialty> specialtiesList;
    private List<AdditionalService> servicesList;
    private List<Medication> medicationsList;
    private Integer editingCatalogId;

    // Estado de Convenios y Aseguradoras
    private List<InsuranceAgreement> agreementsList;
    private Integer editingAgreementId;
    private List<Insurer> insurersList;
    private Integer editingInsurerId;

    // Estado de Personal
    private List<Employee> employeesList;
    private Integer editingEmployeeId;

    // Estado de Pacientes
    private List<Patient> patientsList;

    public AdminController(AdminPanel view, CatalogDAO catalogDAO, ServiceDAO serviceDAO,
                           MedicationDAO medicationDAO, UserDAO userDAO, DoctorDAO doctorDAO,
                           PatientDAO patientDAO, AppointmentDAO appointmentDAO,
                           InvoiceDAO invoiceDAO, ReportDAO reportDAO, Runnable onLogout) {
        this.view = view;
        this.catalogDAO = catalogDAO;
        this.serviceDAO = serviceDAO;
        this.medicationDAO = medicationDAO;
        this.userDAO = userDAO;
        this.doctorDAO = doctorDAO;
        this.patientDAO = patientDAO;
        this.appointmentDAO = appointmentDAO;
        this.invoiceDAO = invoiceDAO;
        this.reportDAO = reportDAO;
        this.onLogout = onLogout;

        this.consultationTypesList = new ArrayList<ConsultationType>();
        this.specialtiesList = new ArrayList<ClinicalSpecialty>();
        this.servicesList = new ArrayList<AdditionalService>();
        this.medicationsList = new ArrayList<Medication>();
        this.agreementsList = new ArrayList<InsuranceAgreement>();
        this.insurersList = new ArrayList<Insurer>();
        this.employeesList = new ArrayList<Employee>();
        this.patientsList = new ArrayList<Patient>();

        initController();
    }

    private void initController() {
        reportsController = new ReportsController(
                view.getReportsPanel(),
                catalogDAO,
                serviceDAO,
                medicationDAO,
                doctorDAO,
                patientDAO,
                appointmentDAO,
                invoiceDAO,
                reportDAO
        );

        configureHeaderTabs();
        bindCatalogListeners();
        bindAgreementListeners();
        bindInsurerListeners();
        bindStaffListeners();
        bindPatientListeners();

        refreshCatalogTable();
        updateCatalogFormFieldStates();
        refreshAgreementsTable();
        refreshInsurersTable();
        refreshStaffTable();
        clearStaffForm();
        refreshPatientsTable("");

        view.showAdminTab(AdminPanel.TAB_CATALOGS);
    }

    public void refreshAllViews() {
        refreshCatalogTable();
        refreshAgreementsTable();
        refreshInsurersTable();
        refreshStaffTable();
        refreshPatientsTable(view.getPatientSearchField().getText().trim());
        if (reportsController != null) {
            reportsController.generateSelectedReport();
        }
    }

    public void resetSession() {
        clearCatalogForm();
        clearAgreementForm();
        clearInsurerForm();
        clearStaffForm();
        view.getPatientSearchField().setText("");
        view.showAdminTab(AdminPanel.TAB_CATALOGS);
        refreshAllViews();
    }

    private void configureHeaderTabs() {
        view.getHeaderPanel().addTab(AdminPanel.TAB_CATALOGS, "Catálogos y Tarifas", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showAdminTab(AdminPanel.TAB_CATALOGS);
                refreshCatalogTable();
            }
        });
        view.getHeaderPanel().addTab(AdminPanel.TAB_AGREEMENTS, "Convenios y EPS", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showAdminTab(AdminPanel.TAB_AGREEMENTS);
                refreshAgreementsTable();
                refreshInsurersTable();
            }
        });
        view.getHeaderPanel().addTab(AdminPanel.TAB_STAFF, "Personal", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showAdminTab(AdminPanel.TAB_STAFF);
                refreshStaffTable();
            }
        });
        view.getHeaderPanel().addTab(AdminPanel.TAB_PATIENTS, "Pacientes", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showAdminTab(AdminPanel.TAB_PATIENTS);
                refreshPatientsTable(view.getPatientSearchField().getText().trim());
            }
        });
        view.getHeaderPanel().addTab(AdminPanel.TAB_REPORTS, "Reportes", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.showAdminTab(AdminPanel.TAB_REPORTS);
                reportsController.generateSelectedReport();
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

    // --- 1. Catálogos y Tarifas ---

    private void bindCatalogListeners() {
        view.getCatalogSelectorCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    clearCatalogForm();
                    updateCatalogFormFieldStates();
                    refreshCatalogTable();
                }
            }
        });

        view.getCatalogEditButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadSelectedCatalogIntoForm();
            }
        });

        view.getCatalogDeleteButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDeleteCatalogItem();
            }
        });

        view.getCatalogClearButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearCatalogForm();
            }
        });

        view.getCatalogSaveButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSaveCatalogItem();
            }
        });
    }

    private void updateCatalogFormFieldStates() {
        String mode = (String) view.getCatalogSelectorCombo().getSelectedItem();
        boolean isType = AdminPanel.CATALOG_CONSULTATION_TYPES.equals(mode);
        boolean isSpec = AdminPanel.CATALOG_SPECIALTIES.equals(mode);
        boolean isService = AdminPanel.CATALOG_SERVICES.equals(mode);
        boolean isMed = AdminPanel.CATALOG_MEDICATIONS.equals(mode);

        view.getCatalogCostField().setEnabled(isType || isService || isMed);
        view.getCatalogServiceExtraPanel().setVisible(isService);
        view.getCatalogSpecialtyExtraPanel().setVisible(isSpec);
        view.getCatalogMedicationExtraPanel().setVisible(isMed);
        view.revalidate();
        view.repaint();
    }

    private void refreshCatalogTable() {
        DefaultTableModel model = view.getCatalogTableModel();
        model.setRowCount(0);
        String mode = (String) view.getCatalogSelectorCombo().getSelectedItem();

        view.loadConsultationTypesIntoCombo(catalogDAO.findAllConsultationTypes());

        if (AdminPanel.CATALOG_CONSULTATION_TYPES.equals(mode)) {
            consultationTypesList = catalogDAO.findAllConsultationTypes();
            for (int i = 0; i < consultationTypesList.size(); i++) {
                ConsultationType t = consultationTypesList.get(i);
                model.addRow(new Object[]{
                    t.getId(),
                    t.getName(),
                    UiStyleHelper.formatCurrency(t.getBaseCost()),
                    t.getDescription(),
                    activeLabel(t.isActive())
                });
            }
        } else if (AdminPanel.CATALOG_SPECIALTIES.equals(mode)) {
            specialtiesList = catalogDAO.findAllSpecialties();
            for (int i = 0; i < specialtiesList.size(); i++) {
                ClinicalSpecialty s = specialtiesList.get(i);
                ConsultationType ct = catalogDAO.findConsultationTypeById(s.getDefaultConsultationTypeId());
                String costText = "-";
                if (ct != null) {
                    costText = UiStyleHelper.formatCurrency(ct.getBaseCost());
                }
                model.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    costText,
                    s.getDescription(),
                    activeLabel(s.isActive())
                });
            }
        } else if (AdminPanel.CATALOG_SERVICES.equals(mode)) {
            servicesList = serviceDAO.findAllServices();
            for (int i = 0; i < servicesList.size(); i++) {
                AdditionalService srv = servicesList.get(i);
                model.addRow(new Object[]{
                    srv.getId(),
                    srv.getName(),
                    UiStyleHelper.formatCurrency(srv.getUnitCost()),
                    srv.getCategory() + " - " + srv.getDescription(),
                    activeLabel(srv.isActive())
                });
            }
        } else {
            medicationsList = medicationDAO.findAll();
            for (int i = 0; i < medicationsList.size(); i++) {
                Medication med = medicationsList.get(i);
                model.addRow(new Object[]{
                    med.getId(),
                    med.toString(),
                    UiStyleHelper.formatCurrency(med.getUnitPrice()),
                    med.getAdministrationRoute() + " - " + safeStr(med.getDescription()),
                    activeLabel(med.isActive())
                });
            }
        }
    }

    private void clearCatalogForm() {
        editingCatalogId = null;
        view.getCatalogFormTitleLabel().setText("Nuevo registro");
        view.getCatalogCodeField().setText("");
        view.getCatalogCategoryField().setText("");
        view.getCatalogNameField().setText("");
        view.getCatalogCostField().setText("");
        view.getCatalogConcentrationField().setText("");
        view.getCatalogPresentationField().setText("");
        view.getCatalogRouteField().setText("");
        view.getCatalogDescriptionArea().setText("");
        view.getCatalogActiveCheck().setSelected(true);
        view.getCatalogWarningLabel().setText(" ");
        view.getCatalogTable().clearSelection();
    }

    private void loadSelectedCatalogIntoForm() {
        int row = view.getCatalogTable().getSelectedRow();
        if (row < 0) {
            view.getCatalogWarningLabel().setText("Selecciona una fila de la tabla para editar.");
            return;
        }
        view.getCatalogWarningLabel().setText(" ");
        String mode = (String) view.getCatalogSelectorCombo().getSelectedItem();

        if (AdminPanel.CATALOG_CONSULTATION_TYPES.equals(mode) && row < consultationTypesList.size()) {
            ConsultationType t = consultationTypesList.get(row);
            editingCatalogId = t.getId();
            view.getCatalogFormTitleLabel().setText("Editando tipo de consulta #" + t.getId());
            view.getCatalogNameField().setText(t.getName());
            view.getCatalogCostField().setText(t.getBaseCost().stripTrailingZeros().toPlainString());
            view.getCatalogDescriptionArea().setText(safeStr(t.getDescription()));
            view.getCatalogActiveCheck().setSelected(t.isActive());
        } else if (AdminPanel.CATALOG_SPECIALTIES.equals(mode) && row < specialtiesList.size()) {
            ClinicalSpecialty s = specialtiesList.get(row);
            editingCatalogId = s.getId();
            view.getCatalogFormTitleLabel().setText("Editando especialidad #" + s.getId());
            view.getCatalogNameField().setText(s.getName());
            view.getCatalogCostField().setText("");
            view.getCatalogDescriptionArea().setText(safeStr(s.getDescription()));
            view.getCatalogActiveCheck().setSelected(s.isActive());
            selectConsultationTypeInCombo(s.getDefaultConsultationTypeId());
        } else if (AdminPanel.CATALOG_SERVICES.equals(mode) && row < servicesList.size()) {
            AdditionalService srv = servicesList.get(row);
            editingCatalogId = srv.getId();
            view.getCatalogFormTitleLabel().setText("Editando servicio #" + srv.getId());
            view.getCatalogCodeField().setText(safeStr(srv.getCode()));
            view.getCatalogCategoryField().setText(safeStr(srv.getCategory()));
            view.getCatalogNameField().setText(srv.getName());
            view.getCatalogCostField().setText(srv.getUnitCost().stripTrailingZeros().toPlainString());
            view.getCatalogDescriptionArea().setText(safeStr(srv.getDescription()));
            view.getCatalogActiveCheck().setSelected(srv.isActive());
        } else if (row < medicationsList.size()) {
            Medication med = medicationsList.get(row);
            editingCatalogId = med.getId();
            view.getCatalogFormTitleLabel().setText("Editando medicamento #" + med.getId());
            view.getCatalogNameField().setText(safeStr(med.getName()));
            view.getCatalogCostField().setText(med.getUnitPrice().stripTrailingZeros().toPlainString());
            view.getCatalogConcentrationField().setText(safeStr(med.getConcentration()));
            view.getCatalogPresentationField().setText(safeStr(med.getPresentation()));
            view.getCatalogRouteField().setText(safeStr(med.getAdministrationRoute()));
            view.getCatalogDescriptionArea().setText(safeStr(med.getDescription()));
            view.getCatalogActiveCheck().setSelected(med.isActive());
        }
    }

    private void selectConsultationTypeInCombo(int id) {
        javax.swing.JComboBox<ConsultationType> combo = view.getCatalogDefaultTypeCombo();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void handleSaveCatalogItem() {
        view.getCatalogWarningLabel().setText(" ");
        String mode = (String) view.getCatalogSelectorCombo().getSelectedItem();
        String name = view.getCatalogNameField().getText().trim();
        String description = view.getCatalogDescriptionArea().getText().trim();
        boolean active = view.getCatalogActiveCheck().isSelected();

        if (name.isEmpty()) {
            view.getCatalogWarningLabel().setText("El nombre es obligatorio.");
            return;
        }

        if (AdminPanel.CATALOG_CONSULTATION_TYPES.equals(mode)) {
            BigDecimal cost = parseNonNegativeMoney(view.getCatalogCostField().getText().trim());
            if (cost == null || cost.compareTo(BigDecimal.ZERO) <= 0) {
                view.getCatalogWarningLabel().setText("Ingresa un costo positivo válido.");
                return;
            }
            if (editingCatalogId == null) {
                ConsultationType t = new ConsultationType(0, name, cost, 30, description, active);
                catalogDAO.saveConsultationType(t);
            } else {
                ConsultationType t = catalogDAO.findConsultationTypeById(editingCatalogId);
                if (t != null) {
                    t.setName(name);
                    t.setBaseCost(cost);
                    t.setDescription(description);
                    t.setActive(active);
                    catalogDAO.updateConsultationType(t);
                }
            }
        } else if (AdminPanel.CATALOG_SPECIALTIES.equals(mode)) {
            ConsultationType selectedType = (ConsultationType) view.getCatalogDefaultTypeCombo().getSelectedItem();
            int typeId = 1;
            if (selectedType != null) {
                typeId = selectedType.getId();
            }
            if (editingCatalogId == null) {
                ClinicalSpecialty s = new ClinicalSpecialty(0, name, description, typeId, active);
                catalogDAO.saveSpecialty(s);
            } else {
                ClinicalSpecialty s = catalogDAO.findSpecialtyById(editingCatalogId);
                if (s != null) {
                    s.setName(name);
                    s.setDescription(description);
                    s.setDefaultConsultationTypeId(typeId);
                    s.setActive(active);
                    catalogDAO.updateSpecialty(s);
                }
            }
        } else if (AdminPanel.CATALOG_SERVICES.equals(mode)) {
            BigDecimal cost = parseNonNegativeMoney(view.getCatalogCostField().getText().trim());
            if (cost == null || cost.compareTo(BigDecimal.ZERO) <= 0) {
                view.getCatalogWarningLabel().setText("Ingresa un costo positivo válido.");
                return;
            }
            String code = view.getCatalogCodeField().getText().trim();
            String category = view.getCatalogCategoryField().getText().trim();
            if (category.isEmpty()) {
                category = "General";
            }
            if (editingCatalogId == null) {
                if (code.isEmpty()) {
                    code = "SRV-" + (serviceDAO.findAllServices().size() + 1);
                }
                AdditionalService srv = new AdditionalService(0, code, name, category, cost, description, active);
                serviceDAO.saveService(srv);
            } else {
                AdditionalService srv = serviceDAO.findServiceById(editingCatalogId);
                if (srv != null) {
                    srv.setCode(code);
                    srv.setCategory(category);
                    srv.setName(name);
                    srv.setUnitCost(cost);
                    srv.setDescription(description);
                    srv.setActive(active);
                    serviceDAO.updateService(srv);
                }
            }
        } else {
            BigDecimal price = parseNonNegativeMoney(view.getCatalogCostField().getText().trim());
            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                view.getCatalogWarningLabel().setText("Ingresa un precio unitario positivo válido.");
                return;
            }
            String concentration = view.getCatalogConcentrationField().getText().trim();
            String presentation = view.getCatalogPresentationField().getText().trim();
            String route = view.getCatalogRouteField().getText().trim();
            if (concentration.isEmpty() || presentation.isEmpty() || route.isEmpty()) {
                view.getCatalogWarningLabel().setText("Concentración, presentación y vía son obligatorios.");
                return;
            }
            if (editingCatalogId == null) {
                Medication med = new Medication(0, name, concentration, presentation,
                        route, description, price, active);
                medicationDAO.save(med);
            } else {
                Medication med = medicationDAO.findById(editingCatalogId);
                if (med != null) {
                    med.setName(name);
                    med.setConcentration(concentration);
                    med.setPresentation(presentation);
                    med.setAdministrationRoute(route);
                    med.setUnitPrice(price);
                    med.setDescription(description);
                    med.setActive(active);
                    medicationDAO.update(med);
                }
            }
        }

        clearCatalogForm();
        refreshCatalogTable();
    }

    private void handleDeleteCatalogItem() {
        int row = view.getCatalogTable().getSelectedRow();
        if (row < 0) {
            view.getCatalogWarningLabel().setText("Selecciona un registro para eliminar.");
            return;
        }
        String mode = (String) view.getCatalogSelectorCombo().getSelectedItem();

        if (AdminPanel.CATALOG_CONSULTATION_TYPES.equals(mode) && row < consultationTypesList.size()) {
            ConsultationType t = consultationTypesList.get(row);
            if (isConsultationTypeInUse(t.getId())) {
                view.getCatalogWarningLabel().setText("No se puede eliminar: usado en citas o especialidades.");
                return;
            }
            catalogDAO.deleteConsultationType(t.getId());
        } else if (AdminPanel.CATALOG_SPECIALTIES.equals(mode) && row < specialtiesList.size()) {
            ClinicalSpecialty s = specialtiesList.get(row);
            if (isSpecialtyInUse(s.getId())) {
                view.getCatalogWarningLabel().setText("No se puede eliminar: usada por médicos o citas.");
                return;
            }
            catalogDAO.deleteSpecialty(s.getId());
        } else if (AdminPanel.CATALOG_SERVICES.equals(mode) && row < servicesList.size()) {
            AdditionalService srv = servicesList.get(row);
            if (isServiceInUse(srv.getId())) {
                view.getCatalogWarningLabel().setText("No se puede eliminar: registrado en cargos o facturas.");
                return;
            }
            serviceDAO.deleteService(srv.getId());
        } else if (row < medicationsList.size()) {
            Medication med = medicationsList.get(row);
            if (isMedicationInUse(med.getId())) {
                view.getCatalogWarningLabel().setText("No se puede eliminar: recetado en citas o facturas.");
                return;
            }
            medicationDAO.delete(med.getId());
        }
        clearCatalogForm();
        refreshCatalogTable();
    }

    private boolean isMedicationInUse(int medicationId) {
        List<PrescriptionItem> items = medicationDAO.findAllPrescriptions();
        for (int i = 0; i < items.size(); i++) {
            Medication med = items.get(i).getMedication();
            if (med != null && med.getId() == medicationId) {
                return true;
            }
        }
        return false;
    }

    private boolean isConsultationTypeInUse(int typeId) {
        List<Appointment> appts = appointmentDAO.findAll();
        for (int i = 0; i < appts.size(); i++) {
            if (appts.get(i).getConsultationTypeId() == typeId) {
                return true;
            }
        }
        List<ClinicalSpecialty> specs = catalogDAO.findAllSpecialties();
        for (int i = 0; i < specs.size(); i++) {
            if (specs.get(i).getDefaultConsultationTypeId() == typeId) {
                return true;
            }
        }
        return false;
    }

    private boolean isSpecialtyInUse(int specialtyId) {
        List<Doctor> docs = doctorDAO.findBySpecialty(specialtyId);
        if (!docs.isEmpty()) {
            return true;
        }
        List<Appointment> appts = appointmentDAO.findAll();
        for (int i = 0; i < appts.size(); i++) {
            if (appts.get(i).getSpecialtyId() == specialtyId) {
                return true;
            }
        }
        return false;
    }

    private boolean isServiceInUse(int serviceId) {
        List<AppointmentServiceCharge> charges = serviceDAO.findAllCharges();
        for (int i = 0; i < charges.size(); i++) {
            if (charges.get(i).getServiceId() == serviceId) {
                return true;
            }
        }
        return false;
    }

    // --- 2. Convenios y Aseguradoras ---

    private void bindAgreementListeners() {
        view.getAgreementDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Window owner = SwingUtilities.getWindowAncestor(view);
                LocalDate init = parseDate(view.getAgreementValidUntilField().getText().trim());
                LocalDate picked = CalendarDialog.showDialog(owner, init, false);
                if (picked != null) {
                    view.getAgreementValidUntilField().setText(picked.format(DATE_FMT));
                }
            }
        });

        view.getAgreementEditButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = view.getAgreementTable().getSelectedRow();
                if (row < 0 || row >= agreementsList.size()) {
                    view.getAgreementWarningLabel().setText("Selecciona un convenio para editar.");
                    return;
                }
                InsuranceAgreement ag = agreementsList.get(row);
                editingAgreementId = ag.getId();
                view.getAgreementNitField().setText(safeStr(ag.getNit()));
                view.getAgreementNameField().setText(safeStr(ag.getCompanyName()));
                view.getAgreementContactField().setText(safeStr(ag.getContact()));
                view.getAgreementDiscountField().setText(ag.getDiscountPercentage().stripTrailingZeros().toPlainString());
                if (ag.getValidUntil() != null) {
                    view.getAgreementValidUntilField().setText(ag.getValidUntil().format(DATE_FMT));
                } else {
                    view.getAgreementValidUntilField().setText("");
                }
                view.getAgreementActiveCheck().setSelected(ag.isActive());
                view.getAgreementWarningLabel().setText(" ");
            }
        });

        view.getAgreementDeleteButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = view.getAgreementTable().getSelectedRow();
                if (row < 0 || row >= agreementsList.size()) {
                    view.getAgreementWarningLabel().setText("Selecciona un convenio para eliminar.");
                    return;
                }
                InsuranceAgreement ag = agreementsList.get(row);
                if (isAgreementAssigned(ag.getId())) {
                    view.getAgreementWarningLabel().setText("No se puede eliminar: asignado a pacientes.");
                    return;
                }
                catalogDAO.deleteAgreement(ag.getId());
                clearAgreementForm();
                refreshAgreementsTable();
            }
        });

        view.getAgreementClearButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAgreementForm();
            }
        });

        view.getAgreementSaveButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSaveAgreement();
            }
        });
    }

    private void refreshAgreementsTable() {
        agreementsList = catalogDAO.findAllAgreements();
        DefaultTableModel model = view.getAgreementTableModel();
        model.setRowCount(0);
        for (int i = 0; i < agreementsList.size(); i++) {
            InsuranceAgreement ag = agreementsList.get(i);
            String validStr = "-";
            if (ag.getValidUntil() != null) {
                validStr = ag.getValidUntil().format(DATE_FMT);
            }
            model.addRow(new Object[]{
                safeStr(ag.getNit()),
                safeStr(ag.getCompanyName()),
                safeStr(ag.getContact()),
                ag.getDiscountPercentage().stripTrailingZeros().toPlainString() + "%",
                validStr,
                activeLabel(ag.isActive())
            });
        }
    }

    private void clearAgreementForm() {
        editingAgreementId = null;
        view.getAgreementNitField().setText("");
        view.getAgreementNameField().setText("");
        view.getAgreementContactField().setText("");
        view.getAgreementDiscountField().setText("");
        view.getAgreementValidUntilField().setText("");
        view.getAgreementActiveCheck().setSelected(true);
        view.getAgreementWarningLabel().setText(" ");
        view.getAgreementTable().clearSelection();
    }

    private void handleSaveAgreement() {
        view.getAgreementWarningLabel().setText(" ");
        String nit = view.getAgreementNitField().getText().trim();
        String name = view.getAgreementNameField().getText().trim();
        String contact = view.getAgreementContactField().getText().trim();
        String discountText = view.getAgreementDiscountField().getText().trim();
        String validText = view.getAgreementValidUntilField().getText().trim();
        boolean active = view.getAgreementActiveCheck().isSelected();

        if (nit.isEmpty() || name.isEmpty()) {
            view.getAgreementWarningLabel().setText("NIT y razón social son obligatorios.");
            return;
        }
        BigDecimal discount = parseNonNegativeMoney(discountText);
        if (discount == null || discount.compareTo(BigDecimal.ZERO) < 0
                || discount.compareTo(new BigDecimal("100")) > 0) {
            view.getAgreementWarningLabel().setText("El porcentaje de descuento debe estar entre 0 y 100.");
            return;
        }
        LocalDate validUntil = null;
        if (!validText.isEmpty()) {
            validUntil = parseDate(validText);
            if (validUntil == null) {
                view.getAgreementWarningLabel().setText("Fecha de vigencia inválida (dd/MM/yyyy).");
                return;
            }
        }

        if (editingAgreementId == null) {
            InsuranceAgreement ag = new InsuranceAgreement(
                    0, name, nit, discount, LocalDate.now(), validUntil,
                    discount.stripTrailingZeros().toPlainString() + "% de descuento empresarial", active);
            ag.setContact(contact);
            catalogDAO.saveAgreement(ag);
        } else {
            InsuranceAgreement ag = catalogDAO.findAgreementById(editingAgreementId);
            if (ag != null) {
                ag.setNit(nit);
                ag.setCompanyName(name);
                ag.setContact(contact);
                ag.setDiscountPercentage(discount);
                ag.setValidUntil(validUntil);
                ag.setActive(active);
                catalogDAO.updateAgreement(ag);
            }
        }
        clearAgreementForm();
        refreshAgreementsTable();
    }

    private boolean isAgreementAssigned(int agreementId) {
        List<Patient> pts = patientDAO.findAll();
        for (int i = 0; i < pts.size(); i++) {
            Integer id = pts.get(i).getAgreementId();
            if (id != null && id.intValue() == agreementId) {
                return true;
            }
        }
        return false;
    }

    private void bindInsurerListeners() {
        view.getInsurerEditButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = view.getInsurerTable().getSelectedRow();
                if (row < 0 || row >= insurersList.size()) {
                    view.getInsurerWarningLabel().setText("Selecciona una aseguradora para editar.");
                    return;
                }
                Insurer ins = insurersList.get(row);
                editingInsurerId = ins.getId();
                view.getInsurerCodeField().setText(safeStr(ins.getCode()));
                view.getInsurerNameField().setText(safeStr(ins.getName()));
                view.getInsurerActiveCheck().setSelected(ins.isActive());
                view.getInsurerWarningLabel().setText(" ");
            }
        });

        view.getInsurerDeleteButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = view.getInsurerTable().getSelectedRow();
                if (row < 0 || row >= insurersList.size()) {
                    view.getInsurerWarningLabel().setText("Selecciona una aseguradora para eliminar.");
                    return;
                }
                Insurer ins = insurersList.get(row);
                if (isInsurerAssigned(ins.getId())) {
                    view.getInsurerWarningLabel().setText("No se puede eliminar: asignada a pacientes.");
                    return;
                }
                catalogDAO.deleteInsurer(ins.getId());
                clearInsurerForm();
                refreshInsurersTable();
            }
        });

        view.getInsurerClearButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearInsurerForm();
            }
        });

        view.getInsurerSaveButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSaveInsurer();
            }
        });
    }

    private void refreshInsurersTable() {
        insurersList = catalogDAO.findAllInsurers();
        DefaultTableModel model = view.getInsurerTableModel();
        model.setRowCount(0);
        for (int i = 0; i < insurersList.size(); i++) {
            Insurer ins = insurersList.get(i);
            model.addRow(new Object[]{
                safeStr(ins.getCode()),
                safeStr(ins.getName()),
                activeLabel(ins.isActive())
            });
        }
    }

    private void clearInsurerForm() {
        editingInsurerId = null;
        view.getInsurerCodeField().setText("");
        view.getInsurerNameField().setText("");
        view.getInsurerActiveCheck().setSelected(true);
        view.getInsurerWarningLabel().setText(" ");
        view.getInsurerTable().clearSelection();
    }

    private void handleSaveInsurer() {
        view.getInsurerWarningLabel().setText(" ");
        String code = view.getInsurerCodeField().getText().trim();
        String name = view.getInsurerNameField().getText().trim();
        boolean active = view.getInsurerActiveCheck().isSelected();

        if (code.isEmpty() || name.isEmpty()) {
            view.getInsurerWarningLabel().setText("Código y nombre son obligatorios.");
            return;
        }

        if (editingInsurerId == null) {
            Insurer ins = new Insurer(0, code, name, new BigDecimal("80"), active);
            catalogDAO.saveInsurer(ins);
        } else {
            Insurer ins = catalogDAO.findInsurerById(editingInsurerId);
            if (ins != null) {
                ins.setCode(code);
                ins.setName(name);
                ins.setActive(active);
                catalogDAO.updateInsurer(ins);
            }
        }
        clearInsurerForm();
        refreshInsurersTable();
    }

    private boolean isInsurerAssigned(int insurerId) {
        List<Patient> pts = patientDAO.findAll();
        for (int i = 0; i < pts.size(); i++) {
            Integer id = pts.get(i).getInsurerId();
            if (id != null && id.intValue() == insurerId) {
                return true;
            }
        }
        return false;
    }

    // --- 3. Personal ---

    private void bindStaffListeners() {
        view.getStaffRoleCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    updateStaffRoleFields();
                }
            }
        });

        view.getStaffEditButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadSelectedStaffIntoForm();
            }
        });

        view.getStaffDeleteButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = view.getStaffTable().getSelectedRow();
                if (row < 0 || row >= employeesList.size()) {
                    view.getStaffWarningLabel().setText("Selecciona un empleado para eliminar.");
                    return;
                }
                Employee emp = employeesList.get(row);
                if (isEmployeeSupervisingOthers(emp.getId())) {
                    view.getStaffWarningLabel().setText("No se puede eliminar: supervisa a otros empleados.");
                    return;
                }
                if (isEmployeeDoctorWithAppointments(emp)) {
                    view.getStaffWarningLabel().setText("No se puede eliminar: el médico tiene citas registradas.");
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(
                        view,
                        "¿Confirmas eliminar al empleado " + emp.getName() + "?",
                        "Confirmar eliminación",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    userDAO.deleteEmployee(emp.getId());
                    clearStaffForm();
                    refreshStaffTable();
                }
            }
        });

        view.getStaffClearButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearStaffForm();
            }
        });

        view.getStaffSaveButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSaveStaff();
            }
        });
    }

    private void updateStaffRoleFields() {
        UserRole role = (UserRole) view.getStaffRoleCombo().getSelectedItem();
        view.getStaffLicenseField().setEnabled(role == UserRole.DOCTOR);
        view.getStaffShiftCombo().setEnabled(role == UserRole.RECEPTIONIST);
    }

    private void refreshStaffTable() {
        employeesList = userDAO.findAllEmployees();
        DefaultTableModel model = view.getStaffTableModel();
        model.setRowCount(0);
        for (int i = 0; i < employeesList.size(); i++) {
            Employee emp = employeesList.get(i);
            String supervisor = "-";
            if (emp.getSupervisorName() != null && !emp.getSupervisorName().isEmpty()) {
                supervisor = emp.getSupervisorName();
            }
            String detail = "-";
            if (emp.getRole() == UserRole.DOCTOR && emp.getMedicalLicense() != null) {
                detail = "TP: " + emp.getMedicalLicense();
            } else if (emp.getRole() == UserRole.RECEPTIONIST && emp.getWorkShift() != null) {
                detail = "Turno: " + emp.getWorkShift();
            }
            model.addRow(new Object[]{
                safeStr(emp.getDocumentType()) + " " + safeStr(emp.getDocumentNumber()),
                safeStr(emp.getName()),
                safeStr(emp.getUsername()),
                emp.getRole().getDisplayName(),
                supervisor,
                detail,
                activeLabel(emp.isActive())
            });
        }
        view.loadSupervisorsIntoCombo(employeesList, editingEmployeeId);
    }

    private void clearStaffForm() {
        editingEmployeeId = null;
        view.getStaffDocTypeCombo().setSelectedIndex(0);
        view.getStaffDocNumberField().setText("");
        view.getStaffNameField().setText("");
        view.getStaffEmailField().setText("");
        view.getStaffPhoneField().setText("");
        view.getStaffUsernameField().setText("");
        view.getStaffPasswordField().setText("");
        view.getStaffRoleCombo().setSelectedItem(UserRole.RECEPTIONIST);
        view.getStaffLicenseField().setText("");
        view.getStaffShiftCombo().setSelectedIndex(0);
        view.loadSupervisorsIntoCombo(employeesList, null);
        view.getStaffActiveCheck().setSelected(true);
        view.getStaffWarningLabel().setText(" ");
        view.getStaffTable().clearSelection();
        updateStaffRoleFields();
    }

    private void loadSelectedStaffIntoForm() {
        int row = view.getStaffTable().getSelectedRow();
        if (row < 0 || row >= employeesList.size()) {
            view.getStaffWarningLabel().setText("Selecciona un empleado para editar.");
            return;
        }
        Employee emp = employeesList.get(row);
        editingEmployeeId = emp.getId();
        view.getStaffDocTypeCombo().setSelectedItem(emp.getDocumentType());
        view.getStaffDocNumberField().setText(safeStr(emp.getDocumentNumber()));
        view.getStaffNameField().setText(safeStr(emp.getName()));
        view.getStaffEmailField().setText(safeStr(emp.getEmail()));
        view.getStaffPhoneField().setText(safeStr(emp.getPhone()));
        view.getStaffUsernameField().setText(safeStr(emp.getUsername()));
        view.getStaffPasswordField().setText(safeStr(emp.getPassword()));

        view.getStaffRoleCombo().setSelectedItem(emp.getRole());
        view.getStaffLicenseField().setText(safeStr(emp.getMedicalLicense()));
        if (emp.getWorkShift() != null) {
            view.getStaffShiftCombo().setSelectedItem(emp.getWorkShift());
        }

        view.loadSupervisorsIntoCombo(employeesList, emp.getId());
        if (emp.getSupervisorId() != null) {
            javax.swing.JComboBox<Object> supCombo = view.getStaffSupervisorCombo();
            for (int i = 0; i < supCombo.getItemCount(); i++) {
                Object item = supCombo.getItemAt(i);
                if (item instanceof Employee && ((Employee) item).getId() == emp.getSupervisorId().intValue()) {
                    supCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        view.getStaffActiveCheck().setSelected(emp.isActive());
        view.getStaffWarningLabel().setText(" ");
        updateStaffRoleFields();
    }

    private void handleSaveStaff() {
        view.getStaffWarningLabel().setText(" ");
        String docType = (String) view.getStaffDocTypeCombo().getSelectedItem();
        String docNumber = view.getStaffDocNumberField().getText().trim();
        String name = view.getStaffNameField().getText().trim();
        String email = view.getStaffEmailField().getText().trim();
        String phone = view.getStaffPhoneField().getText().trim();
        String username = view.getStaffUsernameField().getText().trim();
        String password = new String(view.getStaffPasswordField().getPassword()).trim();
        UserRole role = (UserRole) view.getStaffRoleCombo().getSelectedItem();
        boolean active = view.getStaffActiveCheck().isSelected();

        if (docNumber.isEmpty() || name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            view.getStaffWarningLabel().setText("Documento, nombre, usuario y contraseña son obligatorios.");
            return;
        }

        Employee existingByUser = userDAO.findByUsername(username);
        if (existingByUser != null && (editingEmployeeId == null || existingByUser.getId() != editingEmployeeId.intValue())) {
            view.getStaffWarningLabel().setText("El usuario '" + username + "' ya existe.");
            return;
        }

        Integer supervisorId = null;
        String supervisorName = null;
        Object supItem = view.getStaffSupervisorCombo().getSelectedItem();
        if (supItem instanceof Employee) {
            Employee sup = (Employee) supItem;
            supervisorId = sup.getId();
            supervisorName = sup.getName();
        }

        String license = null;
        String shift = null;
        if (role == UserRole.DOCTOR) {
            license = view.getStaffLicenseField().getText().trim();
        } else if (role == UserRole.RECEPTIONIST) {
            shift = (String) view.getStaffShiftCombo().getSelectedItem();
        }

        if (editingEmployeeId == null) {
            Integer linkedDoctorId = null;
            if (role == UserRole.DOCTOR) {
                Doctor newDoctor = createDoctorRecordForEmployee(
                        docType, docNumber, name, email, phone, active, license);
                linkedDoctorId = newDoctor.getId();
            }
            Employee emp = new Employee(
                    0, docType, docNumber, name, email, phone, active,
                    username, password, role, supervisorId, supervisorName,
                    role.getDisplayName(), LocalDate.now(), linkedDoctorId
            );
            emp.setMedicalLicense(license);
            emp.setWorkShift(shift);
            userDAO.saveEmployee(emp);
        } else {
            Employee emp = userDAO.findById(editingEmployeeId);
            if (emp != null) {
                emp.setDocumentType(docType);
                emp.setDocumentNumber(docNumber);
                emp.setName(name);
                emp.setEmail(email);
                emp.setPhone(phone);
                emp.setUsername(username);
                emp.setPassword(password);
                emp.setRole(role);
                emp.setSupervisorId(supervisorId);
                emp.setSupervisorName(supervisorName);
                emp.setMedicalLicense(license);
                emp.setWorkShift(shift);
                emp.setActive(active);
                if (role == UserRole.DOCTOR) {
                    if (emp.getLinkedDoctorId() == null) {
                        Doctor newDoctor = createDoctorRecordForEmployee(
                                docType, docNumber, name, email, phone, active, license);
                        emp.setLinkedDoctorId(newDoctor.getId());
                    } else {
                        Doctor linked = doctorDAO.findById(emp.getLinkedDoctorId());
                        if (linked != null) {
                            linked.setDocumentType(docType);
                            linked.setDocumentNumber(docNumber);
                            linked.setName(name);
                            linked.setEmail(email);
                            linked.setPhone(phone);
                            linked.setMedicalLicense(license);
                            linked.setActive(active);
                            linked.setAvailable(active);
                            doctorDAO.update(linked);
                        }
                    }
                }
                userDAO.updateEmployee(emp);
            }
        }
        clearStaffForm();
        refreshStaffTable();
    }

    private Doctor createDoctorRecordForEmployee(String docType, String docNumber, String name,
                                                 String email, String phone, boolean active,
                                                 String license) {
        int specialtyId = 1;
        String specialtyName = "Medicina General";
        List<ClinicalSpecialty> specs = catalogDAO.findAllSpecialties();
        for (int i = 0; i < specs.size(); i++) {
            if (specs.get(i).isActive()) {
                specialtyId = specs.get(i).getId();
                specialtyName = specs.get(i).getName();
                break;
            }
        }
        String safeLicense = license;
        if (safeLicense == null || safeLicense.trim().isEmpty()) {
            safeLicense = "RM-PEND";
        }
        Doctor doc = new Doctor(0, docType, docNumber, name, email, phone, active,
                specialtyId, specialtyName, safeLicense, "Consultorio General", active);
        return doctorDAO.save(doc);
    }

    private boolean isEmployeeSupervisingOthers(int employeeId) {
        List<Employee> all = userDAO.findAllEmployees();
        for (int i = 0; i < all.size(); i++) {
            Integer supId = all.get(i).getSupervisorId();
            if (supId != null && supId.intValue() == employeeId) {
                return true;
            }
        }
        return false;
    }

    private boolean isEmployeeDoctorWithAppointments(Employee emp) {
        if (emp.getRole() != UserRole.DOCTOR || emp.getLinkedDoctorId() == null) {
            return false;
        }
        int doctorId = emp.getLinkedDoctorId().intValue();
        List<Appointment> appts = appointmentDAO.findAll();
        for (int i = 0; i < appts.size(); i++) {
            if (appts.get(i).getDoctorId() == doctorId) {
                return true;
            }
        }
        return false;
    }

    // --- 4. Pacientes ---

    private void bindPatientListeners() {
        view.getPatientSearchButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshPatientsTable(view.getPatientSearchField().getText().trim());
            }
        });

        view.getPatientSearchField().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshPatientsTable(view.getPatientSearchField().getText().trim());
            }
        });

        view.getPatientClearSearchButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.getPatientSearchField().setText("");
                refreshPatientsTable("");
            }
        });

        view.getPatientNewButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openPatientForm(null);
            }
        });

        view.getPatientEditButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = view.getPatientTable().getSelectedRow();
                if (row < 0 || row >= patientsList.size()) {
                    JOptionPane.showMessageDialog(view,
                            "Selecciona un paciente de la tabla para editar.",
                            "Selección requerida",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                openPatientForm(patientsList.get(row));
            }
        });
    }

    private void refreshPatientsTable(String query) {
        patientsList = patientDAO.search(query);
        DefaultTableModel model = view.getPatientTableModel();
        model.setRowCount(0);
        for (int i = 0; i < patientsList.size(); i++) {
            Patient p = patientsList.get(i);
            String detail = "-";
            if (p.getCategory() == PatientCategory.CORPORATE_AGREEMENT && p.getAgreementName() != null) {
                detail = p.getAgreementName() + " (" + safeStr(p.getEmployeeCode()) + ")";
            } else if (p.getCategory() == PatientCategory.AFFILIATED && p.getInsurerName() != null) {
                detail = p.getInsurerName() + " - " + safeStr(p.getAffiliationType());
            }
            model.addRow(new Object[]{
                safeStr(p.getDocumentType()) + " " + safeStr(p.getDocumentNumber()),
                safeStr(p.getName()),
                p.getAge() + " años",
                safeStr(p.getPhone()),
                safeStr(p.getEmail()),
                p.getCategory().getDisplayName(),
                detail
            });
        }
        int count = patientsList.size();
        if (count == 1) {
            view.getPatientCountLabel().setText("(1 paciente)");
        } else {
            view.getPatientCountLabel().setText("(" + count + " pacientes)");
        }
    }

    private void openPatientForm(Patient existing) {
        Window owner = SwingUtilities.getWindowAncestor(view);
        PatientFormDialog dialog = new PatientFormDialog(
                owner,
                existing,
                catalogDAO.findAllInsurers(),
                catalogDAO.findActiveAgreements(),
                "CC",
                ""
        );
        dialog.setExistingPatients(patientDAO.findAll());
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        if (existing == null) {
            patientDAO.save(dialog.getResultPatient());
        } else {
            patientDAO.update(dialog.getResultPatient());
        }
        refreshPatientsTable(view.getPatientSearchField().getText().trim());
    }

    // --- Utilidades ---

    private String activeLabel(boolean active) {
        if (active) {
            return "Activo";
        }
        return "Inactivo";
    }

    private String safeStr(String value) {
        if (value == null) {
            return "";
        }
        return value;
    }

    private BigDecimal parseNonNegativeMoney(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String cleaned = raw.replace("$", "").replace("%", "").replace(".", "").replace(",", ".").replace(" ", "");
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
