package com.saludvital.view.panels;

import com.saludvital.model.AdditionalService;
import com.saludvital.model.Appointment;
import com.saludvital.model.Medication;
import com.saludvital.model.Patient;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.ActionButtonEditor;
import com.saludvital.view.components.ActionButtonRenderer;
import com.saludvital.view.components.ModuleHeaderPanel;
import com.saludvital.view.components.PaddedTableCellRenderer;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.StatusPillTableCellRenderer;
import com.saludvital.view.components.TableActionListener;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

// Vista del módulo médico sin precios con órdenes de servicios y medicamentos recetados
public class DoctorPanel extends JPanel {

    public static final String TAB_AGENDA = "AGENDA";
    public static final String TAB_HISTORY = "HISTORY";

    public static final String PATIENT_NONE = "PATIENT_NONE";
    public static final String PATIENT_SELECTED = "PATIENT_SELECTED";

    public static final String STATUS_ALL = "Todas";
    public static final String STATUS_SCHEDULED = "Programada";
    public static final String STATUS_WAITING = "En espera";
    public static final String STATUS_IN_PROGRESS = "En curso";
    public static final String STATUS_FINISHED = "Finalizada";
    public static final String STATUS_CANCELLED = "Cancelada";

    private ModuleHeaderPanel headerPanel;
    private CardLayout doctorCardLayout;
    private JPanel doctorContainer;
    private String activeTabId;
    private final List<ChangeListener> tabChangeListeners;

    // Izquierda (Mi agenda): Agenda asignada
    private JLabel agendaCountLabel;
    private JTextField agendaDateField;
    private JButton agendaDateButton;
    private JComboBox<String> agendaStatusCombo;
    private JButton agendaValidateButton;
    private JLabel agendaWarningLabel;
    private DefaultTableModel agendaTableModel;
    private JTable agendaTable;

    // Derecha superior: paciente seleccionado (solo botón Iniciar consulta)
    private CardLayout patientCardLayout;
    private JPanel patientCardContainer;
    private JLabel patientNameLabel;
    private JLabel patientDetailsLabel;
    private JLabel appointmentStatusBadge;
    private JButton startConsultationButton;

    // Derecha inferior: atención clínica y pestañas de órdenes
    private JTextArea evaluationTextArea;
    private JLabel clinicalWarningLabel;
    private JTabbedPane ordersTabbedPane;

    // Pestaña 1: Servicios adicionales (sin precios)
    private JComboBox<AdditionalService> serviceCombo;
    private JSpinner serviceQuantitySpinner;
    private JButton addServiceButton;
    private DefaultTableModel authorizedServicesTableModel;
    private JTable authorizedServicesTable;

    // Pestaña 2: Medicamentos recetados (sin precios)
    private JComboBox<Medication> medicationCombo;
    private JSpinner medicationQuantitySpinner;
    private JTextField dosageField;
    private JTextField frequencyField;
    private JTextField durationField;
    private JTextField medicationNotesField;
    private JButton addMedicationButton;
    private DefaultTableModel prescribedMedsTableModel;
    private JTable prescribedMedsTable;

    // Pie clínico
    private JLabel clinicalSummaryLabel;
    private JButton saveAndFinishButton;

    // Historial de atenciones
    private JTextField historyPatientField;
    private JTextField historyDateField;
    private JButton historyDateButton;
    private JComboBox<String> historyStatusCombo;
    private JButton historyFilterButton;
    private JButton historyClearButton;
    private JLabel historyWarningLabel;
    private JLabel historyCountLabel;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;

    public DoctorPanel() {
        this.tabChangeListeners = new ArrayList<ChangeListener>();
        this.activeTabId = TAB_AGENDA;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UiStyleHelper.BG_APP);

        headerPanel = new ModuleHeaderPanel("Dr. Gerardo Ordóñez", "Médico");
        add(headerPanel, BorderLayout.NORTH);

        doctorCardLayout = new CardLayout();
        doctorContainer = new JPanel(doctorCardLayout);
        doctorContainer.setBackground(UiStyleHelper.BG_APP);

        doctorContainer.add(buildAgendaView(), TAB_AGENDA);
        doctorContainer.add(buildHistoryView(), TAB_HISTORY);

        add(doctorContainer, BorderLayout.CENTER);
    }

    private JPanel buildAgendaView() {
        JPanel view = new JPanel(new GridBagLayout());
        view.setBackground(UiStyleHelper.BG_APP);
        view.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        JPanel leftColumn = buildAgendaLeftCard();
        leftColumn.setPreferredSize(new Dimension(0, 0));
        gbc.gridx = 0;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 14);
        view.add(leftColumn, gbc);

        JPanel rightColumn = buildAgendaRightColumn();
        rightColumn.setPreferredSize(new Dimension(0, 0));
        gbc.gridx = 1;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 0);
        view.add(rightColumn, gbc);

        return view;
    }

    private JPanel buildAgendaLeftCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Agenda asignada");
        title.setFont(ResourceManager.getBoldFont(22f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        agendaCountLabel = new JLabel("(0 citas)");
        agendaCountLabel.setFont(ResourceManager.getRegularFont(14f));
        agendaCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);

        titleRow.add(title);
        titleRow.add(agendaCountLabel);

        // Filtros Fecha y Estado
        JPanel filtersGrid = new JPanel(new GridBagLayout());
        filtersGrid.setOpaque(false);
        filtersGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(4, 0, 2, 6);
        fgbc.anchor = GridBagConstraints.WEST;
        fgbc.fill = GridBagConstraints.HORIZONTAL;

        agendaDateField = new JTextField();
        UiStyleHelper.stylePillTextField(agendaDateField, "dd/MM/yyyy");
        agendaDateField.setPreferredSize(new Dimension(110, 34));

        agendaDateButton = new JButton(ResourceManager.loadIcon("calendario.png", 18, 18));
        UiStyleHelper.styleSecondaryButton(agendaDateButton);
        agendaDateButton.setPreferredSize(new Dimension(40, 34));
        agendaDateButton.setMargin(new Insets(0, 0, 0, 0));

        JPanel dateInput = new JPanel(new BorderLayout(4, 0));
        dateInput.setOpaque(false);
        dateInput.add(agendaDateField, BorderLayout.CENTER);
        dateInput.add(agendaDateButton, BorderLayout.EAST);

        agendaStatusCombo = new JComboBox<String>(new String[]{
            STATUS_ALL,
            STATUS_WAITING,
            STATUS_IN_PROGRESS,
            STATUS_SCHEDULED
        });
        UiStyleHelper.stylePillComboBox(agendaStatusCombo);
        agendaStatusCombo.setPreferredSize(new Dimension(115, 34));

        agendaValidateButton = new JButton("Validar");
        UiStyleHelper.styleSecondaryButton(agendaValidateButton);
        agendaValidateButton.setFont(ResourceManager.getBoldFont(13f));
        agendaValidateButton.setPreferredSize(new Dimension(88, 34));

        fgbc.gridx = 0;
        fgbc.gridy = 0;
        fgbc.weightx = 0.52;
        filtersGrid.add(createSmallLabel("Fecha"), fgbc);
        fgbc.gridy = 1;
        filtersGrid.add(dateInput, fgbc);

        fgbc.gridx = 1;
        fgbc.gridy = 0;
        fgbc.weightx = 0.48;
        fgbc.insets = new Insets(4, 0, 2, 0);
        filtersGrid.add(createSmallLabel("Estado"), fgbc);
        fgbc.gridy = 1;
        filtersGrid.add(agendaStatusCombo, fgbc);

        JPanel validateRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        validateRow.setOpaque(false);
        validateRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        validateRow.add(agendaValidateButton);

        agendaWarningLabel = new JLabel(" ");
        agendaWarningLabel.setFont(ResourceManager.getBoldFont(12f));
        agendaWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        agendaWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topStack.add(titleRow);
        topStack.add(Box.createVerticalStrut(6));
        topStack.add(filtersGrid);
        topStack.add(validateRow);
        topStack.add(agendaWarningLabel);

        agendaTableModel = new DefaultTableModel(
                new String[]{"Hora", "Paciente", "Tipo consulta", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        agendaTable = new JTable(agendaTableModel);
        UiStyleHelper.styleCleanTable(agendaTable);
        agendaTable.setRowHeight(44);
        agendaTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        agendaTable.getColumnModel().getColumn(0).setPreferredWidth(76);
        agendaTable.getColumnModel().getColumn(0).setMinWidth(68);
        agendaTable.getColumnModel().getColumn(1).setPreferredWidth(195);
        agendaTable.getColumnModel().getColumn(1).setMinWidth(155);
        agendaTable.getColumnModel().getColumn(2).setPreferredWidth(115);
        agendaTable.getColumnModel().getColumn(3).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(agendaTable);
        UiStyleHelper.styleTableScrollPane(scrollPane);

        card.add(topStack, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAgendaRightColumn() {
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);

        patientCardLayout = new CardLayout();
        patientCardContainer = new JPanel(patientCardLayout);
        patientCardContainer.setOpaque(false);
        patientCardContainer.add(buildPatientNoneCard(), PATIENT_NONE);
        patientCardContainer.add(buildPatientSelectedCard(), PATIENT_SELECTED);
        patientCardLayout.show(patientCardContainer, PATIENT_NONE);

        JPanel clinicalCard = buildClinicalAttentionCard();

        right.add(patientCardContainer, BorderLayout.NORTH);
        right.add(clinicalCard, BorderLayout.CENTER);
        return right;
    }

    private JPanel buildPatientNoneCard() {
        RoundedPanel banner = UiStyleHelper.createCardPanel(20);
        banner.setLayout(new FlowLayout(FlowLayout.LEFT, 18, 16));
        JLabel hint = new JLabel("Selecciona una cita de la agenda asignada para ver la ficha del paciente.");
        hint.setFont(ResourceManager.getRegularFont(14f));
        hint.setForeground(UiStyleHelper.TEXT_MUTED);
        banner.add(hint);
        return banner;
    }

    private JPanel buildPatientSelectedCard() {
        RoundedPanel banner = new RoundedPanel(24, UiStyleHelper.PRIMARY_TEAL, 2);
        banner.setBackground(UiStyleHelper.TEAL_PALE_BG);
        banner.setLayout(new BorderLayout(12, 4));
        banner.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 16));

        JPanel infoCol = new JPanel();
        infoCol.setLayout(new BoxLayout(infoCol, BoxLayout.Y_AXIS));
        infoCol.setOpaque(false);

        JPanel nameAndStatusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        nameAndStatusRow.setOpaque(false);
        nameAndStatusRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        patientNameLabel = new JLabel("");
        patientNameLabel.setFont(ResourceManager.getBoldFont(20f));
        patientNameLabel.setForeground(UiStyleHelper.TEXT_DARK);

        appointmentStatusBadge = new JLabel("Programada");
        UiStyleHelper.styleStatusLabel(appointmentStatusBadge, "PROGRAMADA");

        nameAndStatusRow.add(patientNameLabel);
        nameAndStatusRow.add(appointmentStatusBadge);

        patientDetailsLabel = new JLabel("");
        patientDetailsLabel.setFont(ResourceManager.getRegularFont(13f));
        patientDetailsLabel.setForeground(new Color(55, 65, 81));
        patientDetailsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        patientDetailsLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 0, 0));

        infoCol.add(nameAndStatusRow);
        infoCol.add(patientDetailsLabel);

        JPanel buttonsCol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttonsCol.setOpaque(false);

        startConsultationButton = new JButton("Iniciar consulta");
        UiStyleHelper.stylePrimaryButton(startConsultationButton);
        startConsultationButton.setFont(ResourceManager.getBoldFont(13f));
        startConsultationButton.setPreferredSize(new Dimension(150, 34));
        startConsultationButton.setEnabled(false);

        buttonsCol.add(startConsultationButton);

        banner.add(infoCol, BorderLayout.CENTER);
        banner.add(buttonsCol, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildClinicalAttentionCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Evaluación médica y diagnóstico
        JPanel evalSection = new JPanel(new BorderLayout(0, 6));
        evalSection.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        JLabel sectionTitle = new JLabel("Atención clínica");
        sectionTitle.setFont(ResourceManager.getBoldFont(22f));
        sectionTitle.setForeground(UiStyleHelper.TEXT_DARK);
        clinicalWarningLabel = new JLabel(" ");
        clinicalWarningLabel.setFont(ResourceManager.getBoldFont(13f));
        clinicalWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        headerRow.add(sectionTitle, BorderLayout.WEST);
        headerRow.add(clinicalWarningLabel, BorderLayout.EAST);

        JPanel textAreaWrapper = new JPanel(new BorderLayout(0, 4));
        textAreaWrapper.setOpaque(false);
        textAreaWrapper.add(createSmallLabel("Evaluación médica y diagnóstico *"), BorderLayout.NORTH);

        evaluationTextArea = new JTextArea(3, 40);
        evaluationTextArea.setFont(ResourceManager.getRegularFont(14f));
        evaluationTextArea.setForeground(UiStyleHelper.TEXT_DARK);
        evaluationTextArea.setLineWrap(true);
        evaluationTextArea.setWrapStyleWord(true);
        evaluationTextArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane evalScroll = new JScrollPane(evaluationTextArea);
        evalScroll.setBorder(BorderFactory.createLineBorder(UiStyleHelper.BORDER_SOFT, 1));
        evalScroll.setPreferredSize(new Dimension(0, 90));
        textAreaWrapper.add(evalScroll, BorderLayout.CENTER);

        evalSection.add(headerRow, BorderLayout.NORTH);
        evalSection.add(textAreaWrapper, BorderLayout.CENTER);

        // Pestañas de órdenes: Servicios adicionales | Medicamentos recetados
        ordersTabbedPane = new JTabbedPane();
        ordersTabbedPane.setFont(ResourceManager.getBoldFont(14f));
        ordersTabbedPane.setBackground(Color.WHITE);
        ordersTabbedPane.addTab("Servicios adicionales", buildServicesTab());
        ordersTabbedPane.addTab("Medicamentos recetados", buildMedicationsTab());

        // Pie clínico sin precios
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiStyleHelper.BORDER_SOFT));

        clinicalSummaryLabel = new JLabel("Servicios autorizados: 0  \u2022  Medicamentos recetados: 0");
        clinicalSummaryLabel.setFont(ResourceManager.getBoldFont(14f));
        clinicalSummaryLabel.setForeground(UiStyleHelper.TEXT_DARK);
        clinicalSummaryLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel footerBtnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        footerBtnWrap.setOpaque(false);
        saveAndFinishButton = new JButton("Guardar evaluación y finalizar");
        UiStyleHelper.stylePrimaryButton(saveAndFinishButton);
        saveAndFinishButton.setPreferredSize(new Dimension(245, 38));
        saveAndFinishButton.setEnabled(false);
        footerBtnWrap.add(saveAndFinishButton);

        footer.add(clinicalSummaryLabel, BorderLayout.WEST);
        footer.add(footerBtnWrap, BorderLayout.EAST);

        card.add(evalSection, BorderLayout.NORTH);
        card.add(ordersTabbedPane, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildServicesTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 8));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));

        JPanel formRow = new JPanel(new GridBagLayout());
        formRow.setOpaque(false);
        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.insets = new Insets(2, 0, 4, 8);
        sgbc.anchor = GridBagConstraints.WEST;
        sgbc.fill = GridBagConstraints.HORIZONTAL;

        serviceCombo = new JComboBox<AdditionalService>();
        UiStyleHelper.stylePillComboBox(serviceCombo);
        serviceCombo.setPreferredSize(new Dimension(260, 36));

        serviceQuantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        serviceQuantitySpinner.setFont(ResourceManager.getRegularFont(14f));
        serviceQuantitySpinner.setPreferredSize(new Dimension(85, 36));

        addServiceButton = new JButton("Agregar servicio");
        UiStyleHelper.styleSecondaryButton(addServiceButton);
        addServiceButton.setFont(ResourceManager.getBoldFont(13f));
        addServiceButton.setPreferredSize(new Dimension(160, 36));

        sgbc.gridx = 0;
        sgbc.gridy = 0;
        sgbc.weightx = 0.62;
        formRow.add(createSmallLabel("Servicio"), sgbc);
        sgbc.gridy = 1;
        formRow.add(serviceCombo, sgbc);

        sgbc.gridx = 1;
        sgbc.gridy = 0;
        sgbc.weightx = 0.16;
        formRow.add(createSmallLabel("Cantidad"), sgbc);
        sgbc.gridy = 1;
        formRow.add(serviceQuantitySpinner, sgbc);

        sgbc.gridx = 2;
        sgbc.gridy = 0;
        sgbc.weightx = 0.22;
        sgbc.insets = new Insets(2, 0, 4, 0);
        formRow.add(new JLabel(" "), sgbc);
        sgbc.gridy = 1;
        formRow.add(addServiceButton, sgbc);

        authorizedServicesTableModel = new DefaultTableModel(
                new String[]{"Servicio", "Cantidad", "Quitar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        authorizedServicesTable = new JTable(authorizedServicesTableModel);
        UiStyleHelper.styleCleanTable(authorizedServicesTable);
        authorizedServicesTable.setRowHeight(38);
        authorizedServicesTable.getColumnModel().getColumn(0).setPreferredWidth(340);
        authorizedServicesTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        authorizedServicesTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        authorizedServicesTable.getColumnModel().getColumn(2).setMinWidth(110);

        JScrollPane servicesScroll = new JScrollPane(authorizedServicesTable);
        UiStyleHelper.styleTableScrollPane(servicesScroll);

        tab.add(formRow, BorderLayout.NORTH);
        tab.add(servicesScroll, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildMedicationsTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 8));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints mgbc = new GridBagConstraints();
        mgbc.insets = new Insets(2, 0, 4, 8);
        mgbc.anchor = GridBagConstraints.WEST;
        mgbc.fill = GridBagConstraints.HORIZONTAL;

        medicationCombo = new JComboBox<Medication>();
        UiStyleHelper.stylePillComboBox(medicationCombo);
        medicationCombo.setPreferredSize(new Dimension(250, 34));

        medicationQuantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        medicationQuantitySpinner.setFont(ResourceManager.getRegularFont(14f));
        medicationQuantitySpinner.setPreferredSize(new Dimension(80, 34));

        dosageField = new JTextField();
        UiStyleHelper.stylePillTextField(dosageField, "Ej. 1 tableta");
        dosageField.setPreferredSize(new Dimension(130, 34));

        frequencyField = new JTextField();
        UiStyleHelper.stylePillTextField(frequencyField, "Ej. Cada 8 horas");
        frequencyField.setPreferredSize(new Dimension(135, 34));

        durationField = new JTextField();
        UiStyleHelper.stylePillTextField(durationField, "Ej. 5 días");
        durationField.setPreferredSize(new Dimension(110, 34));

        medicationNotesField = new JTextField();
        UiStyleHelper.stylePillTextField(medicationNotesField, "Indicaciones (opcional)");
        medicationNotesField.setPreferredSize(new Dimension(220, 34));

        addMedicationButton = new JButton("Agregar medicamento");
        UiStyleHelper.styleSecondaryButton(addMedicationButton);
        addMedicationButton.setFont(ResourceManager.getBoldFont(13f));
        addMedicationButton.setPreferredSize(new Dimension(180, 34));

        // Fila 1: Medicamento | Cantidad | Dosis | Frecuencia
        mgbc.gridx = 0;
        mgbc.gridy = 0;
        mgbc.weightx = 0.40;
        formGrid.add(createSmallLabel("Medicamento *"), mgbc);
        mgbc.gridy = 1;
        formGrid.add(medicationCombo, mgbc);

        mgbc.gridx = 1;
        mgbc.gridy = 0;
        mgbc.weightx = 0.12;
        formGrid.add(createSmallLabel("Cantidad"), mgbc);
        mgbc.gridy = 1;
        formGrid.add(medicationQuantitySpinner, mgbc);

        mgbc.gridx = 2;
        mgbc.gridy = 0;
        mgbc.weightx = 0.24;
        formGrid.add(createSmallLabel("Dosis *"), mgbc);
        mgbc.gridy = 1;
        formGrid.add(dosageField, mgbc);

        mgbc.gridx = 3;
        mgbc.gridy = 0;
        mgbc.weightx = 0.24;
        mgbc.insets = new Insets(2, 0, 4, 0);
        formGrid.add(createSmallLabel("Frecuencia *"), mgbc);
        mgbc.gridy = 1;
        formGrid.add(frequencyField, mgbc);

        // Fila 2: Duración | Indicaciones | Botón Agregar medicamento
        mgbc.insets = new Insets(2, 0, 4, 8);
        mgbc.gridx = 0;
        mgbc.gridy = 2;
        mgbc.weightx = 0.22;
        formGrid.add(createSmallLabel("Duración *"), mgbc);
        mgbc.gridy = 3;
        formGrid.add(durationField, mgbc);

        mgbc.gridx = 1;
        mgbc.gridy = 2;
        mgbc.gridwidth = 2;
        mgbc.weightx = 0.54;
        formGrid.add(createSmallLabel("Indicaciones (opcional)"), mgbc);
        mgbc.gridy = 3;
        formGrid.add(medicationNotesField, mgbc);

        mgbc.gridwidth = 1;
        mgbc.gridx = 3;
        mgbc.gridy = 2;
        mgbc.weightx = 0.24;
        mgbc.insets = new Insets(2, 0, 4, 0);
        formGrid.add(new JLabel(" "), mgbc);
        mgbc.gridy = 3;
        formGrid.add(addMedicationButton, mgbc);

        prescribedMedsTableModel = new DefaultTableModel(
                new String[]{"Medicamento", "Cant.", "Dosis / Frecuencia", "Duración", "Indicaciones", "Quitar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };
        prescribedMedsTable = new JTable(prescribedMedsTableModel);
        UiStyleHelper.styleCleanTable(prescribedMedsTable);
        prescribedMedsTable.setRowHeight(38);
        prescribedMedsTable.getColumnModel().getColumn(0).setPreferredWidth(185);
        prescribedMedsTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        prescribedMedsTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        prescribedMedsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        prescribedMedsTable.getColumnModel().getColumn(4).setPreferredWidth(145);
        prescribedMedsTable.getColumnModel().getColumn(5).setPreferredWidth(105);
        prescribedMedsTable.getColumnModel().getColumn(5).setMinWidth(95);

        JScrollPane medsScroll = new JScrollPane(prescribedMedsTable);
        UiStyleHelper.styleTableScrollPane(medsScroll);

        tab.add(formGrid, BorderLayout.NORTH);
        tab.add(medsScroll, BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildHistoryView() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiStyleHelper.BG_APP);
        wrapper.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Historial de atenciones");
        title.setFont(ResourceManager.getBoldFont(24f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        historyCountLabel = new JLabel("(0 registros)");
        historyCountLabel.setFont(ResourceManager.getRegularFont(14f));
        historyCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);

        titleRow.add(title);
        titleRow.add(historyCountLabel);

        JPanel filtersRow = new JPanel(new GridBagLayout());
        filtersRow.setOpaque(false);
        filtersRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.anchor = GridBagConstraints.SOUTHWEST;
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.insets = new Insets(6, 0, 2, 12);

        historyPatientField = new JTextField();
        UiStyleHelper.stylePillTextField(historyPatientField, "Número de documento del paciente");
        historyPatientField.setPreferredSize(new Dimension(260, 36));

        historyDateField = new JTextField();
        UiStyleHelper.stylePillTextField(historyDateField, "dd/MM/yyyy");
        historyDateField.setPreferredSize(new Dimension(130, 36));

        historyDateButton = new JButton(ResourceManager.loadIcon("calendario.png", 18, 18));
        UiStyleHelper.styleSecondaryButton(historyDateButton);
        historyDateButton.setPreferredSize(new Dimension(42, 36));
        historyDateButton.setMargin(new Insets(0, 0, 0, 0));

        JPanel dateInput = new JPanel(new BorderLayout(4, 0));
        dateInput.setOpaque(false);
        dateInput.add(historyDateField, BorderLayout.CENTER);
        dateInput.add(historyDateButton, BorderLayout.EAST);

        historyStatusCombo = new JComboBox<String>(new String[]{
            STATUS_FINISHED,
            STATUS_IN_PROGRESS,
            STATUS_WAITING,
            STATUS_SCHEDULED,
            STATUS_CANCELLED,
            STATUS_ALL
        });
        UiStyleHelper.stylePillComboBox(historyStatusCombo);
        historyStatusCombo.setSelectedItem(STATUS_FINISHED);
        historyStatusCombo.setPreferredSize(new Dimension(150, 36));

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnGroup.setOpaque(false);

        historyClearButton = new JButton("Limpiar");
        UiStyleHelper.styleSecondaryButton(historyClearButton);
        historyClearButton.setPreferredSize(new Dimension(105, 36));

        historyFilterButton = new JButton("Buscar");
        UiStyleHelper.stylePrimaryButton(historyFilterButton);
        historyFilterButton.setPreferredSize(new Dimension(105, 36));

        btnGroup.add(historyClearButton);
        btnGroup.add(historyFilterButton);

        // Col 0: Documento del paciente
        fgbc.gridx = 0;
        fgbc.gridy = 0;
        fgbc.weightx = 0.36;
        filtersRow.add(createSmallLabel("Documento"), fgbc);
        fgbc.gridy = 1;
        filtersRow.add(historyPatientField, fgbc);

        // Col 1: Fecha
        fgbc.gridx = 1;
        fgbc.gridy = 0;
        fgbc.weightx = 0.22;
        filtersRow.add(createSmallLabel("Fecha"), fgbc);
        fgbc.gridy = 1;
        filtersRow.add(dateInput, fgbc);

        // Col 2: Estado
        fgbc.gridx = 2;
        fgbc.gridy = 0;
        fgbc.weightx = 0.20;
        filtersRow.add(createSmallLabel("Estado"), fgbc);
        fgbc.gridy = 1;
        filtersRow.add(historyStatusCombo, fgbc);

        // Col 3: Botones Limpiar + Buscar alineados a la base inferior
        fgbc.gridx = 3;
        fgbc.gridy = 0;
        fgbc.weightx = 0.22;
        fgbc.insets = new Insets(6, 0, 2, 0);
        filtersRow.add(new JLabel(" "), fgbc);
        fgbc.gridy = 1;
        fgbc.fill = GridBagConstraints.NONE;
        filtersRow.add(btnGroup, fgbc);

        historyWarningLabel = new JLabel(" ");
        historyWarningLabel.setFont(ResourceManager.getBoldFont(13f));
        historyWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        historyWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topStack.add(titleRow);
        topStack.add(filtersRow);
        topStack.add(historyWarningLabel);

        historyTableModel = new DefaultTableModel(
                new String[]{
                    "Fecha", "Hora", "Documento", "Paciente",
                    "Tipo de consulta", "Evaluación y diagnóstico", "Estado", "Acción"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        historyTable = new JTable(historyTableModel);
        UiStyleHelper.styleCleanTable(historyTable);
        historyTable.setRowHeight(48);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configureHistoryTableColumns();

        JScrollPane scrollPane = new JScrollPane(historyTable);
        UiStyleHelper.styleTableScrollPane(scrollPane);

        card.add(topStack, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private void configureHistoryTableColumns() {
        configureHistoryColumn(0, 96, 88, 110, SwingConstants.CENTER);
        configureHistoryColumn(1, 80, 72, 95, SwingConstants.CENTER);
        configureHistoryColumn(2, 118, 100, 140, SwingConstants.CENTER);
        configureHistoryColumn(3, 210, 160, Integer.MAX_VALUE, SwingConstants.LEFT);
        configureHistoryColumn(4, 155, 130, 220, SwingConstants.LEFT);
        configureHistoryColumn(5, 320, 210, Integer.MAX_VALUE, SwingConstants.LEFT);

        TableColumn statusCol = historyTable.getColumnModel().getColumn(6);
        statusCol.setPreferredWidth(116);
        statusCol.setMinWidth(105);
        statusCol.setMaxWidth(135);
        statusCol.setCellRenderer(new StatusPillTableCellRenderer());
        statusCol.setHeaderRenderer(new PaddedTableCellRenderer(SwingConstants.CENTER, true));

        TableColumn actionCol = historyTable.getColumnModel().getColumn(7);
        actionCol.setPreferredWidth(138);
        actionCol.setMinWidth(128);
        actionCol.setMaxWidth(155);
        actionCol.setHeaderRenderer(new PaddedTableCellRenderer(SwingConstants.CENTER, true));
    }

    private void configureHistoryColumn(int index, int prefWidth, int minWidth,
                                        int maxWidth, int alignment) {
        TableColumn col = historyTable.getColumnModel().getColumn(index);
        col.setPreferredWidth(prefWidth);
        col.setMinWidth(minWidth);
        if (maxWidth < Integer.MAX_VALUE) {
            col.setMaxWidth(maxWidth);
        }
        col.setCellRenderer(new PaddedTableCellRenderer(alignment, false));
        col.setHeaderRenderer(new PaddedTableCellRenderer(alignment, true));
    }

    private JLabel createSmallLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(ResourceManager.getBoldFont(13f));
        label.setForeground(UiStyleHelper.TEXT_DARK);
        return label;
    }

    // --- Métodos expuestos para DoctorController ---

    public ModuleHeaderPanel getHeaderPanel() {
        return headerPanel;
    }

    public void showDoctorTab(String tabId) {
        this.activeTabId = tabId;
        doctorCardLayout.show(doctorContainer, tabId);
        headerPanel.setActiveTab(tabId);
        ChangeEvent event = new ChangeEvent(this);
        for (int i = 0; i < tabChangeListeners.size(); i++) {
            tabChangeListeners.get(i).stateChanged(event);
        }
    }

    public String getActiveTabId() {
        return activeTabId;
    }

    public void addTabChangeListener(ChangeListener listener) {
        if (listener != null) {
            tabChangeListeners.add(listener);
        }
    }

    public void bindHistoryDetailAction(TableActionListener listener) {
        TableColumn col = historyTable.getColumnModel().getColumn(7);
        col.setCellRenderer(new ActionButtonRenderer());
        col.setCellEditor(new ActionButtonEditor(listener));
    }

    public void showPatientBanner(Patient patient, Appointment appointment) {
        if (patient == null || appointment == null) {
            patientCardLayout.show(patientCardContainer, PATIENT_NONE);
            return;
        }
        patientNameLabel.setText(patient.getName());
        patientDetailsLabel.setText("Documento: " + patient.getDocumentType() + " " + patient.getDocumentNumber()
                + "   |   Edad: " + patient.getAge() + " años"
                + "   |   Tipo de consulta: " + appointment.getConsultationTypeName());

        appointmentStatusBadge.setText(appointment.getStatus().getDisplayName());
        UiStyleHelper.styleStatusLabel(appointmentStatusBadge, appointment.getStatus().name());
        patientCardLayout.show(patientCardContainer, PATIENT_SELECTED);
    }

    public void setStartConsultationEnabled(boolean canStart) {
        startConsultationButton.setEnabled(canStart);
    }

    public void setClinicalFormEditable(boolean editable) {
        evaluationTextArea.setEditable(editable);
        if (editable) {
            evaluationTextArea.setBackground(Color.WHITE);
            evaluationTextArea.setForeground(UiStyleHelper.TEXT_DARK);
        } else {
            evaluationTextArea.setBackground(new Color(241, 245, 249));
            evaluationTextArea.setForeground(UiStyleHelper.TEXT_MUTED);
        }

        serviceCombo.setEnabled(editable);
        serviceQuantitySpinner.setEnabled(editable);
        addServiceButton.setEnabled(editable);

        medicationCombo.setEnabled(editable);
        medicationQuantitySpinner.setEnabled(editable);
        dosageField.setEnabled(editable);
        frequencyField.setEnabled(editable);
        durationField.setEnabled(editable);
        medicationNotesField.setEnabled(editable);
        addMedicationButton.setEnabled(editable);

        saveAndFinishButton.setEnabled(editable);
    }

    public void loadServicesCatalog(List<AdditionalService> services) {
        serviceCombo.removeAllItems();
        if (services != null) {
            for (int i = 0; i < services.size(); i++) {
                AdditionalService s = services.get(i);
                if (s.isActive()) {
                    serviceCombo.addItem(s);
                }
            }
        }
    }

    public void loadMedicationsCatalog(List<Medication> medications) {
        medicationCombo.removeAllItems();
        if (medications != null) {
            for (int i = 0; i < medications.size(); i++) {
                Medication m = medications.get(i);
                if (m.isActive()) {
                    medicationCombo.addItem(m);
                }
            }
        }
    }

    public void bindRemoveServiceAction(TableActionListener listener) {
        TableColumn col = authorizedServicesTable.getColumnModel().getColumn(2);
        col.setCellRenderer(new ActionButtonRenderer());
        col.setCellEditor(new ActionButtonEditor(listener));
    }

    public void bindRemoveMedicationAction(TableActionListener listener) {
        TableColumn col = prescribedMedsTable.getColumnModel().getColumn(5);
        col.setCellRenderer(new ActionButtonRenderer());
        col.setCellEditor(new ActionButtonEditor(listener));
    }

    public void setClinicalOrdersSummary(int servicesCount, int medicationsCount) {
        clinicalSummaryLabel.setText("Servicios autorizados: " + servicesCount
                + "  \u2022  Medicamentos recetados: " + medicationsCount);
    }

    public JTextField getAgendaDateField() {
        return agendaDateField;
    }

    public JButton getAgendaDateButton() {
        return agendaDateButton;
    }

    public JComboBox<String> getAgendaStatusCombo() {
        return agendaStatusCombo;
    }

    public JButton getAgendaValidateButton() {
        return agendaValidateButton;
    }

    public JLabel getAgendaWarningLabel() {
        return agendaWarningLabel;
    }

    public JLabel getAgendaCountLabel() {
        return agendaCountLabel;
    }

    public DefaultTableModel getAgendaTableModel() {
        return agendaTableModel;
    }

    public JTable getAgendaTable() {
        return agendaTable;
    }

    public JButton getStartConsultationButton() {
        return startConsultationButton;
    }

    public JTextArea getEvaluationTextArea() {
        return evaluationTextArea;
    }

    public JLabel getClinicalWarningLabel() {
        return clinicalWarningLabel;
    }

    public JComboBox<AdditionalService> getServiceCombo() {
        return serviceCombo;
    }

    public JSpinner getServiceQuantitySpinner() {
        return serviceQuantitySpinner;
    }

    public JButton getAddServiceButton() {
        return addServiceButton;
    }

    public DefaultTableModel getAuthorizedServicesTableModel() {
        return authorizedServicesTableModel;
    }

    public JComboBox<Medication> getMedicationCombo() {
        return medicationCombo;
    }

    public JSpinner getMedicationQuantitySpinner() {
        return medicationQuantitySpinner;
    }

    public JTextField getDosageField() {
        return dosageField;
    }

    public JTextField getFrequencyField() {
        return frequencyField;
    }

    public JTextField getDurationField() {
        return durationField;
    }

    public JTextField getMedicationNotesField() {
        return medicationNotesField;
    }

    public JButton getAddMedicationButton() {
        return addMedicationButton;
    }

    public DefaultTableModel getPrescribedMedsTableModel() {
        return prescribedMedsTableModel;
    }

    public JButton getSaveAndFinishButton() {
        return saveAndFinishButton;
    }

    public JTextField getHistoryPatientField() {
        return historyPatientField;
    }

    public JTextField getHistoryDateField() {
        return historyDateField;
    }

    public JButton getHistoryDateButton() {
        return historyDateButton;
    }

    public JComboBox<String> getHistoryStatusCombo() {
        return historyStatusCombo;
    }

    public JButton getHistoryFilterButton() {
        return historyFilterButton;
    }

    public JButton getHistoryClearButton() {
        return historyClearButton;
    }

    public JLabel getHistoryWarningLabel() {
        return historyWarningLabel;
    }

    public JLabel getHistoryCountLabel() {
        return historyCountLabel;
    }

    public DefaultTableModel getHistoryTableModel() {
        return historyTableModel;
    }

    public JTable getHistoryTable() {
        return historyTable;
    }
}
