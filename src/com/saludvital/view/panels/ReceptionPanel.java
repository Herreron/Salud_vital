package com.saludvital.view.panels;

import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.Doctor;
import com.saludvital.model.Patient;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.ActionButtonEditor;
import com.saludvital.view.components.ActionButtonRenderer;
import com.saludvital.view.components.BackArrowIcon;
import com.saludvital.view.components.ModuleHeaderPanel;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.SearchIcon;
import com.saludvital.view.components.TableActionListener;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.awt.event.ItemListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

// Vista principal de recepción con registro clínico (6 cartas) y acceso a facturación
public class ReceptionPanel extends JPanel {

    public static final String TAB_CLINICAL = "CLINICAL";
    public static final String TAB_BILLING = "BILLING";

    public static final String HEADER_NONE = "NONE";
    public static final String HEADER_FOUND = "FOUND";
    public static final String HEADER_NOT_FOUND = "NOT_FOUND";

    public static final String CARD_EMPTY = "EMPTY";
    public static final String CARD_SCHEDULE = "SCHEDULE";
    public static final String CARD_RESCHEDULE_SELECT = "RESCHEDULE_SELECT";
    public static final String CARD_RESCHEDULE_NEW_SLOT = "RESCHEDULE_NEW_SLOT";
    public static final String CARD_CANCEL = "CANCEL";
    public static final String CARD_ARRIVAL = "ARRIVAL";
    public static final String CARD_URGENCY = "URGENCY";
    public static final String CARD_HISTORY = "HISTORY";

    public static final String REASON_SCHEDULE = "Agendar cita";
    public static final String REASON_RESCHEDULE = "Reagendar cita";
    public static final String REASON_CANCEL = "Cancelar cita";
    public static final String REASON_ARRIVAL = "Registrar llegada";
    public static final String REASON_URGENCY = "Urgencia";
    public static final String REASON_HISTORY = "Historial de citas";

    public static final String ALL_OPTION = "TODOS";
    public static final String SELECT_SPECIALTY_PLACEHOLDER = "Seleccione especialidad";

    private ModuleHeaderPanel headerPanel;
    private CardLayout moduleCardLayout;
    private JPanel moduleContainer;
    private BillingPanel billingPanel;

    // Columna izquierda: búsqueda de paciente
    private JComboBox<String> docTypeCombo;
    private JTextField docNumberField;
    private JComboBox<String> reasonCombo;
    private JButton clearSearchButton;
    private JButton searchButton;

    // Encabezado ficha paciente
    private CardLayout patientHeaderCardLayout;
    private JPanel patientHeaderContainer;
    private JLabel patientNameLabel;
    private JLabel patientDetailsLabel;
    private JButton updatePatientButton;
    private JLabel notFoundMessageLabel;
    private JButton registerPatientButton;

    // Contenedor de las 6 cartas de trabajo
    private CardLayout workflowCardLayout;
    private JPanel workflowContainer;

    // Carta SCHEDULE
    private JComboBox<Object> schedSpecialtyCombo;
    private JComboBox<Object> schedDoctorCombo;
    private JTextField schedDateField;
    private JButton schedDateButton;
    private JComboBox<String> schedTimeCombo;
    private JButton schedValidateButton;
    private JLabel schedWarningLabel;
    private JLabel schedCostLabel;
    private JLabel schedCountLabel;
    private DefaultTableModel schedTableModel;
    private JTable schedTable;
    private JLabel schedSelectedLabel;
    private JButton schedConfirmButton;

    // Carta RESCHEDULE_SELECT
    private JTextField reschSelectDateField;
    private JButton reschSelectDateButton;
    private JButton reschSelectValidateButton;
    private JLabel reschSelectWarningLabel;
    private JLabel reschSelectCountLabel;
    private DefaultTableModel reschSelectTableModel;
    private JTable reschSelectTable;
    private JLabel reschSelectSummaryLabel;
    private JButton reschSelectContinueButton;

    // Carta RESCHEDULE_NEW_SLOT
    private JButton reschBackButton;
    private JLabel reschCurrentApptLabel;
    private JComboBox<Object> reschNewDoctorCombo;
    private JTextField reschNewDateField;
    private JButton reschNewDateButton;
    private JComboBox<String> reschNewTimeCombo;
    private JButton reschNewValidateButton;
    private JLabel reschNewWarningLabel;
    private JLabel reschNewCountLabel;
    private DefaultTableModel reschNewTableModel;
    private JTable reschNewTable;
    private JLabel reschNewSelectedLabel;
    private JButton reschNewConfirmButton;

    // Carta CANCEL
    private JTextField cancelDateField;
    private JButton cancelDateButton;
    private JButton cancelValidateButton;
    private JLabel cancelWarningLabel;
    private JLabel cancelCountLabel;
    private DefaultTableModel cancelTableModel;
    private JTable cancelTable;
    private JLabel cancelSummaryLabel;
    private JButton cancelConfirmButton;

    // Cartas ARRIVAL y URGENCY
    private JLabel arrivalCountLabel;
    private DefaultTableModel arrivalTodayTableModel;
    private JTable arrivalTodayTable;
    private JLabel arrivalMessageLabel;
    private JComboBox<Object> walkInSpecialtyCombo;
    private JButton walkInSearchButton;
    private DefaultTableModel walkInTableModel;
    private JTable walkInTable;
    private JLabel walkInMessageLabel;

    // Carta HISTORY (historial rápido de citas del paciente)
    private JComboBox<Object> historySpecialtyCombo;
    private JComboBox<String> historyStatusCombo;
    private JButton historyFilterButton;
    private JLabel historyCountLabel;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;
    private JLabel historyMessageLabel;

    public ReceptionPanel() {
        this.billingPanel = new BillingPanel();
        initComponents();
    }

    public ReceptionPanel(BillingPanel billingPanel) {
        if (billingPanel != null) {
            this.billingPanel = billingPanel;
        } else {
            this.billingPanel = new BillingPanel();
        }
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UiStyleHelper.BG_APP);

        headerPanel = new ModuleHeaderPanel("Camila Rios", "Recepción");
        add(headerPanel, BorderLayout.NORTH);

        moduleCardLayout = new CardLayout();
        moduleContainer = new JPanel(moduleCardLayout);
        moduleContainer.setBackground(UiStyleHelper.BG_APP);

        moduleContainer.add(buildClinicalWorkspace(), TAB_CLINICAL);
        moduleContainer.add(billingPanel, TAB_BILLING);

        add(moduleContainer, BorderLayout.CENTER);
    }

    private JPanel buildClinicalWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(16, 0));
        workspace.setBackground(UiStyleHelper.BG_APP);
        workspace.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JPanel leftColumn = buildSearchCard();
        leftColumn.setPreferredSize(new Dimension(330, 0));

        JPanel rightColumn = new JPanel(new BorderLayout(0, 12));
        rightColumn.setOpaque(false);

        patientHeaderCardLayout = new CardLayout();
        patientHeaderContainer = new JPanel(patientHeaderCardLayout);
        patientHeaderContainer.setOpaque(false);
        patientHeaderContainer.add(buildHeaderNonePanel(), HEADER_NONE);
        patientHeaderContainer.add(buildHeaderFoundPanel(), HEADER_FOUND);
        patientHeaderContainer.add(buildHeaderNotFoundPanel(), HEADER_NOT_FOUND);
        patientHeaderCardLayout.show(patientHeaderContainer, HEADER_NONE);

        workflowCardLayout = new CardLayout();
        workflowContainer = new JPanel(workflowCardLayout);
        workflowContainer.setOpaque(false);
        workflowContainer.add(buildEmptyCard(), CARD_EMPTY);
        workflowContainer.add(buildScheduleCard(), CARD_SCHEDULE);
        workflowContainer.add(buildRescheduleSelectCard(), CARD_RESCHEDULE_SELECT);
        workflowContainer.add(buildRescheduleNewSlotCard(), CARD_RESCHEDULE_NEW_SLOT);
        workflowContainer.add(buildCancelCard(), CARD_CANCEL);
        workflowContainer.add(buildArrivalCard(), CARD_ARRIVAL);
        workflowContainer.add(buildUrgencyCard(), CARD_URGENCY);
        workflowContainer.add(buildHistoryCard(), CARD_HISTORY);
        workflowCardLayout.show(workflowContainer, CARD_EMPTY);

        rightColumn.add(patientHeaderContainer, BorderLayout.NORTH);
        rightColumn.add(workflowContainer, BorderLayout.CENTER);

        workspace.add(leftColumn, BorderLayout.WEST);
        workspace.add(rightColumn, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel buildSearchCard() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        RoundedPanel card = UiStyleHelper.createCardPanel(22);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 22, 26, 22));

        JLabel title = new JLabel("Buscar paciente");
        title.setFont(ResourceManager.getBoldFont(28f));
        title.setForeground(UiStyleHelper.PRIMARY_TEAL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        docTypeCombo = new JComboBox<String>(new String[]{
            "CC - Cédula de ciudadanía",
            "TI - Tarjeta de identidad",
            "CE - Cédula de extranjería",
            "Pasaporte"
        });
        UiStyleHelper.stylePillComboBox(docTypeCombo);
        docTypeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        docTypeCombo.setPreferredSize(new Dimension(280, 44));
        docTypeCombo.setAlignmentX(Component.CENTER_ALIGNMENT);

        docNumberField = new JTextField();
        UiStyleHelper.stylePillTextField(docNumberField, "Número de identificación");
        docNumberField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        docNumberField.setPreferredSize(new Dimension(280, 44));
        docNumberField.setAlignmentX(Component.CENTER_ALIGNMENT);

        reasonCombo = new JComboBox<String>(new String[]{
            REASON_SCHEDULE,
            REASON_RESCHEDULE,
            REASON_CANCEL,
            REASON_ARRIVAL,
            REASON_URGENCY,
            REASON_HISTORY
        });
        UiStyleHelper.stylePillComboBox(reasonCombo);
        reasonCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        reasonCombo.setPreferredSize(new Dimension(280, 44));
        reasonCombo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonsRow.setOpaque(false);
        buttonsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        clearSearchButton = new JButton("Limpiar");
        UiStyleHelper.styleSecondaryButton(clearSearchButton);
        clearSearchButton.setPreferredSize(new Dimension(122, 38));

        searchButton = new JButton("Buscar");
        UiStyleHelper.stylePrimaryButton(searchButton);
        searchButton.setPreferredSize(new Dimension(122, 38));

        buttonsRow.add(clearSearchButton);
        buttonsRow.add(searchButton);

        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(26));
        card.add(docTypeCombo);
        card.add(Box.createVerticalStrut(18));
        card.add(docNumberField);
        card.add(Box.createVerticalStrut(18));
        card.add(reasonCombo);
        card.add(Box.createVerticalStrut(28));
        card.add(buttonsRow);
        card.add(Box.createVerticalGlue());

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildHeaderNonePanel() {
        JPanel empty = new JPanel();
        empty.setOpaque(false);
        empty.setPreferredSize(new Dimension(0, 0));
        return empty;
    }

    private JPanel buildHeaderFoundPanel() {
        RoundedPanel banner = new RoundedPanel(28, UiStyleHelper.PRIMARY_TEAL, 2);
        banner.setBackground(UiStyleHelper.TEAL_PALE_BG);
        banner.setLayout(new BorderLayout(12, 2));
        banner.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 16));

        JPanel infoCol = new JPanel();
        infoCol.setLayout(new BoxLayout(infoCol, BoxLayout.Y_AXIS));
        infoCol.setOpaque(false);

        patientNameLabel = new JLabel("");
        patientNameLabel.setFont(ResourceManager.getBoldFont(20f));
        patientNameLabel.setForeground(UiStyleHelper.TEXT_DARK);

        patientDetailsLabel = new JLabel("");
        patientDetailsLabel.setFont(ResourceManager.getRegularFont(13f));
        patientDetailsLabel.setForeground(new Color(55, 65, 81));

        infoCol.add(patientNameLabel);
        infoCol.add(Box.createVerticalStrut(2));
        infoCol.add(patientDetailsLabel);

        JPanel actionCol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        actionCol.setOpaque(false);

        updatePatientButton = new JButton("Actualizar datos");
        UiStyleHelper.styleSecondaryButton(updatePatientButton);
        updatePatientButton.setFont(ResourceManager.getBoldFont(13f));
        updatePatientButton.setPreferredSize(new Dimension(145, 32));
        actionCol.add(updatePatientButton);

        banner.add(infoCol, BorderLayout.CENTER);
        banner.add(actionCol, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildHeaderNotFoundPanel() {
        RoundedPanel banner = new RoundedPanel(20, UiStyleHelper.AMBER_BORDER, 1);
        banner.setBackground(UiStyleHelper.AMBER_BG);
        banner.setLayout(new BorderLayout(12, 0));
        banner.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 16));

        notFoundMessageLabel = new JLabel("No se encontró ningún paciente con el documento ingresado.");
        notFoundMessageLabel.setFont(ResourceManager.getBoldFont(15f));
        notFoundMessageLabel.setForeground(UiStyleHelper.AMBER_FG);

        registerPatientButton = new JButton("Registrar nuevo paciente");
        UiStyleHelper.stylePrimaryButton(registerPatientButton);
        registerPatientButton.setFont(ResourceManager.getBoldFont(13f));
        registerPatientButton.setPreferredSize(new Dimension(190, 34));

        banner.add(notFoundMessageLabel, BorderLayout.CENTER);
        banner.add(registerPatientButton, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildEmptyCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(20);
        card.setLayout(new GridBagLayout());

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);

        JLabel icon = new JLabel(new SearchIcon(UiStyleHelper.PRIMARY_TEAL, 44), SwingConstants.CENTER);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Busca un paciente por documento");
        title.setFont(ResourceManager.getBoldFont(22f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Selecciona el tipo de documento, escribe el número y elige el motivo de consulta.");
        subtitle.setFont(ResourceManager.getRegularFont(15f));
        subtitle.setForeground(UiStyleHelper.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(icon);
        inner.add(Box.createVerticalStrut(10));
        inner.add(title);
        inner.add(Box.createVerticalStrut(6));
        inner.add(subtitle);
        card.add(inner);
        return card;
    }

    private JPanel buildScheduleCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        // Tarjeta superior de filtros
        RoundedPanel filterCard = UiStyleHelper.createCardPanel(18);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("Agendar cita");
        heading.setFont(ResourceManager.getBoldFont(24f));
        heading.setForeground(UiStyleHelper.TEXT_DARK);
        titleRow.add(heading);
        titleRow.add(UiStyleHelper.createAmberNoticePill("Solicitar al paciente llegar 15 min antes con documento original"));

        JPanel filtersRow = new JPanel(new GridBagLayout());
        filtersRow.setOpaque(false);
        filtersRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 2, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        schedSpecialtyCombo = new JComboBox<Object>();
        UiStyleHelper.stylePillComboBox(schedSpecialtyCombo);
        schedSpecialtyCombo.setPreferredSize(new Dimension(190, 36));

        schedDoctorCombo = new JComboBox<Object>();
        schedDoctorCombo.addItem(ALL_OPTION);
        UiStyleHelper.stylePillComboBox(schedDoctorCombo);
        schedDoctorCombo.setPreferredSize(new Dimension(190, 36));
        schedDoctorCombo.setEnabled(false);

        schedDateField = new JTextField();
        UiStyleHelper.stylePillTextField(schedDateField, "dd/MM/yyyy");
        schedDateField.setPreferredSize(new Dimension(120, 36));
        schedDateButton = createCalendarIconButton();
        JPanel dateInput = createDateInputPanel(schedDateField, schedDateButton);

        schedTimeCombo = createTimeComboBox();
        schedTimeCombo.setPreferredSize(new Dimension(105, 36));

        schedValidateButton = new JButton("Validar");
        UiStyleHelper.styleSecondaryButton(schedValidateButton);
        schedValidateButton.setPreferredSize(new Dimension(105, 36));

        addFilterColumn(filtersRow, gbc, 0, "Especialidad", schedSpecialtyCombo, 0.28);
        addFilterColumn(filtersRow, gbc, 1, "Especialista", schedDoctorCombo, 0.28);
        addFilterColumn(filtersRow, gbc, 2, "Fecha", dateInput, 0.22);
        addFilterColumn(filtersRow, gbc, 3, "Hora", schedTimeCombo, 0.14);

        gbc.gridx = 4;
        gbc.gridy = 0;
        gbc.weightx = 0.08;
        gbc.insets = new Insets(8, 4, 2, 0);
        filtersRow.add(new JLabel(" "), gbc);
        gbc.gridy = 1;
        filtersRow.add(schedValidateButton, gbc);

        schedWarningLabel = new JLabel(" ");
        schedWarningLabel.setFont(ResourceManager.getBoldFont(13f));
        schedWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        schedWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        schedCostLabel = new JLabel(" ");
        schedCostLabel.setFont(ResourceManager.getRegularFont(13f));
        schedCostLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        schedCostLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        filterCard.add(titleRow);
        filterCard.add(filtersRow);
        filterCard.add(Box.createVerticalStrut(4));
        filterCard.add(schedWarningLabel);
        filterCard.add(schedCostLabel);

        // Tarjeta inferior de horarios disponibles
        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel tableHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Horarios disponibles");
        tableTitle.setFont(ResourceManager.getBoldFont(22f));
        tableTitle.setForeground(UiStyleHelper.TEXT_DARK);
        schedCountLabel = new JLabel("(0 Turnos disponibles)");
        schedCountLabel.setFont(ResourceManager.getRegularFont(14f));
        schedCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        tableHeader.add(tableTitle);
        tableHeader.add(schedCountLabel);

        schedTableModel = createReadOnlyTableModel(new String[]{"Fecha / Día", "Hora", "Doctor", "Acción"}, 3);
        schedTable = new JTable(schedTableModel);
        UiStyleHelper.styleCleanTable(schedTable);
        configureSlotTableColumns(schedTable);

        JScrollPane scrollPane = new JScrollPane(schedTable);
        UiStyleHelper.styleTableScrollPane(scrollPane);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));

        schedSelectedLabel = new JLabel("Turno seleccionado: Ninguno");
        schedSelectedLabel.setFont(ResourceManager.getBoldFont(14f));
        schedSelectedLabel.setForeground(UiStyleHelper.TEXT_DARK);

        schedConfirmButton = new JButton("Confirmar Cita");
        schedConfirmButton.setIcon(new com.saludvital.view.components.CheckmarkIcon(Color.WHITE, 13));
        schedConfirmButton.setIconTextGap(7);
        UiStyleHelper.stylePrimaryButton(schedConfirmButton);
        schedConfirmButton.setPreferredSize(new Dimension(175, 38));
        schedConfirmButton.setEnabled(false);

        footer.add(schedSelectedLabel, BorderLayout.WEST);
        footer.add(schedConfirmButton, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRescheduleSelectCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        RoundedPanel filterCard = UiStyleHelper.createCardPanel(18);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("Reagendar cita");
        heading.setFont(ResourceManager.getBoldFont(24f));
        heading.setForeground(UiStyleHelper.TEXT_DARK);
        titleRow.add(heading);
        titleRow.add(UiStyleHelper.createAmberNoticePill("Solo se puede reagendar 6 horas antes de la cita"));

        JPanel filtersRow = new JPanel(new BorderLayout(12, 0));
        filtersRow.setOpaque(false);
        filtersRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        filtersRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 2, 0));

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftFilter.setOpaque(false);
        JPanel dateCol = new JPanel(new BorderLayout(0, 4));
        dateCol.setOpaque(false);
        JLabel dateLabel = new JLabel("Fecha");
        dateLabel.setFont(ResourceManager.getBoldFont(13f));
        dateLabel.setForeground(UiStyleHelper.TEXT_DARK);
        reschSelectDateField = new JTextField();
        UiStyleHelper.stylePillTextField(reschSelectDateField, "dd/MM/yyyy");
        reschSelectDateField.setPreferredSize(new Dimension(130, 36));
        reschSelectDateButton = createCalendarIconButton();
        dateCol.add(dateLabel, BorderLayout.NORTH);
        dateCol.add(createDateInputPanel(reschSelectDateField, reschSelectDateButton), BorderLayout.CENTER);
        leftFilter.add(dateCol);

        JPanel rightValidate = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 20));
        rightValidate.setOpaque(false);
        reschSelectValidateButton = new JButton("Validar");
        UiStyleHelper.styleSecondaryButton(reschSelectValidateButton);
        reschSelectValidateButton.setPreferredSize(new Dimension(120, 36));
        rightValidate.add(reschSelectValidateButton);

        filtersRow.add(leftFilter, BorderLayout.WEST);
        filtersRow.add(rightValidate, BorderLayout.EAST);

        reschSelectWarningLabel = new JLabel(" ");
        reschSelectWarningLabel.setFont(ResourceManager.getBoldFont(13f));
        reschSelectWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        reschSelectWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        filterCard.add(titleRow);
        filterCard.add(filtersRow);
        filterCard.add(reschSelectWarningLabel);

        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel tableHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Citas Asignadas");
        tableTitle.setFont(ResourceManager.getBoldFont(22f));
        tableTitle.setForeground(UiStyleHelper.TEXT_DARK);
        reschSelectCountLabel = new JLabel("(0 citas activas)");
        reschSelectCountLabel.setFont(ResourceManager.getRegularFont(14f));
        reschSelectCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        tableHeader.add(tableTitle);
        tableHeader.add(reschSelectCountLabel);

        reschSelectTableModel = createReadOnlyTableModel(new String[]{"Fecha / Día", "Hora", "Doctor", "Acción"}, 3);
        reschSelectTable = new JTable(reschSelectTableModel);
        UiStyleHelper.styleCleanTable(reschSelectTable);
        configureSlotTableColumns(reschSelectTable);

        JScrollPane scrollPane = new JScrollPane(reschSelectTable);
        UiStyleHelper.styleTableScrollPane(scrollPane);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        reschSelectSummaryLabel = new JLabel("Cita seleccionada: Ninguna");
        reschSelectSummaryLabel.setFont(ResourceManager.getBoldFont(14f));
        reschSelectSummaryLabel.setForeground(UiStyleHelper.TEXT_DARK);

        reschSelectContinueButton = new JButton("Seleccionar nuevo horario");
        UiStyleHelper.stylePrimaryButton(reschSelectContinueButton);
        reschSelectContinueButton.setPreferredSize(new Dimension(215, 38));
        reschSelectContinueButton.setEnabled(false);

        footer.add(reschSelectSummaryLabel, BorderLayout.WEST);
        footer.add(reschSelectContinueButton, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRescheduleNewSlotCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        RoundedPanel filterCard = UiStyleHelper.createCardPanel(18);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftTitle.setOpaque(false);
        JLabel heading = new JLabel("Reagendar cita");
        heading.setFont(ResourceManager.getBoldFont(24f));
        heading.setForeground(UiStyleHelper.TEXT_DARK);
        leftTitle.add(heading);
        leftTitle.add(UiStyleHelper.createAmberNoticePill("Solicitar al paciente llegar 15 min antes con documento original"));

        reschBackButton = new JButton("Volver a citas");
        reschBackButton.setIcon(new BackArrowIcon(UiStyleHelper.PRIMARY_TEAL, 14));
        reschBackButton.setIconTextGap(6);
        reschBackButton.setFont(ResourceManager.getBoldFont(13f));
        reschBackButton.setForeground(UiStyleHelper.PRIMARY_TEAL);
        reschBackButton.setContentAreaFilled(false);
        reschBackButton.setBorderPainted(false);
        reschBackButton.setFocusPainted(false);
        reschBackButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        titleRow.add(leftTitle, BorderLayout.WEST);
        titleRow.add(reschBackButton, BorderLayout.EAST);

        reschCurrentApptLabel = new JLabel(" ");
        reschCurrentApptLabel.setFont(ResourceManager.getRegularFont(13f));
        reschCurrentApptLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        reschCurrentApptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        reschCurrentApptLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 0, 0));

        JPanel filtersRow = new JPanel(new GridBagLayout());
        filtersRow.setOpaque(false);
        filtersRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 2, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        reschNewDoctorCombo = new JComboBox<Object>();
        reschNewDoctorCombo.addItem(ALL_OPTION);
        UiStyleHelper.stylePillComboBox(reschNewDoctorCombo);
        reschNewDoctorCombo.setPreferredSize(new Dimension(210, 36));

        reschNewDateField = new JTextField();
        UiStyleHelper.stylePillTextField(reschNewDateField, "dd/MM/yyyy");
        reschNewDateField.setPreferredSize(new Dimension(130, 36));
        reschNewDateButton = createCalendarIconButton();
        JPanel dateInput = createDateInputPanel(reschNewDateField, reschNewDateButton);

        reschNewTimeCombo = createTimeComboBox();
        reschNewTimeCombo.setPreferredSize(new Dimension(120, 36));

        reschNewValidateButton = new JButton("Validar");
        UiStyleHelper.styleSecondaryButton(reschNewValidateButton);
        reschNewValidateButton.setPreferredSize(new Dimension(115, 36));

        addFilterColumn(filtersRow, gbc, 0, "Especialista", reschNewDoctorCombo, 0.40);
        addFilterColumn(filtersRow, gbc, 1, "Fecha", dateInput, 0.28);
        addFilterColumn(filtersRow, gbc, 2, "Hora", reschNewTimeCombo, 0.20);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 0.12;
        gbc.insets = new Insets(6, 6, 2, 0);
        filtersRow.add(new JLabel(" "), gbc);
        gbc.gridy = 1;
        filtersRow.add(reschNewValidateButton, gbc);

        reschNewWarningLabel = new JLabel(" ");
        reschNewWarningLabel.setFont(ResourceManager.getBoldFont(13f));
        reschNewWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        reschNewWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        filterCard.add(titleRow);
        filterCard.add(reschCurrentApptLabel);
        filterCard.add(filtersRow);
        filterCard.add(reschNewWarningLabel);

        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel tableHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Horarios disponibles");
        tableTitle.setFont(ResourceManager.getBoldFont(22f));
        tableTitle.setForeground(UiStyleHelper.TEXT_DARK);
        reschNewCountLabel = new JLabel("(0 Turnos disponibles)");
        reschNewCountLabel.setFont(ResourceManager.getRegularFont(14f));
        reschNewCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        tableHeader.add(tableTitle);
        tableHeader.add(reschNewCountLabel);

        reschNewTableModel = createReadOnlyTableModel(new String[]{"Fecha / Día", "Hora", "Doctor", "Acción"}, 3);
        reschNewTable = new JTable(reschNewTableModel);
        UiStyleHelper.styleCleanTable(reschNewTable);
        configureSlotTableColumns(reschNewTable);

        JScrollPane scrollPane = new JScrollPane(reschNewTable);
        UiStyleHelper.styleTableScrollPane(scrollPane);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        reschNewSelectedLabel = new JLabel("Turno seleccionado: Ninguno");
        reschNewSelectedLabel.setFont(ResourceManager.getBoldFont(14f));
        reschNewSelectedLabel.setForeground(UiStyleHelper.TEXT_DARK);

        reschNewConfirmButton = new JButton("Confirmar Cita");
        reschNewConfirmButton.setIcon(new com.saludvital.view.components.CheckmarkIcon(Color.WHITE, 13));
        reschNewConfirmButton.setIconTextGap(7);
        UiStyleHelper.stylePrimaryButton(reschNewConfirmButton);
        reschNewConfirmButton.setPreferredSize(new Dimension(175, 38));
        reschNewConfirmButton.setEnabled(false);

        footer.add(reschNewSelectedLabel, BorderLayout.WEST);
        footer.add(reschNewConfirmButton, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCancelCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        RoundedPanel filterCard = UiStyleHelper.createCardPanel(18);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("Cancelar cita");
        heading.setFont(ResourceManager.getBoldFont(24f));
        heading.setForeground(UiStyleHelper.TEXT_DARK);
        titleRow.add(heading);
        titleRow.add(UiStyleHelper.createAmberNoticePill("Solo se puede cancelar 6 horas antes de la cita"));

        JPanel filtersRow = new JPanel(new BorderLayout(12, 0));
        filtersRow.setOpaque(false);
        filtersRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        filtersRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 2, 0));

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftFilter.setOpaque(false);
        JPanel dateCol = new JPanel(new BorderLayout(0, 4));
        dateCol.setOpaque(false);
        JLabel dateLabel = new JLabel("Fecha");
        dateLabel.setFont(ResourceManager.getBoldFont(13f));
        dateLabel.setForeground(UiStyleHelper.TEXT_DARK);
        cancelDateField = new JTextField();
        UiStyleHelper.stylePillTextField(cancelDateField, "dd/MM/yyyy");
        cancelDateField.setPreferredSize(new Dimension(130, 36));
        cancelDateButton = createCalendarIconButton();
        dateCol.add(dateLabel, BorderLayout.NORTH);
        dateCol.add(createDateInputPanel(cancelDateField, cancelDateButton), BorderLayout.CENTER);
        leftFilter.add(dateCol);

        JPanel rightValidate = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 20));
        rightValidate.setOpaque(false);
        cancelValidateButton = new JButton("Validar");
        UiStyleHelper.styleSecondaryButton(cancelValidateButton);
        cancelValidateButton.setPreferredSize(new Dimension(120, 36));
        rightValidate.add(cancelValidateButton);

        filtersRow.add(leftFilter, BorderLayout.WEST);
        filtersRow.add(rightValidate, BorderLayout.EAST);

        cancelWarningLabel = new JLabel(" ");
        cancelWarningLabel.setFont(ResourceManager.getBoldFont(13f));
        cancelWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        cancelWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        filterCard.add(titleRow);
        filterCard.add(filtersRow);
        filterCard.add(cancelWarningLabel);

        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel tableHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Citas Asignadas");
        tableTitle.setFont(ResourceManager.getBoldFont(22f));
        tableTitle.setForeground(UiStyleHelper.TEXT_DARK);
        cancelCountLabel = new JLabel("(0 citas activas)");
        cancelCountLabel.setFont(ResourceManager.getRegularFont(14f));
        cancelCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        tableHeader.add(tableTitle);
        tableHeader.add(cancelCountLabel);

        cancelTableModel = createReadOnlyTableModel(new String[]{"Fecha / Día", "Hora", "Doctor", "Acción"}, 3);
        cancelTable = new JTable(cancelTableModel);
        UiStyleHelper.styleCleanTable(cancelTable);
        configureSlotTableColumns(cancelTable);

        JScrollPane scrollPane = new JScrollPane(cancelTable);
        UiStyleHelper.styleTableScrollPane(scrollPane);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        cancelSummaryLabel = new JLabel("Cita seleccionada: Ninguna");
        cancelSummaryLabel.setFont(ResourceManager.getBoldFont(14f));
        cancelSummaryLabel.setForeground(UiStyleHelper.TEXT_DARK);

        cancelConfirmButton = new JButton("Cancelar");
        UiStyleHelper.styleDangerButton(cancelConfirmButton);
        cancelConfirmButton.setPreferredSize(new Dimension(150, 38));
        cancelConfirmButton.setEnabled(false);

        footer.add(cancelSummaryLabel, BorderLayout.WEST);
        footer.add(cancelConfirmButton, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildArrivalCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        RoundedPanel headerCard = UiStyleHelper.createCardPanel(18);
        headerCard.setLayout(new BoxLayout(headerCard, BoxLayout.Y_AXIS));
        headerCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Registrar llegada");
        title.setFont(ResourceManager.getBoldFont(28f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        titleRow.add(title);
        titleRow.add(UiStyleHelper.createAmberNoticePill(
                "Al registrar la llegada, la cita pasa a estado En espera para atención médica"));

        JLabel subtitle = new JLabel("Confirma la asistencia del paciente a sus citas programadas para el día de hoy.");
        subtitle.setFont(ResourceManager.getRegularFont(13f));
        subtitle.setForeground(UiStyleHelper.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        headerCard.add(titleRow);
        headerCard.add(subtitle);

        RoundedPanel todayCard = UiStyleHelper.createCardPanel(18);
        todayCard.setLayout(new BorderLayout(0, 10));
        todayCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel todayHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        todayHeader.setOpaque(false);
        JLabel todayTitle = new JLabel("Citas programadas para hoy");
        todayTitle.setFont(ResourceManager.getBoldFont(22f));
        todayTitle.setForeground(UiStyleHelper.TEXT_DARK);
        arrivalCountLabel = new JLabel("(0 citas hoy)");
        arrivalCountLabel.setFont(ResourceManager.getRegularFont(14f));
        arrivalCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        todayHeader.add(todayTitle);
        todayHeader.add(arrivalCountLabel);

        arrivalTodayTableModel = createReadOnlyTableModel(
                new String[]{"Hora", "Especialidad", "Doctor", "Estado", "Acción"}, 4);
        arrivalTodayTable = new JTable(arrivalTodayTableModel);
        UiStyleHelper.styleCleanTable(arrivalTodayTable);
        TableColumn arrivalStatusCol = arrivalTodayTable.getColumnModel().getColumn(3);
        arrivalStatusCol.setPreferredWidth(120);
        arrivalStatusCol.setMinWidth(110);
        arrivalStatusCol.setCellRenderer(new com.saludvital.view.components.StatusPillTableCellRenderer());
        TableColumn arrivalActionCol = arrivalTodayTable.getColumnModel().getColumn(4);
        arrivalActionCol.setPreferredWidth(190);
        arrivalActionCol.setMinWidth(170);

        JScrollPane todayScroll = new JScrollPane(arrivalTodayTable);
        UiStyleHelper.styleTableScrollPane(todayScroll);

        arrivalMessageLabel = new JLabel(" ");
        arrivalMessageLabel.setFont(ResourceManager.getBoldFont(13f));
        arrivalMessageLabel.setForeground(UiStyleHelper.MINT_FG);

        todayCard.add(todayHeader, BorderLayout.NORTH);
        todayCard.add(todayScroll, BorderLayout.CENTER);
        todayCard.add(arrivalMessageLabel, BorderLayout.SOUTH);

        panel.add(headerCard, BorderLayout.NORTH);
        panel.add(todayCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildUrgencyCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        RoundedPanel filterCard = UiStyleHelper.createCardPanel(18);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Urgencia");
        title.setFont(ResourceManager.getBoldFont(28f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        topRow.add(title);
        topRow.add(UiStyleHelper.createAmberNoticePill(
                "Atención prioritaria sin cita previa (ingresa en estado En espera)"));

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        controlsRow.setOpaque(false);
        controlsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel specLabel = new JLabel("Tipo / Especialidad:");
        specLabel.setFont(ResourceManager.getBoldFont(13f));
        specLabel.setForeground(UiStyleHelper.TEXT_DARK);

        walkInSpecialtyCombo = new JComboBox<Object>();
        UiStyleHelper.stylePillComboBox(walkInSpecialtyCombo);
        walkInSpecialtyCombo.setPreferredSize(new Dimension(240, 36));

        walkInSearchButton = new JButton("Buscar disponibles");
        UiStyleHelper.styleSecondaryButton(walkInSearchButton);
        walkInSearchButton.setPreferredSize(new Dimension(170, 36));

        controlsRow.add(specLabel);
        controlsRow.add(walkInSpecialtyCombo);
        controlsRow.add(walkInSearchButton);

        filterCard.add(topRow);
        filterCard.add(controlsRow);

        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel tableHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Médicos con disponibilidad hoy");
        tableTitle.setFont(ResourceManager.getBoldFont(22f));
        tableTitle.setForeground(UiStyleHelper.TEXT_DARK);
        tableHeader.add(tableTitle);

        walkInTableModel = createReadOnlyTableModel(
                new String[]{"Doctor", "Especialidad", "Consultorio", "Hora", "Acción"}, 4);
        walkInTable = new JTable(walkInTableModel);
        UiStyleHelper.styleCleanTable(walkInTable);
        TableColumn walkInActionCol = walkInTable.getColumnModel().getColumn(4);
        walkInActionCol.setPreferredWidth(185);
        walkInActionCol.setMinWidth(165);

        JScrollPane walkInScroll = new JScrollPane(walkInTable);
        UiStyleHelper.styleTableScrollPane(walkInScroll);

        walkInMessageLabel = new JLabel(" ");
        walkInMessageLabel.setFont(ResourceManager.getBoldFont(13f));
        walkInMessageLabel.setForeground(UiStyleHelper.MINT_FG);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(walkInScroll, BorderLayout.CENTER);
        tableCard.add(walkInMessageLabel, BorderLayout.SOUTH);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void addFilterColumn(JPanel parent, GridBagConstraints gbc, int col,
                                 String labelText, Component input, double weightX) {
        gbc.gridx = col;
        gbc.gridy = 0;
        gbc.weightx = weightX;
        JLabel label = new JLabel(labelText);
        label.setFont(ResourceManager.getBoldFont(13f));
        label.setForeground(UiStyleHelper.TEXT_DARK);
        parent.add(label, gbc);

        gbc.gridy = 1;
        parent.add(input, gbc);
    }

    private JButton createCalendarIconButton() {
        JButton btn = new JButton(ResourceManager.loadIcon("calendario.png", 20, 20));
        UiStyleHelper.styleSecondaryButton(btn);
        btn.setPreferredSize(new Dimension(42, 36));
        btn.setMargin(new Insets(0, 0, 0, 0));
        return btn;
    }

    private JPanel createDateInputPanel(JTextField field, JButton calButton) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.setOpaque(false);
        p.add(field, BorderLayout.CENTER);
        p.add(calButton, BorderLayout.EAST);
        return p;
    }

    private JComboBox<String> createTimeComboBox() {
        String[] times = {
            ALL_OPTION,
            "08:00", "08:30", "09:00", "09:30",
            "10:00", "10:30", "11:00", "11:30",
            "14:00", "14:30", "15:00", "15:30",
            "16:00", "16:30", "17:00", "17:30"
        };
        JComboBox<String> combo = new JComboBox<String>(times);
        UiStyleHelper.stylePillComboBox(combo);
        return combo;
    }

    private DefaultTableModel createReadOnlyTableModel(String[] columns, final int editableColumn) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == editableColumn;
            }
        };
    }

    private void configureSlotTableColumns(JTable table) {
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(260);
        table.getColumnModel().getColumn(3).setPreferredWidth(145);
        table.getColumnModel().getColumn(3).setMinWidth(135);
    }

    // --- Métodos públicos para conectar con ReceptionController ---

    public ModuleHeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public BillingPanel getBillingPanel() {
        return billingPanel;
    }

    public void showModuleTab(String tabId) {
        moduleCardLayout.show(moduleContainer, tabId);
        headerPanel.setActiveTab(tabId);
    }

    public void showPatientHeader(String headerCard) {
        patientHeaderCardLayout.show(patientHeaderContainer, headerCard);
    }

    public void showWorkflowCard(String cardName) {
        workflowCardLayout.show(workflowContainer, cardName);
    }

    public void displayPatient(Patient patient, String extraCategoryText) {
        patientNameLabel.setText(patient.getName());
        String phone = "";
        if (patient.getPhone() != null) {
            phone = patient.getPhone();
        }
        String email = "";
        if (patient.getEmail() != null) {
            email = patient.getEmail();
        }
        String categoryLabel = "";
        if (patient.getCategory() != null) {
            categoryLabel = patient.getCategory().getDisplayName();
        }
        if (extraCategoryText != null && !extraCategoryText.isEmpty()) {
            categoryLabel = categoryLabel + " (" + extraCategoryText + ")";
        }
        patientDetailsLabel.setText(patient.getDocumentType() + " " + patient.getDocumentNumber()
                + "   Tel " + phone
                + "   Email: " + email
                + "   Categoría: " + categoryLabel);
        showPatientHeader(HEADER_FOUND);
    }

    public void setNotFoundMessage(String docType, String docNumber) {
        notFoundMessageLabel.setText("No se encontró el paciente " + docType + " " + docNumber
                + ". ¿Deseas registrarlo ahora?");
        showPatientHeader(HEADER_NOT_FOUND);
    }

    public void loadSpecialties(List<ClinicalSpecialty> specialties) {
        schedSpecialtyCombo.removeAllItems();
        schedSpecialtyCombo.addItem(SELECT_SPECIALTY_PLACEHOLDER);
        walkInSpecialtyCombo.removeAllItems();
        historySpecialtyCombo.removeAllItems();
        historySpecialtyCombo.addItem(ALL_OPTION);
        if (specialties != null) {
            for (int i = 0; i < specialties.size(); i++) {
                ClinicalSpecialty s = specialties.get(i);
                if (s.isActive()) {
                    schedSpecialtyCombo.addItem(s);
                    walkInSpecialtyCombo.addItem(s);
                    historySpecialtyCombo.addItem(s);
                }
            }
        }
        schedSpecialtyCombo.setSelectedIndex(0);
    }

    public void loadSearchFieldsForPatient(Patient patient) {
        if (patient == null) {
            return;
        }
        String docType = patient.getDocumentType();
        if ("TI".equals(docType)) {
            docTypeCombo.setSelectedIndex(1);
        } else if ("CE".equals(docType)) {
            docTypeCombo.setSelectedIndex(2);
        } else if ("Pasaporte".equals(docType)) {
            docTypeCombo.setSelectedIndex(3);
        } else {
            docTypeCombo.setSelectedIndex(0);
        }
        docNumberField.setText(patient.getDocumentNumber());
    }

    public void loadDoctorsIntoCombo(JComboBox<Object> combo, List<Doctor> doctors, boolean enabled) {
        combo.removeAllItems();
        combo.addItem(ALL_OPTION);
        if (doctors != null) {
            for (int i = 0; i < doctors.size(); i++) {
                combo.addItem(doctors.get(i));
            }
        }
        combo.setSelectedIndex(0);
        combo.setEnabled(enabled);
    }

    public void bindActionColumn(JTable table, int columnIndex, TableActionListener listener) {
        TableColumn col = table.getColumnModel().getColumn(columnIndex);
        col.setCellRenderer(new ActionButtonRenderer());
        col.setCellEditor(new ActionButtonEditor(listener));
    }

    public String getSelectedDocumentTypeCode() {
        Object item = docTypeCombo.getSelectedItem();
        if (item == null) {
            return "CC";
        }
        String text = item.toString();
        if (text.startsWith("CC")) {
            return "CC";
        }
        if (text.startsWith("TI")) {
            return "TI";
        }
        if (text.startsWith("CE")) {
            return "CE";
        }
        return "Pasaporte";
    }

    public String getDocumentNumberInput() {
        return docNumberField.getText().trim();
    }

    public String getSelectedReason() {
        Object item = reasonCombo.getSelectedItem();
        if (item == null) {
            return REASON_SCHEDULE;
        }
        return item.toString();
    }

    public void clearSearchFields() {
        docTypeCombo.setSelectedIndex(0);
        docNumberField.setText("");
        reasonCombo.setSelectedIndex(0);
        showPatientHeader(HEADER_NONE);
        showWorkflowCard(CARD_EMPTY);
        docNumberField.requestFocusInWindow();
    }

    // Getters de controles para listeners del controlador
    public void addSearchListener(ActionListener listener) {
        searchButton.addActionListener(listener);
        docNumberField.addActionListener(listener);
    }

    public void addClearSearchListener(ActionListener listener) {
        clearSearchButton.addActionListener(listener);
    }

    public void addReasonChangeListener(ItemListener listener) {
        reasonCombo.addItemListener(listener);
    }

    public void addUpdatePatientListener(ActionListener listener) {
        updatePatientButton.addActionListener(listener);
    }

    public void addRegisterPatientListener(ActionListener listener) {
        registerPatientButton.addActionListener(listener);
    }

    public JComboBox<Object> getSchedSpecialtyCombo() {
        return schedSpecialtyCombo;
    }

    public JComboBox<Object> getSchedDoctorCombo() {
        return schedDoctorCombo;
    }

    public JTextField getSchedDateField() {
        return schedDateField;
    }

    public JButton getSchedDateButton() {
        return schedDateButton;
    }

    public JComboBox<String> getSchedTimeCombo() {
        return schedTimeCombo;
    }

    public JButton getSchedValidateButton() {
        return schedValidateButton;
    }

    public JLabel getSchedWarningLabel() {
        return schedWarningLabel;
    }

    public JLabel getSchedCostLabel() {
        return schedCostLabel;
    }

    public JLabel getSchedCountLabel() {
        return schedCountLabel;
    }

    public DefaultTableModel getSchedTableModel() {
        return schedTableModel;
    }

    public JTable getSchedTable() {
        return schedTable;
    }

    public JLabel getSchedSelectedLabel() {
        return schedSelectedLabel;
    }

    public JButton getSchedConfirmButton() {
        return schedConfirmButton;
    }

    public JTextField getReschSelectDateField() {
        return reschSelectDateField;
    }

    public JButton getReschSelectDateButton() {
        return reschSelectDateButton;
    }

    public JButton getReschSelectValidateButton() {
        return reschSelectValidateButton;
    }

    public JLabel getReschSelectWarningLabel() {
        return reschSelectWarningLabel;
    }

    public JLabel getReschSelectCountLabel() {
        return reschSelectCountLabel;
    }

    public DefaultTableModel getReschSelectTableModel() {
        return reschSelectTableModel;
    }

    public JTable getReschSelectTable() {
        return reschSelectTable;
    }

    public JLabel getReschSelectSummaryLabel() {
        return reschSelectSummaryLabel;
    }

    public JButton getReschSelectContinueButton() {
        return reschSelectContinueButton;
    }

    public JButton getReschBackButton() {
        return reschBackButton;
    }

    public JLabel getReschCurrentApptLabel() {
        return reschCurrentApptLabel;
    }

    public JComboBox<Object> getReschNewDoctorCombo() {
        return reschNewDoctorCombo;
    }

    public JTextField getReschNewDateField() {
        return reschNewDateField;
    }

    public JButton getReschNewDateButton() {
        return reschNewDateButton;
    }

    public JComboBox<String> getReschNewTimeCombo() {
        return reschNewTimeCombo;
    }

    public JButton getReschNewValidateButton() {
        return reschNewValidateButton;
    }

    public JLabel getReschNewWarningLabel() {
        return reschNewWarningLabel;
    }

    public JLabel getReschNewCountLabel() {
        return reschNewCountLabel;
    }

    public DefaultTableModel getReschNewTableModel() {
        return reschNewTableModel;
    }

    public JTable getReschNewTable() {
        return reschNewTable;
    }

    public JLabel getReschNewSelectedLabel() {
        return reschNewSelectedLabel;
    }

    public JButton getReschNewConfirmButton() {
        return reschNewConfirmButton;
    }

    public JTextField getCancelDateField() {
        return cancelDateField;
    }

    public JButton getCancelDateButton() {
        return cancelDateButton;
    }

    public JButton getCancelValidateButton() {
        return cancelValidateButton;
    }

    public JLabel getCancelWarningLabel() {
        return cancelWarningLabel;
    }

    public JLabel getCancelCountLabel() {
        return cancelCountLabel;
    }

    public DefaultTableModel getCancelTableModel() {
        return cancelTableModel;
    }

    public JTable getCancelTable() {
        return cancelTable;
    }

    public JLabel getCancelSummaryLabel() {
        return cancelSummaryLabel;
    }

    public JButton getCancelConfirmButton() {
        return cancelConfirmButton;
    }

    public JLabel getArrivalCountLabel() {
        return arrivalCountLabel;
    }

    public DefaultTableModel getArrivalTodayTableModel() {
        return arrivalTodayTableModel;
    }

    public JTable getArrivalTodayTable() {
        return arrivalTodayTable;
    }

    public JLabel getArrivalMessageLabel() {
        return arrivalMessageLabel;
    }

    public JComboBox<Object> getWalkInSpecialtyCombo() {
        return walkInSpecialtyCombo;
    }

    public JButton getWalkInSearchButton() {
        return walkInSearchButton;
    }

    public DefaultTableModel getWalkInTableModel() {
        return walkInTableModel;
    }

    public JTable getWalkInTable() {
        return walkInTable;
    }

    private JPanel buildHistoryCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        RoundedPanel filterCard = UiStyleHelper.createCardPanel(18);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Historial de citas");
        title.setFont(ResourceManager.getBoldFont(26f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        controls.setOpaque(false);
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel specLabel = new JLabel("Especialidad:");
        specLabel.setFont(ResourceManager.getBoldFont(13f));
        specLabel.setForeground(UiStyleHelper.TEXT_DARK);

        historySpecialtyCombo = new JComboBox<Object>();
        historySpecialtyCombo.addItem(ALL_OPTION);
        UiStyleHelper.stylePillComboBox(historySpecialtyCombo);
        historySpecialtyCombo.setPreferredSize(new Dimension(190, 36));

        JLabel statusLabel = new JLabel("Estado:");
        statusLabel.setFont(ResourceManager.getBoldFont(13f));
        statusLabel.setForeground(UiStyleHelper.TEXT_DARK);

        historyStatusCombo = new JComboBox<String>(new String[]{
            ALL_OPTION, "Programada", "En espera", "En curso", "Finalizada", "Cancelada"
        });
        UiStyleHelper.stylePillComboBox(historyStatusCombo);
        historyStatusCombo.setPreferredSize(new Dimension(140, 36));

        historyFilterButton = new JButton("Filtrar");
        UiStyleHelper.styleSecondaryButton(historyFilterButton);
        historyFilterButton.setPreferredSize(new Dimension(115, 36));

        controls.add(specLabel);
        controls.add(historySpecialtyCombo);
        controls.add(statusLabel);
        controls.add(historyStatusCombo);
        controls.add(historyFilterButton);

        filterCard.add(title);
        filterCard.add(controls);

        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        JLabel tableTitle = new JLabel("Citas registradas del paciente");
        tableTitle.setFont(ResourceManager.getBoldFont(20f));
        tableTitle.setForeground(UiStyleHelper.TEXT_DARK);
        historyCountLabel = new JLabel("(0 citas)");
        historyCountLabel.setFont(ResourceManager.getRegularFont(14f));
        historyCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        header.add(tableTitle);
        header.add(historyCountLabel);

        historyTableModel = createReadOnlyTableModel(
                new String[]{"Fecha", "Hora", "Especialidad", "Tipo de consulta", "Médico", "Estado"}, -1);
        historyTable = new JTable(historyTableModel);
        UiStyleHelper.styleCleanTable(historyTable);
        historyTable.setRowHeight(38);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(115);
        historyTable.getColumnModel().getColumn(5).setCellRenderer(
                new com.saludvital.view.components.StatusPillTableCellRenderer());

        JScrollPane scroll = new JScrollPane(historyTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        historyMessageLabel = new JLabel(" ");
        historyMessageLabel.setFont(ResourceManager.getBoldFont(13f));
        historyMessageLabel.setForeground(UiStyleHelper.TEXT_MUTED);

        tableCard.add(header, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(historyMessageLabel, BorderLayout.SOUTH);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    public JLabel getWalkInMessageLabel() {
        return walkInMessageLabel;
    }

    public JComboBox<Object> getHistorySpecialtyCombo() {
        return historySpecialtyCombo;
    }

    public JComboBox<String> getHistoryStatusCombo() {
        return historyStatusCombo;
    }

    public JButton getHistoryFilterButton() {
        return historyFilterButton;
    }

    public JLabel getHistoryCountLabel() {
        return historyCountLabel;
    }

    public DefaultTableModel getHistoryTableModel() {
        return historyTableModel;
    }

    public JLabel getHistoryMessageLabel() {
        return historyMessageLabel;
    }

    public void addTextFieldChangeListener(JTextField field, DocumentListener listener) {
        field.getDocument().addDocumentListener(listener);
    }
}
