package com.saludvital.view.panels;

import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.StatusPillTableCellRenderer;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

// Panel reutilizable con los 6 reportes gerenciales y barra de filtros dinámica sin ruido visual
public class ReportsPanel extends JPanel {

    public static final String REPORT_APPOINTMENTS = "Consulta de citas (fecha, especialidad y paciente)";
    public static final String REPORT_MONTHLY_INCOME = "Ingresos mensuales por servicios adicionales";
    public static final String REPORT_DEBTS = "Cartera y deudas pendientes";
    public static final String REPORT_REVENUE = "Facturación y recaudos por método de pago";
    public static final String REPORT_SPECIALTY_DEMAND = "Demanda por especialidad, servicios y cancelaciones";
    public static final String REPORT_MEDICATIONS = "Consumo de medicamentos recetados";

    public static final String CARD_APPOINTMENTS = "APPOINTMENTS";
    public static final String CARD_MONTHLY_INCOME = "MONTHLY_INCOME";
    public static final String CARD_DEBTS = "DEBTS";
    public static final String CARD_REVENUE = "REVENUE";
    public static final String CARD_SPECIALTY_DEMAND = "SPECIALTY_DEMAND";
    public static final String CARD_MEDICATIONS = "MEDICATIONS";

    public static final String ALL_SPECIALTIES_OPTION = "Todas";

    private static final String[] MONTHS = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private JComboBox<String> reportTypeCombo;
    private JComboBox<String> monthCombo;
    private JComboBox<Integer> yearCombo;
    private JComboBox<Object> specialtyFilterCombo;
    private JTextField patientDocField;
    private JButton generateButton;
    private JLabel warningLabel;

    // Contenedores individuales para ocultar completamente los filtros que no aplican
    private JPanel monthFilterBox;
    private JPanel yearFilterBox;
    private JPanel specialtyFilterBox;
    private JPanel patientDocFilterBox;

    private CardLayout reportCardLayout;
    private JPanel reportContainer;

    // Reporte 1: Consulta de citas (fecha, especialidad y paciente)
    private JLabel apptCountLabel;
    private DefaultTableModel apptTableModel;
    private JTable apptTable;

    // Reporte 2: Ingresos mensuales por servicios adicionales
    private JLabel monthlyIncomeCountLabel;
    private DefaultTableModel monthlyIncomeTableModel;
    private JTable monthlyIncomeTable;
    private JLabel monthlyIncomeTotalLabel;

    // Reporte 3: Cartera y deudas pendientes
    private JLabel totalDebtKpiLabel;
    private JLabel debtorsCountKpiLabel;
    private JLabel pendingInvoicesKpiLabel;
    private DefaultTableModel debtsTableModel;
    private JTable debtsTable;

    // Reporte 4: Facturación y recaudos por método de pago
    private JLabel monthBilledKpiLabel;
    private JLabel monthCollectedKpiLabel;
    private JLabel monthPendingKpiLabel;
    private DefaultTableModel paymentMethodTableModel;
    private JTable paymentMethodTable;
    private DefaultTableModel categoryRevenueTableModel;
    private JTable categoryRevenueTable;

    // Reporte 5: Demanda por especialidad, servicios y cancelaciones
    private JLabel totalApptsKpiLabel;
    private JLabel topServiceKpiLabel;
    private JLabel cancellationRateKpiLabel;
    private DefaultTableModel specialtySummaryTableModel;
    private JTable specialtySummaryTable;
    private DefaultTableModel doctorProductivityTableModel;
    private JTable doctorProductivityTable;
    private DefaultTableModel serviceRankingTableModel;
    private JTable serviceRankingTable;

    // Reporte 6: Consumo de medicamentos recetados
    private JLabel totalUnitsMedsKpiLabel;
    private JLabel distinctMedsKpiLabel;
    private JLabel medsValueKpiLabel;
    private DefaultTableModel medicationsUsageTableModel;
    private JTable medicationsUsageTable;

    public ReportsPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 12));
        setBackground(UiStyleHelper.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        add(buildFilterBar(), BorderLayout.NORTH);

        reportCardLayout = new CardLayout();
        reportContainer = new JPanel(reportCardLayout);
        reportContainer.setOpaque(false);

        reportContainer.add(buildAppointmentsCard(), CARD_APPOINTMENTS);
        reportContainer.add(buildMonthlyIncomeCard(), CARD_MONTHLY_INCOME);
        reportContainer.add(buildDebtsCard(), CARD_DEBTS);
        reportContainer.add(buildRevenueCard(), CARD_REVENUE);
        reportContainer.add(buildSpecialtyDemandCard(), CARD_SPECIALTY_DEMAND);
        reportContainer.add(buildMedicationsCard(), CARD_MEDICATIONS);

        reportCardLayout.show(reportContainer, CARD_APPOINTMENTS);
        add(reportContainer, BorderLayout.CENTER);
    }

    private JPanel buildFilterBar() {
        RoundedPanel bar = UiStyleHelper.createCardPanel(18);
        bar.setLayout(new BoxLayout(bar, BoxLayout.Y_AXIS));
        bar.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JLabel title = new JLabel("Reportes gerenciales");
        title.setFont(ResourceManager.getBoldFont(24f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        reportTypeCombo = new JComboBox<String>(new String[]{
            REPORT_APPOINTMENTS,
            REPORT_MONTHLY_INCOME,
            REPORT_DEBTS,
            REPORT_REVENUE,
            REPORT_SPECIALTY_DEMAND,
            REPORT_MEDICATIONS
        });
        UiStyleHelper.stylePillComboBox(reportTypeCombo);
        reportTypeCombo.setPreferredSize(new Dimension(340, 36));
        JPanel typeBox = createFilterBox("Tipo de reporte", reportTypeCombo);

        monthCombo = new JComboBox<String>(MONTHS);
        UiStyleHelper.stylePillComboBox(monthCombo);
        monthCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        monthCombo.setPreferredSize(new Dimension(125, 36));
        monthFilterBox = createFilterBox("Mes", monthCombo);

        yearCombo = new JComboBox<Integer>(new Integer[]{2025, 2026, 2027});
        UiStyleHelper.stylePillComboBox(yearCombo);
        yearCombo.setSelectedItem(Integer.valueOf(LocalDate.now().getYear()));
        yearCombo.setPreferredSize(new Dimension(88, 36));
        yearFilterBox = createFilterBox("Año", yearCombo);

        specialtyFilterCombo = new JComboBox<Object>();
        specialtyFilterCombo.addItem(ALL_SPECIALTIES_OPTION);
        UiStyleHelper.stylePillComboBox(specialtyFilterCombo);
        specialtyFilterCombo.setPreferredSize(new Dimension(170, 36));
        specialtyFilterBox = createFilterBox("Especialidad", specialtyFilterCombo);

        patientDocField = new JTextField();
        UiStyleHelper.stylePillTextField(patientDocField, "Documento (opcional)");
        patientDocField.setPreferredSize(new Dimension(170, 36));
        patientDocFilterBox = createFilterBox("Documento paciente", patientDocField);

        generateButton = new JButton("Generar reporte");
        UiStyleHelper.stylePrimaryButton(generateButton);
        generateButton.setPreferredSize(new Dimension(150, 36));
        JPanel buttonBox = createFilterBox(" ", generateButton);

        row.add(typeBox);
        row.add(monthFilterBox);
        row.add(yearFilterBox);
        row.add(specialtyFilterBox);
        row.add(patientDocFilterBox);
        row.add(buttonBox);

        warningLabel = new JLabel(" ");
        warningLabel.setFont(ResourceManager.getBoldFont(13f));
        warningLabel.setForeground(UiStyleHelper.AMBER_FG);
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        bar.add(title);
        bar.add(Box.createVerticalStrut(4));
        bar.add(row);
        bar.add(Box.createVerticalStrut(2));
        bar.add(warningLabel);
        return bar;
    }

    private JPanel createFilterBox(String labelText, Component input) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(ResourceManager.getBoldFont(12f));
        label.setForeground(UiStyleHelper.TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (input instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) input).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        box.add(label);
        box.add(Box.createVerticalStrut(3));
        box.add(input);
        return box;
    }

    private JPanel buildAppointmentsCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Auditoría de citas");
        title.setFont(ResourceManager.getBoldFont(20f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        apptCountLabel = new JLabel("(0 citas)");
        apptCountLabel.setFont(ResourceManager.getRegularFont(14f));
        apptCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        header.add(title);
        header.add(apptCountLabel);

        apptTableModel = createReadOnlyModel(new String[]{
            "Fecha", "Hora", "Documento", "Paciente", "Especialidad",
            "Tipo de consulta", "Médico", "Estado"
        });
        apptTable = new JTable(apptTableModel);
        UiStyleHelper.styleCleanTable(apptTable);
        apptTable.setRowHeight(38);
        apptTable.getColumnModel().getColumn(0).setPreferredWidth(92);
        apptTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        apptTable.getColumnModel().getColumn(2).setPreferredWidth(115);
        apptTable.getColumnModel().getColumn(3).setPreferredWidth(195);
        apptTable.getColumnModel().getColumn(4).setPreferredWidth(135);
        apptTable.getColumnModel().getColumn(5).setPreferredWidth(145);
        apptTable.getColumnModel().getColumn(6).setPreferredWidth(170);
        apptTable.getColumnModel().getColumn(7).setPreferredWidth(115);
        apptTable.getColumnModel().getColumn(7).setCellRenderer(new StatusPillTableCellRenderer());

        JScrollPane scroll = new JScrollPane(apptTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMonthlyIncomeCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Consolidado mensual por servicios adicionales");
        title.setFont(ResourceManager.getBoldFont(20f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        monthlyIncomeCountLabel = new JLabel("(0 servicios)");
        monthlyIncomeCountLabel.setFont(ResourceManager.getRegularFont(14f));
        monthlyIncomeCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        header.add(title);
        header.add(monthlyIncomeCountLabel);

        monthlyIncomeTableModel = createReadOnlyModel(
                new String[]{"Servicio adicional", "Categoría", "Cantidad", "Valor unitario", "Total"});
        monthlyIncomeTable = new JTable(monthlyIncomeTableModel);
        UiStyleHelper.styleCleanTable(monthlyIncomeTable);
        monthlyIncomeTable.setRowHeight(40);
        monthlyIncomeTable.getColumnModel().getColumn(0).setPreferredWidth(250);
        monthlyIncomeTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        monthlyIncomeTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        monthlyIncomeTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        monthlyIncomeTable.getColumnModel().getColumn(4).setPreferredWidth(130);

        JScrollPane scroll = new JScrollPane(monthlyIncomeTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiStyleHelper.BORDER_SOFT));
        monthlyIncomeTotalLabel = new JLabel("Total general del mes: $0");
        monthlyIncomeTotalLabel.setFont(ResourceManager.getBoldFont(19f));
        monthlyIncomeTotalLabel.setForeground(UiStyleHelper.PRIMARY_TEAL);
        footer.add(monthlyIncomeTotalLabel);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildDebtsCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);

        totalDebtKpiLabel = new JLabel("$0", SwingConstants.CENTER);
        debtorsCountKpiLabel = new JLabel("0", SwingConstants.CENTER);
        pendingInvoicesKpiLabel = new JLabel("0", SwingConstants.CENTER);

        kpiRow.add(createKpiCard("Total cartera pendiente", totalDebtKpiLabel, UiStyleHelper.DANGER_RED));
        kpiRow.add(createKpiCard("Pacientes con deuda", debtorsCountKpiLabel, UiStyleHelper.AMBER_FG));
        kpiRow.add(createKpiCard("Facturas con saldo", pendingInvoicesKpiLabel, UiStyleHelper.PRIMARY_TEAL));

        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Detalle de cartera y facturas con saldo pendiente");
        title.setFont(ResourceManager.getBoldFont(18f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        debtsTableModel = createReadOnlyModel(new String[]{
            "Factura", "Fecha", "Documento", "Paciente", "Categoría",
            "Total", "Pagado", "Saldo pendiente", "Estado"
        });
        debtsTable = new JTable(debtsTableModel);
        UiStyleHelper.styleCleanTable(debtsTable);
        debtsTable.setRowHeight(36);
        debtsTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        debtsTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        debtsTable.getColumnModel().getColumn(2).setPreferredWidth(115);
        debtsTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        debtsTable.getColumnModel().getColumn(4).setPreferredWidth(135);
        debtsTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        debtsTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        debtsTable.getColumnModel().getColumn(7).setPreferredWidth(115);
        debtsTable.getColumnModel().getColumn(8).setPreferredWidth(85);

        JScrollPane scroll = new JScrollPane(debtsTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRevenueCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);

        monthBilledKpiLabel = new JLabel("$0", SwingConstants.CENTER);
        monthCollectedKpiLabel = new JLabel("$0", SwingConstants.CENTER);
        monthPendingKpiLabel = new JLabel("$0", SwingConstants.CENTER);

        kpiRow.add(createKpiCard("Facturado del mes", monthBilledKpiLabel, UiStyleHelper.PRIMARY_TEAL));
        kpiRow.add(createKpiCard("Recaudado del mes", monthCollectedKpiLabel, UiStyleHelper.MINT_FG));
        kpiRow.add(createKpiCard("Saldo por cobrar", monthPendingKpiLabel, UiStyleHelper.AMBER_FG));

        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesRow.setOpaque(false);

        RoundedPanel methodCard = UiStyleHelper.createCardPanel(18);
        methodCard.setLayout(new BorderLayout(0, 8));
        methodCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel methodTitle = new JLabel("Desglose por método de pago");
        methodTitle.setFont(ResourceManager.getBoldFont(18f));
        methodTitle.setForeground(UiStyleHelper.TEXT_DARK);
        paymentMethodTableModel = createReadOnlyModel(
                new String[]{"Método de pago", "Pagos", "Total recaudado", "% Participación"});
        paymentMethodTable = new JTable(paymentMethodTableModel);
        UiStyleHelper.styleCleanTable(paymentMethodTable);
        paymentMethodTable.setRowHeight(36);
        JScrollPane methodScroll = new JScrollPane(paymentMethodTable);
        UiStyleHelper.styleTableScrollPane(methodScroll);
        methodCard.add(methodTitle, BorderLayout.NORTH);
        methodCard.add(methodScroll, BorderLayout.CENTER);

        RoundedPanel catCard = UiStyleHelper.createCardPanel(18);
        catCard.setLayout(new BorderLayout(0, 8));
        catCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel catTitle = new JLabel("Ingresos por categoría de paciente");
        catTitle.setFont(ResourceManager.getBoldFont(18f));
        catTitle.setForeground(UiStyleHelper.TEXT_DARK);
        categoryRevenueTableModel = createReadOnlyModel(
                new String[]{"Categoría", "Facturas", "Facturado", "Recaudado", "Pendiente"});
        categoryRevenueTable = new JTable(categoryRevenueTableModel);
        UiStyleHelper.styleCleanTable(categoryRevenueTable);
        categoryRevenueTable.setRowHeight(36);
        JScrollPane catScroll = new JScrollPane(categoryRevenueTable);
        UiStyleHelper.styleTableScrollPane(catScroll);
        catCard.add(catTitle, BorderLayout.NORTH);
        catCard.add(catScroll, BorderLayout.CENTER);

        tablesRow.add(methodCard);
        tablesRow.add(catCard);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(tablesRow, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSpecialtyDemandCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);

        totalApptsKpiLabel = new JLabel("0", SwingConstants.CENTER);
        topServiceKpiLabel = new JLabel("Sin registros", SwingConstants.CENTER);
        cancellationRateKpiLabel = new JLabel("0.0%", SwingConstants.CENTER);

        kpiRow.add(createKpiCard("Citas del mes", totalApptsKpiLabel, UiStyleHelper.PRIMARY_TEAL));
        kpiRow.add(createKpiCard("Servicio más solicitado", topServiceKpiLabel, UiStyleHelper.MINT_FG));
        kpiRow.add(createKpiCard("Tasa de cancelación", cancellationRateKpiLabel, UiStyleHelper.AMBER_FG));

        JTabbedPane tabbed = new JTabbedPane();
        tabbed.setFont(ResourceManager.getBoldFont(14f));
        tabbed.setBackground(UiStyleHelper.BG_APP);

        // Pestaña 1: Especialidades y médicos
        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesRow.setOpaque(false);
        tablesRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        RoundedPanel specCard = UiStyleHelper.createCardPanel(18);
        specCard.setLayout(new BorderLayout(0, 8));
        specCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel specTitle = new JLabel("Resumen por especialidad");
        specTitle.setFont(ResourceManager.getBoldFont(18f));
        specTitle.setForeground(UiStyleHelper.TEXT_DARK);
        specialtySummaryTableModel = createReadOnlyModel(
                new String[]{"Especialidad", "Médicos", "Total citas", "Finalizadas", "Canceladas", "% Cancelación"});
        specialtySummaryTable = new JTable(specialtySummaryTableModel);
        UiStyleHelper.styleCleanTable(specialtySummaryTable);
        specialtySummaryTable.setRowHeight(36);
        JScrollPane specScroll = new JScrollPane(specialtySummaryTable);
        UiStyleHelper.styleTableScrollPane(specScroll);
        specCard.add(specTitle, BorderLayout.NORTH);
        specCard.add(specScroll, BorderLayout.CENTER);

        RoundedPanel docCard = UiStyleHelper.createCardPanel(18);
        docCard.setLayout(new BorderLayout(0, 8));
        docCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel docTitle = new JLabel("Productividad por médico");
        docTitle.setFont(ResourceManager.getBoldFont(18f));
        docTitle.setForeground(UiStyleHelper.TEXT_DARK);
        doctorProductivityTableModel = createReadOnlyModel(
                new String[]{"Médico", "Especialidad", "Total citas", "Finalizadas", "Activas"});
        doctorProductivityTable = new JTable(doctorProductivityTableModel);
        UiStyleHelper.styleCleanTable(doctorProductivityTable);
        doctorProductivityTable.setRowHeight(36);
        JScrollPane docScroll = new JScrollPane(doctorProductivityTable);
        UiStyleHelper.styleTableScrollPane(docScroll);
        docCard.add(docTitle, BorderLayout.NORTH);
        docCard.add(docScroll, BorderLayout.CENTER);

        tablesRow.add(specCard);
        tablesRow.add(docCard);

        // Pestaña 2: Ranking de servicios adicionales solicitados
        RoundedPanel rankCard = UiStyleHelper.createCardPanel(18);
        rankCard.setLayout(new BorderLayout(0, 8));
        rankCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel rankTitle = new JLabel("Ranking de servicios más solicitados");
        rankTitle.setFont(ResourceManager.getBoldFont(18f));
        rankTitle.setForeground(UiStyleHelper.TEXT_DARK);
        serviceRankingTableModel = createReadOnlyModel(
                new String[]{"Pos.", "Servicio", "Cantidad", "Ingresos"});
        serviceRankingTable = new JTable(serviceRankingTableModel);
        UiStyleHelper.styleCleanTable(serviceRankingTable);
        serviceRankingTable.setRowHeight(36);
        JScrollPane rankScroll = new JScrollPane(serviceRankingTable);
        UiStyleHelper.styleTableScrollPane(rankScroll);
        rankCard.add(rankTitle, BorderLayout.NORTH);
        rankCard.add(rankScroll, BorderLayout.CENTER);

        tabbed.addTab("Especialidades y médicos", tablesRow);
        tabbed.addTab("Ranking de servicios solicitados", rankCard);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(tabbed, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMedicationsCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);

        totalUnitsMedsKpiLabel = new JLabel("0", SwingConstants.CENTER);
        distinctMedsKpiLabel = new JLabel("0", SwingConstants.CENTER);
        medsValueKpiLabel = new JLabel("$0", SwingConstants.CENTER);

        kpiRow.add(createKpiCard("Unidades recetadas", totalUnitsMedsKpiLabel, UiStyleHelper.PRIMARY_TEAL));
        kpiRow.add(createKpiCard("Medicamentos distintos", distinctMedsKpiLabel, UiStyleHelper.AMBER_FG));
        kpiRow.add(createKpiCard("Valor estimado recetas", medsValueKpiLabel, UiStyleHelper.MINT_FG));

        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Ranking mensual de medicamentos recetados");
        title.setFont(ResourceManager.getBoldFont(18f));
        title.setForeground(UiStyleHelper.TEXT_DARK);

        medicationsUsageTableModel = createReadOnlyModel(new String[]{
            "Pos.", "Medicamento", "Presentación", "Vía", "Recetas", "Unidades", "Valor estimado"
        });
        medicationsUsageTable = new JTable(medicationsUsageTableModel);
        UiStyleHelper.styleCleanTable(medicationsUsageTable);
        medicationsUsageTable.setRowHeight(36);
        medicationsUsageTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        medicationsUsageTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        medicationsUsageTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        medicationsUsageTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        medicationsUsageTable.getColumnModel().getColumn(4).setPreferredWidth(85);
        medicationsUsageTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        medicationsUsageTable.getColumnModel().getColumn(6).setPreferredWidth(130);

        JScrollPane scroll = new JScrollPane(medicationsUsageTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private RoundedPanel createKpiCard(String caption, JLabel valueLabel, java.awt.Color accent) {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel(caption, SwingConstants.CENTER);
        title.setFont(ResourceManager.getBoldFont(14f));
        title.setForeground(UiStyleHelper.TEXT_MUTED);

        valueLabel.setFont(ResourceManager.getBoldFont(24f));
        valueLabel.setForeground(accent);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel createReadOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void loadSpecialtiesFilter(List<ClinicalSpecialty> specialties) {
        specialtyFilterCombo.removeAllItems();
        specialtyFilterCombo.addItem(ALL_SPECIALTIES_OPTION);
        if (specialties != null) {
            for (int i = 0; i < specialties.size(); i++) {
                ClinicalSpecialty spec = specialties.get(i);
                if (spec.isActive()) {
                    specialtyFilterCombo.addItem(spec);
                }
            }
        }
        specialtyFilterCombo.setSelectedIndex(0);
    }

    public void setFilterVisibility(boolean showMonthYear, boolean showSpecialty, boolean showPatientDoc) {
        monthFilterBox.setVisible(showMonthYear);
        yearFilterBox.setVisible(showMonthYear);
        specialtyFilterBox.setVisible(showSpecialty);
        patientDocFilterBox.setVisible(showPatientDoc);
        revalidate();
        repaint();
    }

    public void showReportCard(String cardName) {
        reportCardLayout.show(reportContainer, cardName);
    }

    public JComboBox<String> getReportTypeCombo() {
        return reportTypeCombo;
    }

    public JComboBox<String> getMonthCombo() {
        return monthCombo;
    }

    public JComboBox<Integer> getYearCombo() {
        return yearCombo;
    }

    public JComboBox<Object> getSpecialtyFilterCombo() {
        return specialtyFilterCombo;
    }

    public JTextField getPatientDocField() {
        return patientDocField;
    }

    public JButton getGenerateButton() {
        return generateButton;
    }

    public JLabel getWarningLabel() {
        return warningLabel;
    }

    public JLabel getApptCountLabel() {
        return apptCountLabel;
    }

    public DefaultTableModel getApptTableModel() {
        return apptTableModel;
    }

    public JLabel getMonthlyIncomeCountLabel() {
        return monthlyIncomeCountLabel;
    }

    public DefaultTableModel getMonthlyIncomeTableModel() {
        return monthlyIncomeTableModel;
    }

    public JLabel getMonthlyIncomeTotalLabel() {
        return monthlyIncomeTotalLabel;
    }

    public JLabel getTotalDebtKpiLabel() {
        return totalDebtKpiLabel;
    }

    public JLabel getDebtorsCountKpiLabel() {
        return debtorsCountKpiLabel;
    }

    public JLabel getPendingInvoicesKpiLabel() {
        return pendingInvoicesKpiLabel;
    }

    public DefaultTableModel getDebtsTableModel() {
        return debtsTableModel;
    }

    public JLabel getMonthBilledKpiLabel() {
        return monthBilledKpiLabel;
    }

    public JLabel getMonthCollectedKpiLabel() {
        return monthCollectedKpiLabel;
    }

    public JLabel getMonthPendingKpiLabel() {
        return monthPendingKpiLabel;
    }

    public DefaultTableModel getPaymentMethodTableModel() {
        return paymentMethodTableModel;
    }

    public DefaultTableModel getCategoryRevenueTableModel() {
        return categoryRevenueTableModel;
    }

    public JLabel getTotalApptsKpiLabel() {
        return totalApptsKpiLabel;
    }

    public JLabel getTopServiceKpiLabel() {
        return topServiceKpiLabel;
    }

    public JLabel getCancellationRateKpiLabel() {
        return cancellationRateKpiLabel;
    }

    public DefaultTableModel getSpecialtySummaryTableModel() {
        return specialtySummaryTableModel;
    }

    public DefaultTableModel getDoctorProductivityTableModel() {
        return doctorProductivityTableModel;
    }

    public DefaultTableModel getServiceRankingTableModel() {
        return serviceRankingTableModel;
    }

    public JLabel getTotalUnitsMedsKpiLabel() {
        return totalUnitsMedsKpiLabel;
    }

    public JLabel getDistinctMedsKpiLabel() {
        return distinctMedsKpiLabel;
    }

    public JLabel getMedsValueKpiLabel() {
        return medsValueKpiLabel;
    }

    public DefaultTableModel getMedicationsUsageTableModel() {
        return medicationsUsageTableModel;
    }
}
