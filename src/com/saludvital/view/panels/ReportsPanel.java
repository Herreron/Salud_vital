package com.saludvital.view.panels;

import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.RoundedPanel;
import com.saludvital.view.components.UiStyleHelper;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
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
import javax.swing.table.DefaultTableModel;

// Panel reutilizable con los 8 reportes gerenciales del sistema
public class ReportsPanel extends JPanel {

    public static final String REPORT_CATALOG = "Servicios y especialidades";
    public static final String REPORT_PATIENT_APPT = "Citas por paciente";
    public static final String REPORT_MONTHLY_INCOME = "Ingresos mensuales por servicios adicionales";
    public static final String REPORT_STATS = "Ocupación médica, demanda y cancelaciones";
    public static final String REPORT_DEBTS = "Cartera y deudas pendientes";
    public static final String REPORT_REVENUE = "Facturación y recaudos por método de pago";
    public static final String REPORT_SPECIALTY_DEMAND = "Demanda por especialidad y productividad médica";
    public static final String REPORT_MEDICATIONS = "Consumo de medicamentos recetados";

    public static final String CARD_CATALOG = "CATALOG";
    public static final String CARD_PATIENT_APPT = "PATIENT_APPT";
    public static final String CARD_MONTHLY_INCOME = "MONTHLY_INCOME";
    public static final String CARD_STATS = "STATS";
    public static final String CARD_DEBTS = "DEBTS";
    public static final String CARD_REVENUE = "REVENUE";
    public static final String CARD_SPECIALTY_DEMAND = "SPECIALTY_DEMAND";
    public static final String CARD_MEDICATIONS = "MEDICATIONS";

    private static final String[] MONTHS = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private JComboBox<String> reportTypeCombo;
    private JComboBox<String> monthCombo;
    private JComboBox<Integer> yearCombo;
    private JTextField patientDocField;
    private JButton generateButton;
    private JLabel warningLabel;

    private CardLayout reportCardLayout;
    private JPanel reportContainer;

    // Reporte 1: Servicios y especialidades
    private JLabel catalogCountLabel;
    private DefaultTableModel catalogTableModel;
    private JTable catalogTable;

    // Reporte 2: Citas por paciente
    private JLabel patientApptCountLabel;
    private DefaultTableModel patientApptTableModel;
    private JTable patientApptTable;

    // Reporte 3: Ingresos mensuales
    private JLabel monthlyIncomeCountLabel;
    private DefaultTableModel monthlyIncomeTableModel;
    private JTable monthlyIncomeTable;
    private JLabel monthlyIncomeTotalLabel;

    // Reporte 4: Estadísticas
    private JLabel avgOccupancyKpiLabel;
    private JLabel topServiceKpiLabel;
    private JLabel cancellationRateKpiLabel;
    private DefaultTableModel occupancyTableModel;
    private JTable occupancyTable;
    private DefaultTableModel serviceRankingTableModel;
    private JTable serviceRankingTable;

    // Reporte 5: Cartera y deudas pendientes
    private JLabel totalDebtKpiLabel;
    private JLabel debtorsCountKpiLabel;
    private JLabel pendingInvoicesKpiLabel;
    private DefaultTableModel debtsTableModel;
    private JTable debtsTable;

    // Reporte 6: Facturación y recaudos por método de pago
    private JLabel monthBilledKpiLabel;
    private JLabel monthCollectedKpiLabel;
    private JLabel monthPendingKpiLabel;
    private DefaultTableModel paymentMethodTableModel;
    private JTable paymentMethodTable;
    private DefaultTableModel categoryRevenueTableModel;
    private JTable categoryRevenueTable;

    // Reporte 7: Demanda por especialidad y productividad médica
    private JLabel totalApptsKpiLabel;
    private JLabel finishedApptsKpiLabel;
    private JLabel topSpecialtyKpiLabel;
    private DefaultTableModel specialtySummaryTableModel;
    private JTable specialtySummaryTable;
    private DefaultTableModel doctorProductivityTableModel;
    private JTable doctorProductivityTable;

    // Reporte 8: Consumo de medicamentos recetados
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

        reportContainer.add(buildCatalogCard(), CARD_CATALOG);
        reportContainer.add(buildPatientAppointmentsCard(), CARD_PATIENT_APPT);
        reportContainer.add(buildMonthlyIncomeCard(), CARD_MONTHLY_INCOME);
        reportContainer.add(buildStatsCard(), CARD_STATS);
        reportContainer.add(buildDebtsCard(), CARD_DEBTS);
        reportContainer.add(buildRevenueCard(), CARD_REVENUE);
        reportContainer.add(buildSpecialtyDemandCard(), CARD_SPECIALTY_DEMAND);
        reportContainer.add(buildMedicationsCard(), CARD_MEDICATIONS);

        reportCardLayout.show(reportContainer, CARD_CATALOG);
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

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 2, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        reportTypeCombo = new JComboBox<String>(new String[]{
            REPORT_CATALOG,
            REPORT_PATIENT_APPT,
            REPORT_MONTHLY_INCOME,
            REPORT_STATS,
            REPORT_DEBTS,
            REPORT_REVENUE,
            REPORT_SPECIALTY_DEMAND,
            REPORT_MEDICATIONS
        });
        UiStyleHelper.stylePillComboBox(reportTypeCombo);
        reportTypeCombo.setPreferredSize(new Dimension(330, 36));

        monthCombo = new JComboBox<String>(MONTHS);
        UiStyleHelper.stylePillComboBox(monthCombo);
        monthCombo.setSelectedIndex(java.time.LocalDate.now().getMonthValue() - 1);
        monthCombo.setPreferredSize(new Dimension(125, 36));

        yearCombo = new JComboBox<Integer>(new Integer[]{2025, 2026, 2027});
        UiStyleHelper.stylePillComboBox(yearCombo);
        yearCombo.setSelectedItem(Integer.valueOf(java.time.LocalDate.now().getYear()));
        yearCombo.setPreferredSize(new Dimension(85, 36));

        patientDocField = new JTextField();
        UiStyleHelper.stylePillTextField(patientDocField, "Documento paciente");
        patientDocField.setPreferredSize(new Dimension(170, 36));
        patientDocField.setEnabled(false);

        generateButton = new JButton("Generar reporte");
        UiStyleHelper.stylePrimaryButton(generateButton);
        generateButton.setPreferredSize(new Dimension(160, 36));

        addColumn(row, gbc, 0, "Tipo de reporte", reportTypeCombo, 0.36);
        addColumn(row, gbc, 1, "Mes", monthCombo, 0.14);
        addColumn(row, gbc, 2, "Año", yearCombo, 0.10);
        addColumn(row, gbc, 3, "Documento de paciente", patientDocField, 0.22);

        gbc.gridx = 4;
        gbc.gridy = 0;
        gbc.weightx = 0.18;
        gbc.insets = new Insets(6, 4, 2, 0);
        row.add(new JLabel(" "), gbc);
        gbc.gridy = 1;
        row.add(generateButton, gbc);

        warningLabel = new JLabel(" ");
        warningLabel.setFont(ResourceManager.getBoldFont(13f));
        warningLabel.setForeground(UiStyleHelper.AMBER_FG);
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        bar.add(title);
        bar.add(row);
        bar.add(Box.createVerticalStrut(4));
        bar.add(warningLabel);
        return bar;
    }

    private JPanel buildCatalogCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Catálogo de servicios y especialidades");
        title.setFont(ResourceManager.getBoldFont(20f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        catalogCountLabel = new JLabel("(0 registros)");
        catalogCountLabel.setFont(ResourceManager.getRegularFont(14f));
        catalogCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        header.add(title);
        header.add(catalogCountLabel);

        catalogTableModel = createReadOnlyModel(
                new String[]{"Tipo", "Código", "Nombre", "Detalle / Categoría", "Costo"});
        catalogTable = new JTable(catalogTableModel);
        UiStyleHelper.styleCleanTable(catalogTable);
        catalogTable.setRowHeight(38);
        catalogTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        catalogTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        catalogTable.getColumnModel().getColumn(2).setPreferredWidth(210);
        catalogTable.getColumnModel().getColumn(3).setPreferredWidth(260);
        catalogTable.getColumnModel().getColumn(4).setPreferredWidth(120);

        JScrollPane scroll = new JScrollPane(catalogTable);
        UiStyleHelper.styleTableScrollPane(scroll);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildPatientAppointmentsCard() {
        RoundedPanel card = UiStyleHelper.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("Citas agendadas por paciente");
        title.setFont(ResourceManager.getBoldFont(20f));
        title.setForeground(UiStyleHelper.TEXT_DARK);
        patientApptCountLabel = new JLabel("(0 citas)");
        patientApptCountLabel.setFont(ResourceManager.getRegularFont(14f));
        patientApptCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        header.add(title);
        header.add(patientApptCountLabel);

        patientApptTableModel = createReadOnlyModel(
                new String[]{"Fecha", "Hora", "Tipo de consulta", "Médico", "Especialidad", "Estado"});
        patientApptTable = new JTable(patientApptTableModel);
        UiStyleHelper.styleCleanTable(patientApptTable);
        patientApptTable.setRowHeight(40);
        patientApptTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        patientApptTable.getColumnModel().getColumn(1).setPreferredWidth(85);
        patientApptTable.getColumnModel().getColumn(2).setPreferredWidth(155);
        patientApptTable.getColumnModel().getColumn(3).setPreferredWidth(185);
        patientApptTable.getColumnModel().getColumn(4).setPreferredWidth(145);
        patientApptTable.getColumnModel().getColumn(5).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(patientApptTable);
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

    private JPanel buildStatsCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);

        avgOccupancyKpiLabel = new JLabel("0.0%", SwingConstants.CENTER);
        topServiceKpiLabel = new JLabel("Sin registros", SwingConstants.CENTER);
        cancellationRateKpiLabel = new JLabel("0.0%", SwingConstants.CENTER);

        kpiRow.add(createKpiCard("% Ocupación promedio", avgOccupancyKpiLabel, UiStyleHelper.PRIMARY_TEAL));
        kpiRow.add(createKpiCard("Servicio más solicitado", topServiceKpiLabel, UiStyleHelper.MINT_FG));
        kpiRow.add(createKpiCard("Tasa de cancelación", cancellationRateKpiLabel, UiStyleHelper.AMBER_FG));

        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesRow.setOpaque(false);

        RoundedPanel occCard = UiStyleHelper.createCardPanel(18);
        occCard.setLayout(new BorderLayout(0, 8));
        occCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel occTitle = new JLabel("Ocupación por médico");
        occTitle.setFont(ResourceManager.getBoldFont(18f));
        occTitle.setForeground(UiStyleHelper.TEXT_DARK);
        occupancyTableModel = createReadOnlyModel(
                new String[]{"Médico", "Especialidad", "% Ocup."});
        occupancyTable = new JTable(occupancyTableModel);
        UiStyleHelper.styleCleanTable(occupancyTable);
        occupancyTable.setRowHeight(36);
        JScrollPane occScroll = new JScrollPane(occupancyTable);
        UiStyleHelper.styleTableScrollPane(occScroll);
        occCard.add(occTitle, BorderLayout.NORTH);
        occCard.add(occScroll, BorderLayout.CENTER);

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

        tablesRow.add(occCard);
        tablesRow.add(rankCard);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(tablesRow, BorderLayout.CENTER);
        return panel;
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
        finishedApptsKpiLabel = new JLabel("0", SwingConstants.CENTER);
        topSpecialtyKpiLabel = new JLabel("Sin registros", SwingConstants.CENTER);

        kpiRow.add(createKpiCard("Total citas registradas", totalApptsKpiLabel, UiStyleHelper.PRIMARY_TEAL));
        kpiRow.add(createKpiCard("Citas finalizadas", finishedApptsKpiLabel, UiStyleHelper.MINT_FG));
        kpiRow.add(createKpiCard("Especialidad más demandada", topSpecialtyKpiLabel, UiStyleHelper.AMBER_FG));

        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesRow.setOpaque(false);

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

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(tablesRow, BorderLayout.CENTER);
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

    private void addColumn(JPanel parent, GridBagConstraints gbc, int col,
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

    public JTextField getPatientDocField() {
        return patientDocField;
    }

    public JButton getGenerateButton() {
        return generateButton;
    }

    public JLabel getWarningLabel() {
        return warningLabel;
    }

    public JLabel getCatalogCountLabel() {
        return catalogCountLabel;
    }

    public DefaultTableModel getCatalogTableModel() {
        return catalogTableModel;
    }

    public JLabel getPatientApptCountLabel() {
        return patientApptCountLabel;
    }

    public DefaultTableModel getPatientApptTableModel() {
        return patientApptTableModel;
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

    public JLabel getAvgOccupancyKpiLabel() {
        return avgOccupancyKpiLabel;
    }

    public JLabel getTopServiceKpiLabel() {
        return topServiceKpiLabel;
    }

    public JLabel getCancellationRateKpiLabel() {
        return cancellationRateKpiLabel;
    }

    public DefaultTableModel getOccupancyTableModel() {
        return occupancyTableModel;
    }

    public DefaultTableModel getServiceRankingTableModel() {
        return serviceRankingTableModel;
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

    public JLabel getFinishedApptsKpiLabel() {
        return finishedApptsKpiLabel;
    }

    public JLabel getTopSpecialtyKpiLabel() {
        return topSpecialtyKpiLabel;
    }

    public DefaultTableModel getSpecialtySummaryTableModel() {
        return specialtySummaryTableModel;
    }

    public DefaultTableModel getDoctorProductivityTableModel() {
        return doctorProductivityTableModel;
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
