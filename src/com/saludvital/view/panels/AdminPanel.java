package com.saludvital.view.panels;

import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.Employee;
import com.saludvital.model.UserRole;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.ModuleHeaderPanel;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// Panel principal de administración con 5 subpestañas limpias
public class AdminPanel extends JPanel {

    public static final String TAB_CATALOGS = "CATALOGS";
    public static final String TAB_AGREEMENTS = "AGREEMENTS";
    public static final String TAB_STAFF = "STAFF";
    public static final String TAB_PATIENTS = "PATIENTS";
    public static final String TAB_REPORTS = "REPORTS";

    public static final String CATALOG_CONSULTATION_TYPES = "Tipos de consulta";
    public static final String CATALOG_SPECIALTIES = "Especialidades";
    public static final String CATALOG_SERVICES = "Servicios adicionales";
    public static final String CATALOG_MEDICATIONS = "Medicamentos";

    public static final String NO_SUPERVISOR_OPTION = "Sin supervisor";

    private ModuleHeaderPanel headerPanel;
    private CardLayout adminCardLayout;
    private JPanel adminContainer;
    private ReportsPanel reportsPanel;

    // 1. Catálogos y Tarifas
    private JComboBox<String> catalogSelectorCombo;
    private DefaultTableModel catalogTableModel;
    private JTable catalogTable;
    private JButton catalogEditButton;
    private JButton catalogDeleteButton;
    private JLabel catalogFormTitleLabel;
    private JComboBox<String> catalogCategoryCombo;
    private JButton catalogNewCategoryButton;
    private JTextField catalogNameField;
    private JTextField catalogCostField;
    private JComboBox<ConsultationType> catalogDefaultTypeCombo;
    private JTextField catalogConcentrationField;
    private JComboBox<String> catalogPresentationCombo;
    private JComboBox<String> catalogRouteCombo;
    private JPanel catalogServiceExtraPanel;
    private JPanel catalogSpecialtyExtraPanel;
    private JPanel catalogMedicationExtraPanel;
    private JTextArea catalogDescriptionArea;
    private JCheckBox catalogActiveCheck;
    private JLabel catalogWarningLabel;
    private JButton catalogClearButton;
    private JButton catalogSaveButton;

    // 2. Convenios y Aseguradoras
    private DefaultTableModel agreementTableModel;
    private JTable agreementTable;
    private JButton agreementEditButton;
    private JButton agreementDeleteButton;
    private JTextField agreementNitField;
    private JTextField agreementNameField;
    private JTextField agreementContactField;
    private JTextField agreementDiscountField;
    private JTextField agreementValidUntilField;
    private JButton agreementDateButton;
    private JCheckBox agreementActiveCheck;
    private JLabel agreementWarningLabel;
    private JButton agreementClearButton;
    private JButton agreementSaveButton;

    private DefaultTableModel insurerTableModel;
    private JTable insurerTable;
    private JButton insurerEditButton;
    private JButton insurerDeleteButton;
    private JTextField insurerCodeField;
    private JTextField insurerNameField;
    private JCheckBox insurerActiveCheck;
    private JLabel insurerWarningLabel;
    private JButton insurerClearButton;
    private JButton insurerSaveButton;

    // 3. Personal
    private DefaultTableModel staffTableModel;
    private JTable staffTable;
    private JButton staffEditButton;
    private JButton staffDeleteButton;
    private JComboBox<String> staffDocTypeCombo;
    private JTextField staffDocNumberField;
    private JTextField staffNameField;
    private JTextField staffPhoneField;
    private JTextField staffHireDateField;
    private JButton staffHireDateButton;
    private JLabel staffSeniorityLabel;
    private JLabel staffCredentialsInfoLabel;
    private JComboBox<UserRole> staffRoleCombo;
    private JPanel staffDoctorExtraPanel;
    private JComboBox<ClinicalSpecialty> staffSpecialtyCombo;
    private JTextField staffLicenseField;
    private JPanel staffReceptionExtraPanel;
    private JComboBox<String> staffShiftCombo;
    private JComboBox<Object> staffSupervisorCombo;
    private JCheckBox staffActiveCheck;
    private JLabel staffWarningLabel;
    private JButton staffClearButton;
    private JButton staffSaveButton;

    // 4. Pacientes
    private JTextField patientSearchField;
    private JButton patientSearchButton;
    private JButton patientClearSearchButton;
    private JButton patientEditButton;
    private JButton patientNewButton;
    private JLabel patientCountLabel;
    private DefaultTableModel patientTableModel;
    private JTable patientTable;

    public AdminPanel() {
        this.reportsPanel = new ReportsPanel();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UiStyleHelper.BG_APP);

        headerPanel = new ModuleHeaderPanel("Carlos Méndez", "Administrador");
        add(headerPanel, BorderLayout.NORTH);

        adminCardLayout = new CardLayout();
        adminContainer = new JPanel(adminCardLayout);
        adminContainer.setBackground(UiStyleHelper.BG_APP);

        adminContainer.add(buildCatalogsTab(), TAB_CATALOGS);
        adminContainer.add(buildAgreementsTab(), TAB_AGREEMENTS);
        adminContainer.add(buildStaffTab(), TAB_STAFF);
        adminContainer.add(buildPatientsTab(), TAB_PATIENTS);
        adminContainer.add(reportsPanel, TAB_REPORTS);

        add(adminContainer, BorderLayout.CENTER);
    }

    // --- 1. Catálogos y Tarifas ---

    private JPanel buildCatalogsTab() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        RoundedPanel topBar = UiStyleHelper.createCardPanel(16);
        topBar.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 10));

        JLabel title = new JLabel("Catálogos y Tarifas");
        title.setFont(ResourceManager.getBoldFont(22f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        catalogSelectorCombo = new JComboBox<String>(new String[]{
            CATALOG_CONSULTATION_TYPES,
            CATALOG_SPECIALTIES,
            CATALOG_SERVICES,
            CATALOG_MEDICATIONS
        });
        UiStyleHelper.stylePillComboBox(catalogSelectorCombo);
        catalogSelectorCombo.setPreferredSize(new Dimension(220, 36));

        topBar.add(title);
        topBar.add(createFieldLabel("Ver catálogo:"));
        topBar.add(catalogSelectorCombo);

        JPanel twoCols = new JPanel(new GridBagLayout());
        twoCols.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        // Izquierda: tabla
        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        tableCard.setPreferredSize(new Dimension(0, 0));

        catalogTableModel = createReadOnlyModel(
                new String[]{"ID", "Nombre", "Costo", "Descripción", "Estado"});
        catalogTable = new JTable(catalogTableModel);
        UiStyleHelper.styleCleanTable(catalogTable);
        catalogTable.setRowHeight(40);
        catalogTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catalogTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        catalogTable.getColumnModel().getColumn(1).setPreferredWidth(165);
        catalogTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        catalogTable.getColumnModel().getColumn(3).setPreferredWidth(235);
        catalogTable.getColumnModel().getColumn(4).setPreferredWidth(80);

        JScrollPane scroll = new JScrollPane(catalogTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tableActions.setOpaque(false);
        catalogEditButton = new JButton("Editar");
        UiStyleHelper.styleSecondaryButton(catalogEditButton);
        catalogEditButton.setPreferredSize(new Dimension(110, 36));

        catalogDeleteButton = new JButton("Eliminar");
        UiStyleHelper.styleDangerButton(catalogDeleteButton);
        catalogDeleteButton.setPreferredSize(new Dimension(110, 36));

        tableActions.add(catalogEditButton);
        tableActions.add(catalogDeleteButton);

        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(tableActions, BorderLayout.SOUTH);

        // Derecha: formulario
        RoundedPanel formCard = UiStyleHelper.createCardPanel(18);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        formCard.setPreferredSize(new Dimension(0, 0));

        catalogFormTitleLabel = new JLabel("Nuevo / Editar registro");
        catalogFormTitleLabel.setFont(ResourceManager.getBoldFont(18f));
        catalogFormTitleLabel.setForeground(UiStyleHelper.PRIMARY_TEAL);
        catalogFormTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        catalogCategoryCombo = new JComboBox<String>();
        UiStyleHelper.stylePillComboBox(catalogCategoryCombo);
        catalogNewCategoryButton = new JButton("Nueva");
        UiStyleHelper.styleSecondaryButton(catalogNewCategoryButton);
        catalogNewCategoryButton.setPreferredSize(new Dimension(88, 36));
        catalogNewCategoryButton.setToolTipText("Crear una nueva categoría de servicio");

        JPanel categoryRow = new JPanel(new BorderLayout(6, 0));
        categoryRow.setOpaque(false);
        categoryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        categoryRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryRow.add(catalogCategoryCombo, BorderLayout.CENTER);
        categoryRow.add(catalogNewCategoryButton, BorderLayout.EAST);

        catalogNameField = new JTextField();
        UiStyleHelper.stylePillTextField(catalogNameField, "Nombre del registro");
        catalogCostField = new JTextField();
        UiStyleHelper.stylePillTextField(catalogCostField, "Ej. 45000");

        catalogDefaultTypeCombo = new JComboBox<ConsultationType>();
        UiStyleHelper.stylePillComboBox(catalogDefaultTypeCombo);

        catalogConcentrationField = new JTextField();
        UiStyleHelper.stylePillTextField(catalogConcentrationField, "Ej. 400 mg");
        catalogPresentationCombo = new JComboBox<String>(new String[]{
            "Tableta", "Cápsula", "Jarabe", "Suspensión", "Ampolla",
            "Inhalador", "Crema / Pomada", "Gotas", "Sobres"
        });
        UiStyleHelper.stylePillComboBox(catalogPresentationCombo);
        catalogRouteCombo = new JComboBox<String>(new String[]{
            "Oral", "Intramuscular", "Intravenosa", "Subcutánea", "Tópica",
            "Inhalatoria", "Oftálmica", "Ótica", "Sublingual"
        });
        UiStyleHelper.stylePillComboBox(catalogRouteCombo);

        catalogServiceExtraPanel = new JPanel();
        catalogServiceExtraPanel.setLayout(new BoxLayout(catalogServiceExtraPanel, BoxLayout.Y_AXIS));
        catalogServiceExtraPanel.setOpaque(false);
        catalogServiceExtraPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel catLbl = createFieldLabel("Categoría (servicio) *");
        catLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        catalogServiceExtraPanel.add(catLbl);
        catalogServiceExtraPanel.add(Box.createVerticalStrut(3));
        catalogServiceExtraPanel.add(categoryRow);
        catalogServiceExtraPanel.add(Box.createVerticalStrut(8));

        catalogSpecialtyExtraPanel = new JPanel();
        catalogSpecialtyExtraPanel.setLayout(new BoxLayout(catalogSpecialtyExtraPanel, BoxLayout.Y_AXIS));
        catalogSpecialtyExtraPanel.setOpaque(false);
        catalogSpecialtyExtraPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        addStackedField(catalogSpecialtyExtraPanel, "Tipo consulta base", catalogDefaultTypeCombo);

        catalogMedicationExtraPanel = new JPanel();
        catalogMedicationExtraPanel.setLayout(new BoxLayout(catalogMedicationExtraPanel, BoxLayout.Y_AXIS));
        catalogMedicationExtraPanel.setOpaque(false);
        catalogMedicationExtraPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        addStackedField(catalogMedicationExtraPanel, "Concentración *", catalogConcentrationField);
        addStackedField(catalogMedicationExtraPanel, "Presentación *", catalogPresentationCombo);
        addStackedField(catalogMedicationExtraPanel, "Vía de administración *", catalogRouteCombo);

        catalogDescriptionArea = new JTextArea(3, 25);
        catalogDescriptionArea.setFont(ResourceManager.getRegularFont(14f));
        catalogDescriptionArea.setLineWrap(true);
        catalogDescriptionArea.setWrapStyleWord(true);
        catalogDescriptionArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane descScroll = new JScrollPane(catalogDescriptionArea);
        descScroll.setBorder(BorderFactory.createLineBorder(UiStyleHelper.BORDER_SOFT, 1));
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        catalogActiveCheck = new JCheckBox("Activo", true);
        catalogActiveCheck.setFont(ResourceManager.getRegularFont(14f));
        catalogActiveCheck.setOpaque(false);
        catalogActiveCheck.setAlignmentX(Component.LEFT_ALIGNMENT);

        catalogWarningLabel = new JLabel(" ");
        catalogWarningLabel.setFont(ResourceManager.getBoldFont(12f));
        catalogWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        catalogWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel formBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        formBtns.setOpaque(false);
        formBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        catalogClearButton = new JButton("Limpiar");
        UiStyleHelper.styleSecondaryButton(catalogClearButton);
        catalogClearButton.setPreferredSize(new Dimension(110, 36));
        catalogSaveButton = new JButton("Guardar cambios");
        UiStyleHelper.stylePrimaryButton(catalogSaveButton);
        catalogSaveButton.setPreferredSize(new Dimension(160, 36));
        formBtns.add(catalogClearButton);
        formBtns.add(catalogSaveButton);

        formCard.add(catalogFormTitleLabel);
        formCard.add(Box.createVerticalStrut(10));
        addStackedField(formCard, "Nombre *", catalogNameField);
        addStackedField(formCard, "Costo ($) *", catalogCostField);
        formCard.add(catalogServiceExtraPanel);
        formCard.add(catalogSpecialtyExtraPanel);
        formCard.add(catalogMedicationExtraPanel);
        JLabel descLbl = createFieldLabel("Descripción");
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(descLbl);
        formCard.add(Box.createVerticalStrut(3));
        formCard.add(descScroll);
        formCard.add(Box.createVerticalStrut(6));
        formCard.add(catalogActiveCheck);
        formCard.add(catalogWarningLabel);
        formCard.add(Box.createVerticalGlue());
        formCard.add(formBtns);

        gbc.gridx = 0;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(0, 0, 0, 14);
        twoCols.add(tableCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(0, 0, 0, 0);
        twoCols.add(formCard, gbc);

        root.add(topBar, BorderLayout.NORTH);
        root.add(twoCols, BorderLayout.CENTER);
        return root;
    }

    // --- 2. Convenios y Aseguradoras ---

    private JPanel buildAgreementsTab() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        GridBagConstraints rgbc = new GridBagConstraints();
        rgbc.gridx = 0;
        rgbc.weightx = 1.0;
        rgbc.fill = GridBagConstraints.BOTH;

        JPanel agreementsSection = buildAgreementsUpperSection();
        agreementsSection.setPreferredSize(new Dimension(0, 0));
        rgbc.gridy = 0;
        rgbc.weighty = 0.58;
        rgbc.insets = new Insets(0, 0, 12, 0);
        root.add(agreementsSection, rgbc);

        JPanel insurersSection = buildInsurersLowerSection();
        insurersSection.setPreferredSize(new Dimension(0, 0));
        rgbc.gridy = 1;
        rgbc.weighty = 0.42;
        rgbc.insets = new Insets(0, 0, 0, 0);
        root.add(insurersSection, rgbc);

        return root;
    }

    private JPanel buildAgreementsUpperSection() {
        JPanel section = new JPanel(new GridBagLayout());
        section.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        // Tabla convenios
        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 8));
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        tableCard.setPreferredSize(new Dimension(0, 0));

        JLabel title = new JLabel("Empresas de convenio");
        title.setFont(ResourceManager.getBoldFont(19f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        agreementTableModel = createReadOnlyModel(
                new String[]{"NIT", "Razón social", "Contacto", "% Desc.", "Vigencia", "Estado"});
        agreementTable = new JTable(agreementTableModel);
        UiStyleHelper.styleCleanTable(agreementTable);
        agreementTable.setRowHeight(36);
        agreementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(agreementTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        agreementEditButton = new JButton("Editar");
        UiStyleHelper.styleSecondaryButton(agreementEditButton);
        agreementEditButton.setPreferredSize(new Dimension(105, 32));
        agreementDeleteButton = new JButton("Eliminar");
        UiStyleHelper.styleDangerButton(agreementDeleteButton);
        agreementDeleteButton.setPreferredSize(new Dimension(105, 32));
        btns.add(agreementEditButton);
        btns.add(agreementDeleteButton);

        tableCard.add(title, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(btns, BorderLayout.SOUTH);

        // Formulario lateral convenios
        RoundedPanel formCard = UiStyleHelper.createCardPanel(18);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        formCard.setPreferredSize(new Dimension(0, 0));

        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(3, 4, 2, 4);
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.anchor = GridBagConstraints.WEST;

        agreementNitField = new JTextField();
        UiStyleHelper.stylePillTextField(agreementNitField, "900123456-1");
        agreementNameField = new JTextField();
        UiStyleHelper.stylePillTextField(agreementNameField, "Razón social");
        agreementContactField = new JTextField();
        UiStyleHelper.stylePillTextField(agreementContactField, "Correo / Teléfono");
        agreementDiscountField = new JTextField();
        UiStyleHelper.stylePillTextField(agreementDiscountField, "0 - 100");
        agreementValidUntilField = new JTextField();
        UiStyleHelper.stylePillTextField(agreementValidUntilField, "dd/MM/yyyy");
        agreementDateButton = new JButton(ResourceManager.loadIcon("calendario.png", 20, 20));
        UiStyleHelper.styleSecondaryButton(agreementDateButton);
        agreementDateButton.setPreferredSize(new Dimension(40, 32));
        agreementDateButton.setMargin(new Insets(0, 0, 0, 0));

        JPanel dateRow = new JPanel(new BorderLayout(4, 0));
        dateRow.setOpaque(false);
        dateRow.add(agreementValidUntilField, BorderLayout.CENTER);
        dateRow.add(agreementDateButton, BorderLayout.EAST);

        agreementActiveCheck = new JCheckBox("Activo", true);
        agreementActiveCheck.setFont(ResourceManager.getRegularFont(13f));
        agreementActiveCheck.setOpaque(false);

        agreementWarningLabel = new JLabel(" ");
        agreementWarningLabel.setFont(ResourceManager.getBoldFont(12f));
        agreementWarningLabel.setForeground(UiStyleHelper.DANGER_RED);

        addGridField(formCard, fgbc, 0, 0, "NIT *", agreementNitField, 0.45);
        addGridField(formCard, fgbc, 1, 0, "% Descuento *", agreementDiscountField, 0.55);
        fgbc.gridwidth = 2;
        addGridField(formCard, fgbc, 0, 2, "Razón social *", agreementNameField, 1.0);
        addGridField(formCard, fgbc, 0, 4, "Contacto", agreementContactField, 1.0);
        fgbc.gridwidth = 1;
        addGridField(formCard, fgbc, 0, 6, "Vigencia (dd/MM/yyyy)", dateRow, 0.65);

        fgbc.gridx = 1;
        fgbc.gridy = 7;
        fgbc.weightx = 0.35;
        formCard.add(agreementActiveCheck, fgbc);

        fgbc.gridx = 0;
        fgbc.gridy = 8;
        fgbc.gridwidth = 2;
        formCard.add(agreementWarningLabel, fgbc);

        JPanel fbtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fbtns.setOpaque(false);
        agreementClearButton = new JButton("Limpiar");
        UiStyleHelper.styleSecondaryButton(agreementClearButton);
        agreementClearButton.setPreferredSize(new Dimension(100, 32));
        agreementSaveButton = new JButton("Guardar");
        UiStyleHelper.stylePrimaryButton(agreementSaveButton);
        agreementSaveButton.setPreferredSize(new Dimension(115, 32));
        fbtns.add(agreementClearButton);
        fbtns.add(agreementSaveButton);

        fgbc.gridy = 9;
        formCard.add(fbtns, fgbc);

        gbc.gridx = 0;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(0, 0, 0, 14);
        section.add(tableCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(0, 0, 0, 0);
        section.add(formCard, gbc);
        return section;
    }

    private JPanel buildInsurersLowerSection() {
        JPanel section = new JPanel(new GridBagLayout());
        section.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 8));
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        tableCard.setPreferredSize(new Dimension(0, 0));

        JLabel title = new JLabel("Aseguradoras / EPS");
        title.setFont(ResourceManager.getBoldFont(18f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        insurerTableModel = createReadOnlyModel(new String[]{"Código", "Nombre", "Estado"});
        insurerTable = new JTable(insurerTableModel);
        UiStyleHelper.styleCleanTable(insurerTable);
        insurerTable.setRowHeight(34);
        insurerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(insurerTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        insurerEditButton = new JButton("Editar");
        UiStyleHelper.styleSecondaryButton(insurerEditButton);
        insurerEditButton.setPreferredSize(new Dimension(105, 32));
        insurerDeleteButton = new JButton("Eliminar");
        UiStyleHelper.styleDangerButton(insurerDeleteButton);
        insurerDeleteButton.setPreferredSize(new Dimension(105, 32));
        btns.add(insurerEditButton);
        btns.add(insurerDeleteButton);

        tableCard.add(title, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(btns, BorderLayout.SOUTH);

        RoundedPanel formCard = UiStyleHelper.createCardPanel(18);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        formCard.setPreferredSize(new Dimension(0, 0));

        insurerCodeField = new JTextField();
        UiStyleHelper.stylePillTextField(insurerCodeField, "Ej. EPS-COMP");
        insurerNameField = new JTextField();
        UiStyleHelper.stylePillTextField(insurerNameField, "Nombre aseguradora / EPS");
        insurerActiveCheck = new JCheckBox("Activa", true);
        insurerActiveCheck.setFont(ResourceManager.getRegularFont(13f));
        insurerActiveCheck.setOpaque(false);
        insurerActiveCheck.setAlignmentX(Component.LEFT_ALIGNMENT);

        insurerWarningLabel = new JLabel(" ");
        insurerWarningLabel.setFont(ResourceManager.getBoldFont(12f));
        insurerWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        insurerWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel fbtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fbtns.setOpaque(false);
        fbtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        insurerClearButton = new JButton("Limpiar");
        UiStyleHelper.styleSecondaryButton(insurerClearButton);
        insurerClearButton.setPreferredSize(new Dimension(100, 32));
        insurerSaveButton = new JButton("Guardar");
        UiStyleHelper.stylePrimaryButton(insurerSaveButton);
        insurerSaveButton.setPreferredSize(new Dimension(115, 32));
        fbtns.add(insurerClearButton);
        fbtns.add(insurerSaveButton);

        addStackedField(formCard, "Código *", insurerCodeField);
        addStackedField(formCard, "Nombre *", insurerNameField);
        formCard.add(insurerActiveCheck);
        formCard.add(insurerWarningLabel);
        formCard.add(Box.createVerticalGlue());
        formCard.add(fbtns);

        gbc.gridx = 0;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(0, 0, 0, 14);
        section.add(tableCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(0, 0, 0, 0);
        section.add(formCard, gbc);
        return section;
    }

    // --- 3. Personal ---

    private JPanel buildStaffTab() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        tableCard.setPreferredSize(new Dimension(0, 0));

        JLabel title = new JLabel("Personal registrado");
        title.setFont(ResourceManager.getBoldFont(22f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        staffTableModel = createReadOnlyModel(
                new String[]{"Documento", "Nombre", "Usuario", "Rol", "Antigüedad", "Supervisor", "Detalle", "Estado"});
        staffTable = new JTable(staffTableModel);
        UiStyleHelper.styleCleanTable(staffTable);
        staffTable.setRowHeight(38);
        staffTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(staffTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        staffEditButton = new JButton("Editar");
        UiStyleHelper.styleSecondaryButton(staffEditButton);
        staffEditButton.setPreferredSize(new Dimension(110, 34));
        staffDeleteButton = new JButton("Eliminar");
        UiStyleHelper.styleDangerButton(staffDeleteButton);
        staffDeleteButton.setPreferredSize(new Dimension(110, 34));
        btns.add(staffEditButton);
        btns.add(staffDeleteButton);

        tableCard.add(title, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(btns, BorderLayout.SOUTH);

        // Formulario lateral de empleado
        RoundedPanel formCard = UiStyleHelper.createCardPanel(18);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        formCard.setPreferredSize(new Dimension(0, 0));

        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(3, 4, 2, 4);
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.anchor = GridBagConstraints.WEST;

        staffDocTypeCombo = new JComboBox<String>(new String[]{"CC", "CE", "Pasaporte"});
        UiStyleHelper.stylePillComboBox(staffDocTypeCombo);
        staffDocNumberField = new JTextField();
        UiStyleHelper.stylePillTextField(staffDocNumberField, "Número doc.");
        staffNameField = new JTextField();
        UiStyleHelper.stylePillTextField(staffNameField, "Nombre completo");
        staffPhoneField = new JTextField();
        UiStyleHelper.stylePillTextField(staffPhoneField, "Teléfono");

        staffHireDateField = new JTextField();
        UiStyleHelper.stylePillTextField(staffHireDateField, "dd/MM/yyyy");
        staffHireDateButton = new JButton(ResourceManager.loadIcon("calendario.png", 18, 18));
        UiStyleHelper.styleSecondaryButton(staffHireDateButton);
        staffHireDateButton.setPreferredSize(new Dimension(42, 36));
        staffHireDateButton.setMargin(new Insets(0, 0, 0, 0));
        JPanel hireDateRow = new JPanel(new BorderLayout(4, 0));
        hireDateRow.setOpaque(false);
        hireDateRow.add(staffHireDateField, BorderLayout.CENTER);
        hireDateRow.add(staffHireDateButton, BorderLayout.EAST);

        staffSeniorityLabel = new JLabel("Antigüedad: 0 años");
        staffSeniorityLabel.setFont(ResourceManager.getBoldFont(12f));
        staffSeniorityLabel.setForeground(UiStyleHelper.PRIMARY_TEAL_HOVER);

        staffCredentialsInfoLabel = new JLabel(
                "<html>Usuario, correo y clave inicial (cédula) se generan automáticamente.</html>");
        staffCredentialsInfoLabel.setFont(ResourceManager.getRegularFont(12f));
        staffCredentialsInfoLabel.setForeground(UiStyleHelper.TEXT_MUTED);

        staffRoleCombo = new JComboBox<UserRole>(new UserRole[]{
            UserRole.ADMINISTRATOR,
            UserRole.DIRECTOR,
            UserRole.RECEPTIONIST,
            UserRole.DOCTOR
        });
        UiStyleHelper.stylePillComboBox(staffRoleCombo);

        staffSpecialtyCombo = new JComboBox<ClinicalSpecialty>();
        UiStyleHelper.stylePillComboBox(staffSpecialtyCombo);
        staffLicenseField = new JTextField();
        UiStyleHelper.stylePillTextField(staffLicenseField, "Ej. RM-10421");

        staffDoctorExtraPanel = new JPanel(new GridBagLayout());
        staffDoctorExtraPanel.setOpaque(false);
        GridBagConstraints dgbc = new GridBagConstraints();
        dgbc.insets = new Insets(2, 0, 2, 6);
        dgbc.fill = GridBagConstraints.HORIZONTAL;
        dgbc.anchor = GridBagConstraints.WEST;
        addGridField(staffDoctorExtraPanel, dgbc, 0, 0, "Especialidad (Médico) *", staffSpecialtyCombo, 0.55);
        dgbc.insets = new Insets(2, 6, 2, 0);
        addGridField(staffDoctorExtraPanel, dgbc, 1, 0, "Tarjeta prof. (Médico)", staffLicenseField, 0.45);

        staffShiftCombo = new JComboBox<String>(new String[]{"Mañana", "Tarde", "Completo"});
        UiStyleHelper.stylePillComboBox(staffShiftCombo);
        staffReceptionExtraPanel = new JPanel(new GridBagLayout());
        staffReceptionExtraPanel.setOpaque(false);
        GridBagConstraints rgbc = new GridBagConstraints();
        rgbc.insets = new Insets(2, 0, 2, 0);
        rgbc.fill = GridBagConstraints.HORIZONTAL;
        rgbc.anchor = GridBagConstraints.WEST;
        addGridField(staffReceptionExtraPanel, rgbc, 0, 0, "Turno (Recepción)", staffShiftCombo, 1.0);

        staffSupervisorCombo = new JComboBox<Object>();
        staffSupervisorCombo.addItem(NO_SUPERVISOR_OPTION);
        UiStyleHelper.stylePillComboBox(staffSupervisorCombo);

        staffActiveCheck = new JCheckBox("Activo", true);
        staffActiveCheck.setFont(ResourceManager.getRegularFont(13f));
        staffActiveCheck.setOpaque(false);

        staffWarningLabel = new JLabel(" ");
        staffWarningLabel.setFont(ResourceManager.getBoldFont(12f));
        staffWarningLabel.setForeground(UiStyleHelper.DANGER_RED);

        addGridField(formCard, fgbc, 0, 0, "Tipo doc.", staffDocTypeCombo, 0.35);
        addGridField(formCard, fgbc, 1, 0, "Documento *", staffDocNumberField, 0.65);
        fgbc.gridwidth = 2;
        addGridField(formCard, fgbc, 0, 2, "Nombre completo *", staffNameField, 1.0);
        fgbc.gridwidth = 1;
        addGridField(formCard, fgbc, 0, 4, "Teléfono", staffPhoneField, 0.45);
        addGridField(formCard, fgbc, 1, 4, "Fecha ingreso *", hireDateRow, 0.55);

        fgbc.gridx = 0;
        fgbc.gridy = 6;
        fgbc.gridwidth = 2;
        formCard.add(staffSeniorityLabel, fgbc);

        fgbc.gridwidth = 1;
        addGridField(formCard, fgbc, 0, 7, "Rol *", staffRoleCombo, 0.48);
        addGridField(formCard, fgbc, 1, 7, "Supervisor", staffSupervisorCombo, 0.52);

        fgbc.gridx = 0;
        fgbc.gridy = 9;
        fgbc.gridwidth = 2;
        formCard.add(staffDoctorExtraPanel, fgbc);

        fgbc.gridy = 10;
        formCard.add(staffReceptionExtraPanel, fgbc);

        fgbc.gridy = 11;
        formCard.add(staffCredentialsInfoLabel, fgbc);

        fgbc.gridy = 12;
        formCard.add(staffActiveCheck, fgbc);

        fgbc.gridy = 13;
        formCard.add(staffWarningLabel, fgbc);

        JPanel fbtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fbtns.setOpaque(false);
        staffClearButton = new JButton("Limpiar");
        UiStyleHelper.styleSecondaryButton(staffClearButton);
        staffClearButton.setPreferredSize(new Dimension(105, 34));
        staffSaveButton = new JButton("Guardar");
        UiStyleHelper.stylePrimaryButton(staffSaveButton);
        staffSaveButton.setPreferredSize(new Dimension(125, 34));
        fbtns.add(staffClearButton);
        fbtns.add(staffSaveButton);

        fgbc.gridy = 14;
        formCard.add(fbtns, fgbc);

        gbc.gridx = 0;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 14);
        root.add(tableCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 0);
        root.add(formCard, gbc);
        return root;
    }

    // --- 4. Pacientes ---

    private JPanel buildPatientsTab() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiStyleHelper.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);

        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTools.setOpaque(false);

        JLabel title = new JLabel("Pacientes");
        title.setFont(ResourceManager.getBoldFont(22f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        patientCountLabel = new JLabel("(0 pacientes)");
        patientCountLabel.setFont(ResourceManager.getRegularFont(14f));
        patientCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);

        patientSearchField = new JTextField();
        UiStyleHelper.stylePillTextField(patientSearchField, "Buscar por nombre o documento");
        patientSearchField.setPreferredSize(new Dimension(250, 36));

        patientSearchButton = new JButton("Buscar");
        UiStyleHelper.styleSecondaryButton(patientSearchButton);
        patientSearchButton.setPreferredSize(new Dimension(95, 36));

        patientClearSearchButton = new JButton("Limpiar");
        UiStyleHelper.styleSecondaryButton(patientClearSearchButton);
        patientClearSearchButton.setPreferredSize(new Dimension(95, 36));

        leftTools.add(title);
        leftTools.add(patientCountLabel);
        leftTools.add(patientSearchField);
        leftTools.add(patientSearchButton);
        leftTools.add(patientClearSearchButton);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setOpaque(false);
        patientEditButton = new JButton("Editar");
        UiStyleHelper.styleSecondaryButton(patientEditButton);
        patientEditButton.setPreferredSize(new Dimension(105, 36));

        patientNewButton = new JButton("Nuevo paciente");
        UiStyleHelper.stylePrimaryButton(patientNewButton);
        patientNewButton.setPreferredSize(new Dimension(150, 36));

        rightTools.add(patientEditButton);
        rightTools.add(patientNewButton);

        topRow.add(leftTools, BorderLayout.WEST);
        topRow.add(rightTools, BorderLayout.EAST);

        patientTableModel = createReadOnlyModel(
                new String[]{"Documento", "Nombre", "Edad", "Teléfono", "Correo", "Categoría", "Detalle"});
        patientTable = new JTable(patientTableModel);
        UiStyleHelper.styleCleanTable(patientTable);
        patientTable.setRowHeight(40);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(patientTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        card.add(topRow, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);
        return root;
    }

    private void addStackedField(JPanel panel, String labelText, Component field) {
        JLabel label = createFieldLabel(labelText);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (field instanceof JTextField || field instanceof JComboBox) {
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            field.setPreferredSize(new Dimension(220, 34));
        }
        if (field instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) field).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        panel.add(label);
        panel.add(Box.createVerticalStrut(2));
        panel.add(field);
        panel.add(Box.createVerticalStrut(6));
    }

    private void addGridField(JPanel panel, GridBagConstraints gbc, int col, int labelRow,
                              String labelText, Component input, double weightX) {
        gbc.gridx = col;
        gbc.gridy = labelRow;
        gbc.weightx = weightX;
        panel.add(createFieldLabel(labelText), gbc);
        gbc.gridy = labelRow + 1;
        if (input instanceof JTextField || input instanceof JComboBox) {
            input.setPreferredSize(new Dimension(120, 32));
        }
        panel.add(input, gbc);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ResourceManager.getBoldFont(12f));
        label.setForeground(UiStyleHelper.TEXT_DARK);
        return label;
    }

    private DefaultTableModel createReadOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // --- Métodos expuestos para AdminController ---

    public ModuleHeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public ReportsPanel getReportsPanel() {
        return reportsPanel;
    }

    public void showAdminTab(String tabId) {
        adminCardLayout.show(adminContainer, tabId);
        headerPanel.setActiveTab(tabId);
    }

    public void loadConsultationTypesIntoCombo(List<ConsultationType> types) {
        catalogDefaultTypeCombo.removeAllItems();
        if (types != null) {
            for (int i = 0; i < types.size(); i++) {
                catalogDefaultTypeCombo.addItem(types.get(i));
            }
        }
    }

    public void loadServiceCategories(List<String> categories, String selectedCategory) {
        catalogCategoryCombo.removeAllItems();
        if (categories != null) {
            for (int i = 0; i < categories.size(); i++) {
                catalogCategoryCombo.addItem(categories.get(i));
            }
        }
        if (selectedCategory != null && !selectedCategory.trim().isEmpty()) {
            catalogCategoryCombo.setSelectedItem(selectedCategory);
        } else if (catalogCategoryCombo.getItemCount() > 0) {
            catalogCategoryCombo.setSelectedIndex(0);
        }
    }

    public void loadSpecialtiesIntoStaffCombo(List<ClinicalSpecialty> specialties) {
        staffSpecialtyCombo.removeAllItems();
        if (specialties != null) {
            for (int i = 0; i < specialties.size(); i++) {
                ClinicalSpecialty spec = specialties.get(i);
                if (spec.isActive()) {
                    staffSpecialtyCombo.addItem(spec);
                }
            }
        }
    }

    public void loadSupervisorsIntoCombo(List<Employee> employees, Integer excludeEmployeeId) {
        staffSupervisorCombo.removeAllItems();
        staffSupervisorCombo.addItem(NO_SUPERVISOR_OPTION);
        if (employees != null) {
            for (int i = 0; i < employees.size(); i++) {
                Employee emp = employees.get(i);
                if (excludeEmployeeId == null || emp.getId() != excludeEmployeeId.intValue()) {
                    staffSupervisorCombo.addItem(emp);
                }
            }
        }
        staffSupervisorCombo.setSelectedIndex(0);
    }

    public JComboBox<String> getCatalogSelectorCombo() {
        return catalogSelectorCombo;
    }

    public DefaultTableModel getCatalogTableModel() {
        return catalogTableModel;
    }

    public JTable getCatalogTable() {
        return catalogTable;
    }

    public JButton getCatalogEditButton() {
        return catalogEditButton;
    }

    public JButton getCatalogDeleteButton() {
        return catalogDeleteButton;
    }

    public JLabel getCatalogFormTitleLabel() {
        return catalogFormTitleLabel;
    }

    public JComboBox<String> getCatalogCategoryCombo() {
        return catalogCategoryCombo;
    }

    public JButton getCatalogNewCategoryButton() {
        return catalogNewCategoryButton;
    }

    public JTextField getCatalogNameField() {
        return catalogNameField;
    }

    public JTextField getCatalogCostField() {
        return catalogCostField;
    }

    public JComboBox<ConsultationType> getCatalogDefaultTypeCombo() {
        return catalogDefaultTypeCombo;
    }

    public JTextField getCatalogConcentrationField() {
        return catalogConcentrationField;
    }

    public JComboBox<String> getCatalogPresentationCombo() {
        return catalogPresentationCombo;
    }

    public JComboBox<String> getCatalogRouteCombo() {
        return catalogRouteCombo;
    }

    public JPanel getCatalogServiceExtraPanel() {
        return catalogServiceExtraPanel;
    }

    public JPanel getCatalogSpecialtyExtraPanel() {
        return catalogSpecialtyExtraPanel;
    }

    public JPanel getCatalogMedicationExtraPanel() {
        return catalogMedicationExtraPanel;
    }

    public JTextArea getCatalogDescriptionArea() {
        return catalogDescriptionArea;
    }

    public JCheckBox getCatalogActiveCheck() {
        return catalogActiveCheck;
    }

    public JLabel getCatalogWarningLabel() {
        return catalogWarningLabel;
    }

    public JButton getCatalogClearButton() {
        return catalogClearButton;
    }

    public JButton getCatalogSaveButton() {
        return catalogSaveButton;
    }

    public DefaultTableModel getAgreementTableModel() {
        return agreementTableModel;
    }

    public JTable getAgreementTable() {
        return agreementTable;
    }

    public JButton getAgreementEditButton() {
        return agreementEditButton;
    }

    public JButton getAgreementDeleteButton() {
        return agreementDeleteButton;
    }

    public JTextField getAgreementNitField() {
        return agreementNitField;
    }

    public JTextField getAgreementNameField() {
        return agreementNameField;
    }

    public JTextField getAgreementContactField() {
        return agreementContactField;
    }

    public JTextField getAgreementDiscountField() {
        return agreementDiscountField;
    }

    public JTextField getAgreementValidUntilField() {
        return agreementValidUntilField;
    }

    public JButton getAgreementDateButton() {
        return agreementDateButton;
    }

    public JCheckBox getAgreementActiveCheck() {
        return agreementActiveCheck;
    }

    public JLabel getAgreementWarningLabel() {
        return agreementWarningLabel;
    }

    public JButton getAgreementClearButton() {
        return agreementClearButton;
    }

    public JButton getAgreementSaveButton() {
        return agreementSaveButton;
    }

    public DefaultTableModel getInsurerTableModel() {
        return insurerTableModel;
    }

    public JTable getInsurerTable() {
        return insurerTable;
    }

    public JButton getInsurerEditButton() {
        return insurerEditButton;
    }

    public JButton getInsurerDeleteButton() {
        return insurerDeleteButton;
    }

    public JTextField getInsurerCodeField() {
        return insurerCodeField;
    }

    public JTextField getInsurerNameField() {
        return insurerNameField;
    }

    public JCheckBox getInsurerActiveCheck() {
        return insurerActiveCheck;
    }

    public JLabel getInsurerWarningLabel() {
        return insurerWarningLabel;
    }

    public JButton getInsurerClearButton() {
        return insurerClearButton;
    }

    public JButton getInsurerSaveButton() {
        return insurerSaveButton;
    }

    public DefaultTableModel getStaffTableModel() {
        return staffTableModel;
    }

    public JTable getStaffTable() {
        return staffTable;
    }

    public JButton getStaffEditButton() {
        return staffEditButton;
    }

    public JButton getStaffDeleteButton() {
        return staffDeleteButton;
    }

    public JComboBox<String> getStaffDocTypeCombo() {
        return staffDocTypeCombo;
    }

    public JTextField getStaffDocNumberField() {
        return staffDocNumberField;
    }

    public JTextField getStaffNameField() {
        return staffNameField;
    }

    public JTextField getStaffPhoneField() {
        return staffPhoneField;
    }

    public JTextField getStaffHireDateField() {
        return staffHireDateField;
    }

    public JButton getStaffHireDateButton() {
        return staffHireDateButton;
    }

    public JLabel getStaffSeniorityLabel() {
        return staffSeniorityLabel;
    }

    public JLabel getStaffCredentialsInfoLabel() {
        return staffCredentialsInfoLabel;
    }

    public JComboBox<UserRole> getStaffRoleCombo() {
        return staffRoleCombo;
    }

    public JPanel getStaffDoctorExtraPanel() {
        return staffDoctorExtraPanel;
    }

    public JComboBox<ClinicalSpecialty> getStaffSpecialtyCombo() {
        return staffSpecialtyCombo;
    }

    public JTextField getStaffLicenseField() {
        return staffLicenseField;
    }

    public JPanel getStaffReceptionExtraPanel() {
        return staffReceptionExtraPanel;
    }

    public JComboBox<String> getStaffShiftCombo() {
        return staffShiftCombo;
    }

    public JComboBox<Object> getStaffSupervisorCombo() {
        return staffSupervisorCombo;
    }

    public JCheckBox getStaffActiveCheck() {
        return staffActiveCheck;
    }

    public JLabel getStaffWarningLabel() {
        return staffWarningLabel;
    }

    public JButton getStaffClearButton() {
        return staffClearButton;
    }

    public JButton getStaffSaveButton() {
        return staffSaveButton;
    }

    public JTextField getPatientSearchField() {
        return patientSearchField;
    }

    public JButton getPatientSearchButton() {
        return patientSearchButton;
    }

    public JButton getPatientClearSearchButton() {
        return patientClearSearchButton;
    }

    public JButton getPatientEditButton() {
        return patientEditButton;
    }

    public JButton getPatientNewButton() {
        return patientNewButton;
    }

    public JLabel getPatientCountLabel() {
        return patientCountLabel;
    }

    public DefaultTableModel getPatientTableModel() {
        return patientTableModel;
    }

    public JTable getPatientTable() {
        return patientTable;
    }
}
