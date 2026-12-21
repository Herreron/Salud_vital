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
import com.saludvital.view.dialogs.EmployeeCredentialsDialog;
import com.saludvital.view.dialogs.PatientFormDialog;
import com.saludvital.view.panels.AdminPanel;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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
    private boolean suppressingStaffFilterEvents;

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
            reportsController.refreshSpecialtiesFilter();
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

        view.getCatalogNewCategoryButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddNewServiceCategory();
            }
        });
    }

    private void handleAddNewServiceCategory() {
        String input = JOptionPane.showInputDialog(
                view,
                "Escribe el nombre de la nueva categoría de servicio:",
                "Nueva categoría",
                JOptionPane.PLAIN_MESSAGE
        );
        if (input == null) {
            return;
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        List<String> categories = collectServiceCategories();
        boolean exists = false;
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).equalsIgnoreCase(trimmed)) {
                trimmed = categories.get(i);
                exists = true;
                break;
            }
        }
        if (!exists) {
            categories.add(trimmed);
        }
        view.loadServiceCategories(categories, trimmed);
    }

    private List<String> collectServiceCategories() {
        Set<String> unique = new LinkedHashSet<String>();
        unique.add("Laboratorio");
        unique.add("Imagenología");
        unique.add("Cardiología");
        unique.add("Odontología");
        unique.add("Urgencias");
        unique.add("General");
        List<AdditionalService> services = serviceDAO.findAllServices();
        for (int i = 0; i < services.size(); i++) {
            String cat = services.get(i).getCategory();
            if (cat != null && !cat.trim().isEmpty()) {
                unique.add(cat.trim());
            }
        }
        return new ArrayList<String>(unique);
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
            view.loadServiceCategories(collectServiceCategories(), null);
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
        if (view.getCatalogCategoryCombo().getItemCount() > 0) {
            view.getCatalogCategoryCombo().setSelectedIndex(0);
        }
        view.getCatalogNameField().setText("");
        view.getCatalogCostField().setText("");
        view.getCatalogConcentrationField().setText("");
        if (view.getCatalogPresentationCombo().getItemCount() > 0) {
            view.getCatalogPresentationCombo().setSelectedIndex(0);
        }
        if (view.getCatalogRouteCombo().getItemCount() > 0) {
            view.getCatalogRouteCombo().setSelectedIndex(0);
        }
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
            List<String> cats = collectServiceCategories();
            String catVal = safeStr(srv.getCategory());
            if (!catVal.isEmpty() && !cats.contains(catVal)) {
                cats.add(catVal);
            }
            view.loadServiceCategories(cats, catVal);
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
            view.getCatalogPresentationCombo().setSelectedItem(safeStr(med.getPresentation()));
            view.getCatalogRouteCombo().setSelectedItem(safeStr(med.getAdministrationRoute()));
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
            Object selectedCat = view.getCatalogCategoryCombo().getSelectedItem();
            String category = "General";
            if (selectedCat != null && !selectedCat.toString().trim().isEmpty()) {
                category = selectedCat.toString().trim();
            }
            if (editingCatalogId == null) {
                String code = generateServiceCode(category, serviceDAO.findAllServices());
                AdditionalService srv = new AdditionalService(0, code, name, category, cost, description, active);
                serviceDAO.saveService(srv);
            } else {
                AdditionalService srv = serviceDAO.findServiceById(editingCatalogId);
                if (srv != null) {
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
            String presentation = "";
            if (view.getCatalogPresentationCombo().getSelectedItem() != null) {
                presentation = view.getCatalogPresentationCombo().getSelectedItem().toString().trim();
            }
            String route = "";
            if (view.getCatalogRouteCombo().getSelectedItem() != null) {
                route = view.getCatalogRouteCombo().getSelectedItem().toString().trim();
            }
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
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingStaffFilterEvents) {
                    updateStaffRoleFields();
                    refreshEligibleSupervisors(null);
                }
            }
        });

        view.getStaffSpecialtyCombo().addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && !suppressingStaffFilterEvents) {
                    refreshEligibleSupervisors(null);
                }
            }
        });

        view.getStaffHireDateButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Window owner = SwingUtilities.getWindowAncestor(view);
                LocalDate init = parseDate(view.getStaffHireDateField().getText().trim());
                if (init == null) {
                    init = LocalDate.now();
                }
                LocalDate picked = CalendarDialog.showDialog(owner, init, false);
                if (picked != null) {
                    view.getStaffHireDateField().setText(picked.format(DATE_FMT));
                    updateSeniorityHintLabel(picked);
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
                if (emp.getRole() == UserRole.ADMINISTRATOR) {
                    view.getStaffWarningLabel().setText(
                            "No se puede eliminar al único Administrador del sistema.");
                    return;
                }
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
        view.getStaffDoctorExtraPanel().setVisible(role == UserRole.DOCTOR);
        view.getStaffReceptionExtraPanel().setVisible(role == UserRole.RECEPTIONIST);
        view.revalidate();
        view.repaint();
    }

    private void updateSeniorityHintLabel(LocalDate hireDate) {
        if (hireDate == null) {
            view.getStaffSeniorityLabel().setText("Antigüedad: -");
            return;
        }
        int years = calculateSeniorityYears(hireDate);
        if (years == 1) {
            view.getStaffSeniorityLabel().setText("Antigüedad: 1 año");
        } else {
            view.getStaffSeniorityLabel().setText("Antigüedad: " + years + " años");
        }
    }

    private int calculateSeniorityYears(LocalDate hireDate) {
        if (hireDate == null || hireDate.isAfter(LocalDate.now())) {
            return 0;
        }
        return Period.between(hireDate, LocalDate.now()).getYears();
    }

    private void refreshEligibleSupervisors(Integer selectedSupervisorId) {
        UserRole role = (UserRole) view.getStaffRoleCombo().getSelectedItem();
        List<Employee> eligible = new ArrayList<Employee>();

        if (role == UserRole.DOCTOR) {
            ClinicalSpecialty selectedSpec = (ClinicalSpecialty) view.getStaffSpecialtyCombo().getSelectedItem();
            if (selectedSpec != null) {
                List<Doctor> allDocs = doctorDAO.findAll();
                for (int i = 0; i < employeesList.size(); i++) {
                    Employee candidate = employeesList.get(i);
                    if (!candidate.isActive() || candidate.getRole() != UserRole.DOCTOR) {
                        continue;
                    }
                    if (editingEmployeeId != null && candidate.getId() == editingEmployeeId.intValue()) {
                        continue;
                    }
                    if (calculateSeniorityYears(candidate.getHireDate()) < 5) {
                        continue;
                    }
                    Doctor linked = findDoctorForEmployeeLocal(candidate, allDocs);
                    if (linked != null && linked.getSpecialtyId() == selectedSpec.getId()) {
                        eligible.add(candidate);
                    }
                }
            }
        } else {
            for (int i = 0; i < employeesList.size(); i++) {
                Employee candidate = employeesList.get(i);
                if (!candidate.isActive()) {
                    continue;
                }
                if (editingEmployeeId != null && candidate.getId() == editingEmployeeId.intValue()) {
                    continue;
                }
                if (candidate.getRole() == UserRole.ADMINISTRATOR) {
                    eligible.add(candidate);
                }
            }
        }

        view.loadSupervisorsIntoCombo(eligible, editingEmployeeId);
        if (selectedSupervisorId != null) {
            javax.swing.JComboBox<Object> supCombo = view.getStaffSupervisorCombo();
            for (int i = 0; i < supCombo.getItemCount(); i++) {
                Object item = supCombo.getItemAt(i);
                if (item instanceof Employee
                        && ((Employee) item).getId() == selectedSupervisorId.intValue()) {
                    supCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private Doctor findDoctorForEmployeeLocal(Employee emp, List<Doctor> allDocs) {
        for (int i = 0; i < allDocs.size(); i++) {
            Doctor doc = allDocs.get(i);
            if (emp.getLinkedDoctorId() != null && doc.getId() == emp.getLinkedDoctorId().intValue()) {
                return doc;
            }
            if (doc.getEmployeeId() != null && doc.getEmployeeId().intValue() == emp.getId()) {
                return doc;
            }
        }
        return null;
    }

    private void refreshStaffTable() {
        employeesList = userDAO.findAllEmployees();
        List<Doctor> allDocs = doctorDAO.findAll();
        suppressingStaffFilterEvents = true;
        view.loadSpecialtiesIntoStaffCombo(catalogDAO.findAllSpecialties());
        suppressingStaffFilterEvents = false;

        DefaultTableModel model = view.getStaffTableModel();
        model.setRowCount(0);
        for (int i = 0; i < employeesList.size(); i++) {
            Employee emp = employeesList.get(i);
            String supervisor = "-";
            if (emp.getSupervisorName() != null && !emp.getSupervisorName().isEmpty()) {
                supervisor = emp.getSupervisorName();
            }
            int years = calculateSeniorityYears(emp.getHireDate());
            String seniorityText = years + " años";
            if (years == 1) {
                seniorityText = "1 año";
            }
            String detail = "-";
            if (emp.getRole() == UserRole.DOCTOR) {
                Doctor linked = findDoctorForEmployeeLocal(emp, allDocs);
                String spec = "";
                if (linked != null && linked.getSpecialtyName() != null) {
                    spec = linked.getSpecialtyName();
                }
                if (emp.getMedicalLicense() != null && !emp.getMedicalLicense().isEmpty()) {
                    if (!spec.isEmpty()) {
                        detail = spec + " (" + emp.getMedicalLicense() + ")";
                    } else {
                        detail = "TP: " + emp.getMedicalLicense();
                    }
                } else if (!spec.isEmpty()) {
                    detail = spec;
                }
            } else if (emp.getRole() == UserRole.RECEPTIONIST && emp.getWorkShift() != null) {
                detail = "Turno: " + emp.getWorkShift();
            }
            model.addRow(new Object[]{
                safeStr(emp.getDocumentType()) + " " + safeStr(emp.getDocumentNumber()),
                safeStr(emp.getName()),
                safeStr(emp.getUsername()),
                emp.getRole().getDisplayName(),
                seniorityText,
                supervisor,
                detail,
                activeLabel(emp.isActive())
            });
        }
        refreshEligibleSupervisors(null);
    }

    private void clearStaffForm() {
        suppressingStaffFilterEvents = true;
        editingEmployeeId = null;
        view.getStaffDocTypeCombo().setSelectedIndex(0);
        view.getStaffDocNumberField().setText("");
        view.getStaffNameField().setText("");
        view.getStaffPhoneField().setText("");
        LocalDate today = LocalDate.now();
        view.getStaffHireDateField().setText(today.format(DATE_FMT));
        updateSeniorityHintLabel(today);
        view.getStaffRoleCombo().removeAllItems();
        view.getStaffRoleCombo().addItem(UserRole.RECEPTIONIST);
        view.getStaffRoleCombo().addItem(UserRole.DOCTOR);
        view.getStaffRoleCombo().setSelectedItem(UserRole.RECEPTIONIST);
        view.getStaffRoleCombo().setEnabled(true);
        if (view.getStaffSpecialtyCombo().getItemCount() > 0) {
            view.getStaffSpecialtyCombo().setSelectedIndex(0);
        }
        view.getStaffLicenseField().setText("");
        view.getStaffShiftCombo().setSelectedIndex(0);
        view.getStaffCredentialsInfoLabel().setText(
                "<html>Usuario, correo y clave inicial (cédula) se generan automáticamente.</html>");
        view.getStaffActiveCheck().setSelected(true);
        view.getStaffWarningLabel().setText(" ");
        view.getStaffTable().clearSelection();
        suppressingStaffFilterEvents = false;
        updateStaffRoleFields();
        refreshEligibleSupervisors(null);
    }

    private void loadSelectedStaffIntoForm() {
        int row = view.getStaffTable().getSelectedRow();
        if (row < 0 || row >= employeesList.size()) {
            view.getStaffWarningLabel().setText("Selecciona un empleado para editar.");
            return;
        }
        suppressingStaffFilterEvents = true;
        Employee emp = employeesList.get(row);
        editingEmployeeId = emp.getId();
        view.getStaffDocTypeCombo().setSelectedItem(emp.getDocumentType());
        view.getStaffDocNumberField().setText(safeStr(emp.getDocumentNumber()));
        view.getStaffNameField().setText(safeStr(emp.getName()));
        view.getStaffPhoneField().setText(safeStr(emp.getPhone()));
        if (emp.getHireDate() != null) {
            view.getStaffHireDateField().setText(emp.getHireDate().format(DATE_FMT));
            updateSeniorityHintLabel(emp.getHireDate());
        } else {
            view.getStaffHireDateField().setText("");
            updateSeniorityHintLabel(null);
        }

        view.getStaffRoleCombo().removeAllItems();
        view.getStaffRoleCombo().addItem(UserRole.RECEPTIONIST);
        view.getStaffRoleCombo().addItem(UserRole.DOCTOR);
        if (emp.getRole() == UserRole.ADMINISTRATOR) {
            view.getStaffRoleCombo().addItem(UserRole.ADMINISTRATOR);
            view.getStaffRoleCombo().setSelectedItem(UserRole.ADMINISTRATOR);
            view.getStaffRoleCombo().setEnabled(false);
        } else {
            view.getStaffRoleCombo().setSelectedItem(emp.getRole());
            view.getStaffRoleCombo().setEnabled(true);
        }
        view.getStaffLicenseField().setText(safeStr(emp.getMedicalLicense()));
        if (emp.getWorkShift() != null) {
            view.getStaffShiftCombo().setSelectedItem(emp.getWorkShift());
        }
        if (emp.getRole() == UserRole.DOCTOR) {
            Doctor linked = findDoctorForEmployeeLocal(emp, doctorDAO.findAll());
            if (linked != null) {
                selectSpecialtyInStaffCombo(linked.getSpecialtyId());
            }
        }
        view.getStaffCredentialsInfoLabel().setText(
                "<html>Usuario: <b>" + safeStr(emp.getUsername())
                + "</b> &nbsp;|&nbsp; Correo: <b>" + safeStr(emp.getEmail()) + "</b></html>");
        view.getStaffActiveCheck().setSelected(emp.isActive());
        view.getStaffWarningLabel().setText(" ");
        suppressingStaffFilterEvents = false;
        updateStaffRoleFields();
        refreshEligibleSupervisors(emp.getSupervisorId());
    }

    private void selectSpecialtyInStaffCombo(int specialtyId) {
        javax.swing.JComboBox<ClinicalSpecialty> combo = view.getStaffSpecialtyCombo();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == specialtyId) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void handleSaveStaff() {
        view.getStaffWarningLabel().setText(" ");
        String docType = (String) view.getStaffDocTypeCombo().getSelectedItem();
        String docNumber = view.getStaffDocNumberField().getText().trim();
        String name = view.getStaffNameField().getText().trim();
        String phone = view.getStaffPhoneField().getText().trim();
        String hireDateText = view.getStaffHireDateField().getText().trim();
        UserRole role = (UserRole) view.getStaffRoleCombo().getSelectedItem();
        boolean active = view.getStaffActiveCheck().isSelected();

        if (docNumber.isEmpty() || name.isEmpty() || hireDateText.isEmpty()) {
            view.getStaffWarningLabel().setText("Documento, nombre y fecha de ingreso son obligatorios.");
            return;
        }
        if (role == UserRole.ADMINISTRATOR && editingEmployeeId == null) {
            view.getStaffWarningLabel().setText(
                    "Solo puede existir un Administrador en el sistema; no se pueden contratar más administradores.");
            return;
        }
        if (role == UserRole.ADMINISTRATOR && editingEmployeeId != null) {
            Employee currentEditing = userDAO.findById(editingEmployeeId.intValue());
            if (currentEditing == null || currentEditing.getRole() != UserRole.ADMINISTRATOR) {
                view.getStaffWarningLabel().setText(
                        "Solo puede existir un Administrador en el sistema.");
                return;
            }
            if (!active) {
                view.getStaffWarningLabel().setText(
                        "El único Administrador del sistema debe permanecer activo.");
                return;
            }
        }
        LocalDate hireDate = parseDate(hireDateText);
        if (hireDate == null) {
            view.getStaffWarningLabel().setText("Fecha de ingreso inválida. Usa el formato dd/MM/yyyy.");
            return;
        }
        if (hireDate.isAfter(LocalDate.now())) {
            view.getStaffWarningLabel().setText("La fecha de ingreso no puede ser futura.");
            return;
        }

        ClinicalSpecialty selectedSpec = null;
        if (role == UserRole.DOCTOR) {
            selectedSpec = (ClinicalSpecialty) view.getStaffSpecialtyCombo().getSelectedItem();
            if (selectedSpec == null) {
                view.getStaffWarningLabel().setText("Selecciona una especialidad para el médico.");
                return;
            }
        }

        Integer supervisorId = null;
        String supervisorName = null;
        Object supItem = view.getStaffSupervisorCombo().getSelectedItem();
        if (supItem instanceof Employee) {
            Employee sup = (Employee) supItem;
            if (role == UserRole.DOCTOR) {
                if (calculateSeniorityYears(sup.getHireDate()) < 5) {
                    view.getStaffWarningLabel().setText("El supervisor de un médico debe tener mínimo 5 años de antigüedad.");
                    return;
                }
                Doctor supDoctor = findDoctorForEmployeeLocal(sup, doctorDAO.findAll());
                if (supDoctor == null || supDoctor.getSpecialtyId() != selectedSpec.getId()) {
                    view.getStaffWarningLabel().setText("El supervisor debe pertenecer a la misma especialidad.");
                    return;
                }
            }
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
            List<Employee> existingAll = userDAO.findAllEmployees();
            String username = generateUniqueUsername(name, existingAll);
            String email = username + "@saludvital.com";
            String password = docNumber;

            Integer linkedDoctorId = null;
            if (role == UserRole.DOCTOR) {
                Doctor newDoctor = createDoctorRecordForEmployee(
                        docType, docNumber, name, email, phone, active, license, selectedSpec);
                linkedDoctorId = newDoctor.getId();
            }
            Employee emp = new Employee(
                    0, docType, docNumber, name, email, phone, active,
                    username, password, role, supervisorId, supervisorName,
                    role.getDisplayName(), hireDate, linkedDoctorId
            );
            emp.setMedicalLicense(license);
            emp.setWorkShift(shift);
            userDAO.saveEmployee(emp);

            String specName = "";
            if (selectedSpec != null) {
                specName = selectedSpec.getName();
            }
            Window owner = SwingUtilities.getWindowAncestor(view);
            EmployeeCredentialsDialog dialog = new EmployeeCredentialsDialog(owner, emp, specName);
            dialog.setVisible(true);
        } else {
            Employee emp = userDAO.findById(editingEmployeeId);
            if (emp != null) {
                emp.setDocumentType(docType);
                emp.setDocumentNumber(docNumber);
                emp.setName(name);
                emp.setPhone(phone);
                emp.setRole(role);
                emp.setHireDate(hireDate);
                emp.setSupervisorId(supervisorId);
                emp.setSupervisorName(supervisorName);
                emp.setMedicalLicense(license);
                emp.setWorkShift(shift);
                emp.setActive(active);
                if (role == UserRole.DOCTOR) {
                    if (emp.getLinkedDoctorId() == null) {
                        Doctor newDoctor = createDoctorRecordForEmployee(
                                docType, docNumber, name, emp.getEmail(), phone, active, license, selectedSpec);
                        emp.setLinkedDoctorId(newDoctor.getId());
                    } else {
                        Doctor linked = doctorDAO.findById(emp.getLinkedDoctorId());
                        if (linked != null) {
                            linked.setDocumentType(docType);
                            linked.setDocumentNumber(docNumber);
                            linked.setName(name);
                            linked.setPhone(phone);
                            linked.setSpecialtyId(selectedSpec.getId());
                            linked.setSpecialtyName(selectedSpec.getName());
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
                                                 String license, ClinicalSpecialty specialty) {
        int specialtyId = 1;
        String specialtyName = "Medicina General";
        if (specialty != null) {
            specialtyId = specialty.getId();
            specialtyName = specialty.getName();
        }
        String safeLicense = license;
        if (safeLicense == null || safeLicense.trim().isEmpty()) {
            safeLicense = "RM-PEND";
        }
        Doctor doc = new Doctor(0, docType, docNumber, name, email, phone, active,
                specialtyId, specialtyName, safeLicense, "Consultorio General", active);
        return doctorDAO.save(doc);
    }

    private String generateServiceCode(String category, List<AdditionalService> existing) {
        String normalized = normalizeAsciiLower(category).toUpperCase().replaceAll("[^A-Z]", "");
        String prefix = "SRV";
        if (normalized.length() >= 3) {
            prefix = normalized.substring(0, 3);
        } else if (normalized.length() > 0) {
            prefix = normalized;
        }
        Set<String> usedCodes = new LinkedHashSet<String>();
        for (int i = 0; i < existing.size(); i++) {
            if (existing.get(i).getCode() != null) {
                usedCodes.add(existing.get(i).getCode().trim().toUpperCase());
            }
        }
        int num = 1;
        while (true) {
            String candidate = prefix + "-" + String.format("%03d", num);
            if (!usedCodes.contains(candidate)) {
                return candidate;
            }
            num = num + 1;
        }
    }

    private String generateUniqueUsername(String fullName, List<Employee> existing) {
        Set<String> usedUsers = new LinkedHashSet<String>();
        Set<String> usedEmails = new LinkedHashSet<String>();
        for (int i = 0; i < existing.size(); i++) {
            Employee emp = existing.get(i);
            if (emp.getUsername() != null) {
                usedUsers.add(emp.getUsername().trim().toLowerCase());
            }
            if (emp.getEmail() != null) {
                usedEmails.add(emp.getEmail().trim().toLowerCase());
            }
        }

        String cleaned = normalizeAsciiLower(fullName).replaceAll("[^a-z\\s]", " ").trim();
        String[] rawParts = cleaned.split("\\s+");
        List<String> parts = new ArrayList<String>();
        for (int i = 0; i < rawParts.length; i++) {
            String token = rawParts[i];
            if (i == 0 && (token.equals("dr") || token.equals("dra"))) {
                continue;
            }
            if (!token.isEmpty()) {
                parts.add(token);
            }
        }

        String first = "usuario";
        String last = "saludvital";
        if (!parts.isEmpty()) {
            first = parts.get(0);
            if (parts.size() >= 2) {
                last = parts.get(1);
            }
        }

        List<String> candidates = new ArrayList<String>();
        candidates.add(first + "." + last);
        if (parts.size() >= 3) {
            candidates.add(first + "." + parts.get(2));
            candidates.add(first + "." + last + "." + parts.get(2).substring(0, 1));
        }
        if (parts.size() >= 4) {
            candidates.add(first + "." + parts.get(1).substring(0, 1) + parts.get(2));
        }
        String initials = "";
        for (int i = 0; i < parts.size(); i++) {
            initials = initials + parts.get(i).substring(0, 1);
        }
        candidates.add(first + "." + initials);

        for (int i = 0; i < candidates.size(); i++) {
            String cand = candidates.get(i);
            if (!usedUsers.contains(cand) && !usedEmails.contains(cand + "@saludvital.com")) {
                return cand;
            }
        }

        String base = candidates.get(0);
        int suffix = 2;
        while (true) {
            String cand = base + suffix;
            if (!usedUsers.contains(cand) && !usedEmails.contains(cand + "@saludvital.com")) {
                return cand;
            }
            suffix = suffix + 1;
        }
    }

    private String normalizeAsciiLower(String input) {
        if (input == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").toLowerCase();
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
