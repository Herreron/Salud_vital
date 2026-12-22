package com.saludvital.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.saludvital.model.AppointmentServiceCharge;
import com.saludvital.model.Invoice;
import com.saludvital.model.Patient;
import com.saludvital.model.PrescriptionItem;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.components.ActionButtonEditor;
import com.saludvital.view.components.ActionButtonRenderer;
import com.saludvital.view.components.CheckmarkIcon;
import com.saludvital.view.components.PaymentMethodChipButton;
import com.saludvital.view.components.PaymentMethodIcon;
import com.saludvital.view.components.PaymentModeCardButton;
import com.saludvital.view.components.RoundedPanel;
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
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

// Panel de facturación embebido en la pestaña "$ Facturación" de Recepción
public class BillingPanel extends JPanel {

    public static final String HEADER_NONE = "NONE";
    public static final String HEADER_FOUND = "FOUND";
    public static final String HEADER_NOT_FOUND = "NOT_FOUND";

    public static final String CARD_SEARCH_INVOICE = "SEARCH_INVOICE";
    public static final String CARD_PAY_INVOICE = "PAY_INVOICE";

    public static final String STATUS_ALL = "Todas";
    public static final String STATUS_ACTIVE = "Activa";
    public static final String STATUS_PAID = "Pagada";
    public static final String STATUS_DEBT = "Con saldo / Deuda";

    public static final String METHOD_CASH = "Efectivo";
    public static final String METHOD_DEBIT = "Débito";
    public static final String METHOD_CREDIT = "Crédito";
    public static final String METHOD_TRANSFER = "Transferencia";
    public static final String METHOD_BREB = "Llave Bre-B";

    // Columna izquierda: búsqueda de paciente
    private JComboBox<String> docTypeCombo;
    private JTextField docNumberField;
    private JButton clearSearchButton;
    private JButton searchButton;

    // Encabezado ficha paciente
    private CardLayout patientHeaderCardLayout;
    private JPanel patientHeaderContainer;
    private JLabel patientNameLabel;
    private JLabel patientDetailsLabel;
    private JLabel patientDebtBadge;
    private JButton updatePatientButton;
    private JLabel notFoundMessageLabel;
    private JButton registerPatientButton;

    // Cartas principales de facturación
    private CardLayout billingCardLayout;
    private JPanel billingContainer;

    // Carta SEARCH_INVOICE
    private JComboBox<String> statusFilterCombo;
    private JTextField filterDateField;
    private JButton filterDateButton;
    private JTextField filterCodeField;
    private JButton validateFilterButton;
    private JLabel searchWarningLabel;
    private JLabel invoiceCountLabel;
    private DefaultTableModel invoiceTableModel;
    private JTable invoiceTable;
    private JLabel selectedInvoiceLabel;
    private JButton chooseInvoiceButton;

    // Carta PAY_INVOICE
    private JButton backToSearchButton;
    private JLabel payInvoiceCodeLabel;
    private JLabel payBreakdownLabel;
    private DefaultTableModel servicesTableModel;
    private JTable servicesTable;
    private RoundedPanel paymentCard;
    private JLabel totalToPayValueLabel;
    private PaymentModeCardButton fullPaymentToggle;
    private PaymentModeCardButton partialPaymentToggle;
    private JLabel invoiceSummaryCaptionLabel;
    private JPanel partialInputPanel;
    private JTextField partialAmountField;
    private JLabel partialMaxHintLabel;
    private JPanel cashFieldsPanel;
    private JTextField cashReceivedField;
    private JLabel changeLabel;
    private JPanel electronicInfoPanel;
    private JLabel electronicInfoLabel;
    private JLabel remainingBalanceLabel;
    private JLabel payWarningLabel;

    private PaymentMethodChipButton cashToggle;
    private PaymentMethodChipButton debitToggle;
    private PaymentMethodChipButton creditToggle;
    private PaymentMethodChipButton transferToggle;
    private PaymentMethodChipButton brebToggle;

    private JLabel payFooterSummaryLabel;
    private JButton markDebtButton;
    private JButton payButton;

    public BillingPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 0));
        setBackground(UiStyleHelper.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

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

        billingCardLayout = new CardLayout();
        billingContainer = new JPanel(billingCardLayout);
        billingContainer.setOpaque(false);
        billingContainer.add(buildSearchInvoiceCard(), CARD_SEARCH_INVOICE);
        billingContainer.add(buildPayInvoiceCard(), CARD_PAY_INVOICE);
        billingCardLayout.show(billingContainer, CARD_SEARCH_INVOICE);

        rightColumn.add(patientHeaderContainer, BorderLayout.NORTH);
        rightColumn.add(billingContainer, BorderLayout.CENTER);

        add(leftColumn, BorderLayout.WEST);
        add(rightColumn, BorderLayout.CENTER);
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

        JPanel actionCol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionCol.setOpaque(false);

        patientDebtBadge = new JLabel("Deuda: $0");
        UiStyleHelper.styleStatusLabel(patientDebtBadge, "PAGADA");
        patientDebtBadge.setPreferredSize(new Dimension(140, 28));

        updatePatientButton = new JButton("Actualizar datos");
        UiStyleHelper.styleSecondaryButton(updatePatientButton);
        updatePatientButton.setFont(ResourceManager.getBoldFont(13f));
        updatePatientButton.setPreferredSize(new Dimension(145, 32));

        actionCol.add(patientDebtBadge);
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

    private JPanel buildSearchInvoiceCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        // Tarjeta superior de filtros
        RoundedPanel filterCard = UiStyleHelper.createCardPanel(18);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JLabel heading = new JLabel("Buscar consulta / Facturas activas");
        heading.setFont(ResourceManager.getBoldFont(24f));
        heading.setForeground(UiStyleHelper.TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filtersRow = new JPanel(new GridBagLayout());
        filtersRow.setOpaque(false);
        filtersRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 2, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        statusFilterCombo = new JComboBox<String>(new String[]{
            STATUS_ALL,
            STATUS_ACTIVE,
            STATUS_PAID,
            STATUS_DEBT
        });
        UiStyleHelper.stylePillComboBox(statusFilterCombo);
        statusFilterCombo.setPreferredSize(new Dimension(165, 36));

        filterDateField = new JTextField();
        UiStyleHelper.stylePillTextField(filterDateField, "dd/MM/yyyy");
        filterDateField.setPreferredSize(new Dimension(120, 36));
        filterDateButton = new JButton(ResourceManager.loadIcon("calendario.png", 20, 20));
        UiStyleHelper.styleSecondaryButton(filterDateButton);
        filterDateButton.setPreferredSize(new Dimension(42, 36));
        filterDateButton.setMargin(new Insets(0, 0, 0, 0));

        JPanel datePanel = new JPanel(new BorderLayout(4, 0));
        datePanel.setOpaque(false);
        datePanel.add(filterDateField, BorderLayout.CENTER);
        datePanel.add(filterDateButton, BorderLayout.EAST);

        filterCodeField = new JTextField();
        UiStyleHelper.stylePillTextField(filterCodeField, "Escribe el código");
        filterCodeField.setPreferredSize(new Dimension(180, 36));

        validateFilterButton = new JButton("Validar");
        UiStyleHelper.styleSecondaryButton(validateFilterButton);
        validateFilterButton.setPreferredSize(new Dimension(110, 36));

        addFilterColumn(filtersRow, gbc, 0, "Estado de factura", statusFilterCombo, 0.25);
        addFilterColumn(filtersRow, gbc, 1, "Fecha", datePanel, 0.25);
        addFilterColumn(filtersRow, gbc, 2, "Código-consulta / factura", filterCodeField, 0.35);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.weightx = 0.15;
        gbc.insets = new Insets(8, 4, 2, 0);
        filtersRow.add(new JLabel(" "), gbc);
        gbc.gridy = 1;
        filtersRow.add(validateFilterButton, gbc);

        searchWarningLabel = new JLabel(" ");
        searchWarningLabel.setFont(ResourceManager.getBoldFont(13f));
        searchWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        searchWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        filterCard.add(heading);
        filterCard.add(filtersRow);
        filterCard.add(Box.createVerticalStrut(4));
        filterCard.add(searchWarningLabel);

        // Tarjeta inferior con tabla de facturas
        RoundedPanel tableCard = UiStyleHelper.createCardPanel(18);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel tableHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Facturas activas");
        tableTitle.setFont(ResourceManager.getBoldFont(22f));
        tableTitle.setForeground(UiStyleHelper.TEXT_DARK);
        invoiceCountLabel = new JLabel("(0 facturas)");
        invoiceCountLabel.setFont(ResourceManager.getRegularFont(14f));
        invoiceCountLabel.setForeground(UiStyleHelper.TEXT_MUTED);
        tableHeader.add(tableTitle);
        tableHeader.add(invoiceCountLabel);

        invoiceTableModel = new DefaultTableModel(
                new String[]{"Fecha", "Especialidad", "Código", "Saldo", "Estado", "Acción"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };
        invoiceTable = new JTable(invoiceTableModel);
        UiStyleHelper.styleCleanTable(invoiceTable);
        invoiceTable.getColumnModel().getColumn(0).setPreferredWidth(105);
        invoiceTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        invoiceTable.getColumnModel().getColumn(2).setPreferredWidth(125);
        invoiceTable.getColumnModel().getColumn(3).setPreferredWidth(105);
        invoiceTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        invoiceTable.getColumnModel().getColumn(5).setPreferredWidth(140);
        invoiceTable.getColumnModel().getColumn(5).setMinWidth(130);

        JScrollPane scrollPane = new JScrollPane(invoiceTable);
        UiStyleHelper.styleTableScrollPane(scrollPane);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));

        selectedInvoiceLabel = new JLabel("Factura seleccionada: Ninguna");
        selectedInvoiceLabel.setFont(ResourceManager.getBoldFont(14f));
        selectedInvoiceLabel.setForeground(UiStyleHelper.TEXT_DARK);

        chooseInvoiceButton = new JButton("Elegir");
        UiStyleHelper.stylePrimaryButton(chooseInvoiceButton);
        chooseInvoiceButton.setPreferredSize(new Dimension(150, 38));
        chooseInvoiceButton.setEnabled(false);

        footer.add(selectedInvoiceLabel, BorderLayout.WEST);
        footer.add(chooseInvoiceButton, BorderLayout.EAST);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPayInvoiceCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        // Tarjeta superior: resumen de factura + servicios adicionales
        RoundedPanel summaryCard = UiStyleHelper.createCardPanel(18);
        summaryCard.setLayout(new BorderLayout(0, 8));
        summaryCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        titleGroup.setOpaque(false);
        JLabel heading = new JLabel("Pagar consulta");
        heading.setFont(ResourceManager.getBoldFont(24f));
        heading.setForeground(UiStyleHelper.TEXT_DARK);
        payInvoiceCodeLabel = new JLabel("Factura #---");
        payInvoiceCodeLabel.setFont(ResourceManager.getBoldFont(20f));
        payInvoiceCodeLabel.setForeground(UiStyleHelper.PRIMARY_TEAL);
        titleGroup.add(heading);
        titleGroup.add(payInvoiceCodeLabel);

        backToSearchButton = new JButton("Volver");
        UiStyleHelper.styleSecondaryButton(backToSearchButton);
        backToSearchButton.setPreferredSize(new Dimension(110, 34));

        topRow.add(titleGroup, BorderLayout.WEST);
        topRow.add(backToSearchButton, BorderLayout.EAST);

        payBreakdownLabel = new JLabel(" ");
        payBreakdownLabel.setFont(ResourceManager.getRegularFont(14f));
        payBreakdownLabel.setForeground(new Color(55, 65, 81));
        payBreakdownLabel.setBorder(BorderFactory.createEmptyBorder(2, 14, 2, 0));

        servicesTableModel = new DefaultTableModel(
                new String[]{"Concepto / Ítem", "Tipo", "Cantidad", "Valor unitario", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        servicesTable = new JTable(servicesTableModel);
        UiStyleHelper.styleCleanTable(servicesTable);
        servicesTable.setRowHeight(34);
        servicesTable.getColumnModel().getColumn(0).setPreferredWidth(235);
        servicesTable.getColumnModel().getColumn(1).setPreferredWidth(105);
        servicesTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        servicesTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        servicesTable.getColumnModel().getColumn(4).setPreferredWidth(110);

        JScrollPane servicesScroll = new JScrollPane(servicesTable);
        UiStyleHelper.styleTableScrollPane(servicesScroll);
        servicesScroll.setPreferredSize(new Dimension(0, 96));

        JPanel headerStack = new JPanel();
        headerStack.setLayout(new BoxLayout(headerStack, BoxLayout.Y_AXIS));
        headerStack.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        payBreakdownLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerStack.add(topRow);
        headerStack.add(payBreakdownLabel);

        summaryCard.add(headerStack, BorderLayout.NORTH);
        summaryCard.add(servicesScroll, BorderLayout.CENTER);

        // Tarjeta principal PROCESAR PAGO: 2 columnas + pie
        paymentCard = UiStyleHelper.createCardPanel(18);
        paymentCard.setLayout(new BorderLayout(0, 8));
        paymentCard.setBorder(BorderFactory.createEmptyBorder(12, 20, 10, 20));

        JLabel processTitle = new JLabel("PROCESAR PAGO");
        processTitle.setFont(ResourceManager.getBoldFont(19f));
        processTitle.setForeground(UiStyleHelper.TEXT_DARK);

        JPanel twoCols = new JPanel(new GridBagLayout());
        twoCols.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        JPanel leftColumn = buildPaymentMethodAndModeColumn();
        JPanel rightColumn = buildCashDetailsColumn();

        gbc.gridx = 0;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(4, 0, 0, 18);
        twoCols.add(leftColumn, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(4, 0, 0, 0);
        twoCols.add(rightColumn, gbc);

        // Pie de pago
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiStyleHelper.BORDER_SOFT));

        payFooterSummaryLabel = new JLabel(" ");
        payFooterSummaryLabel.setFont(ResourceManager.getBoldFont(13f));
        payFooterSummaryLabel.setForeground(UiStyleHelper.TEXT_DARK);
        payFooterSummaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel footerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footerButtons.setOpaque(false);

        markDebtButton = new JButton("Dejar pendiente (Registrar deuda)");
        UiStyleHelper.styleSecondaryButton(markDebtButton);
        markDebtButton.setPreferredSize(new Dimension(245, 38));

        payButton = new JButton("Confirmar y Pagar $0");
        UiStyleHelper.stylePrimaryButton(payButton);
        payButton.setIcon(new CheckmarkIcon(Color.WHITE, 13));
        payButton.setIconTextGap(8);
        payButton.setPreferredSize(new Dimension(235, 38));

        footerButtons.add(markDebtButton);
        footerButtons.add(payButton);

        footer.add(payFooterSummaryLabel, BorderLayout.WEST);
        footer.add(footerButtons, BorderLayout.EAST);

        paymentCard.add(processTitle, BorderLayout.NORTH);
        paymentCard.add(twoCols, BorderLayout.CENTER);
        paymentCard.add(footer, BorderLayout.SOUTH);

        panel.add(summaryCard, BorderLayout.NORTH);
        panel.add(paymentCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPaymentMethodAndModeColumn() {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        JLabel sectionTitle = new JLabel("1. Medio y Modalidad de Pago");
        sectionTitle.setFont(ResourceManager.getBoldFont(14.5f));
        sectionTitle.setForeground(UiStyleHelper.TEXT_DARK);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel methodLabel = new JLabel("Medio de pago");
        methodLabel.setFont(ResourceManager.getBoldFont(12.5f));
        methodLabel.setForeground(new Color(71, 85, 105));
        methodLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chipsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chipsRow.setOpaque(false);
        chipsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chipsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));

        cashToggle = new PaymentMethodChipButton(METHOD_CASH, PaymentMethodIcon.TYPE_CASH, true);
        debitToggle = new PaymentMethodChipButton(METHOD_DEBIT, PaymentMethodIcon.TYPE_DEBIT, false);
        creditToggle = new PaymentMethodChipButton(METHOD_CREDIT, PaymentMethodIcon.TYPE_CREDIT, false);
        transferToggle = new PaymentMethodChipButton(METHOD_TRANSFER, PaymentMethodIcon.TYPE_TRANSFER, false);
        brebToggle = new PaymentMethodChipButton(METHOD_BREB, PaymentMethodIcon.TYPE_BREB, false);

        ButtonGroup methodGroup = new ButtonGroup();
        methodGroup.add(cashToggle);
        methodGroup.add(debitToggle);
        methodGroup.add(creditToggle);
        methodGroup.add(transferToggle);
        methodGroup.add(brebToggle);

        chipsRow.add(cashToggle);
        chipsRow.add(debitToggle);
        chipsRow.add(creditToggle);
        chipsRow.add(transferToggle);
        chipsRow.add(brebToggle);

        JLabel modeLabel = new JLabel("Modalidad de pago");
        modeLabel.setFont(ResourceManager.getBoldFont(12.5f));
        modeLabel.setForeground(new Color(71, 85, 105));
        modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel modeRow = new JPanel(new GridLayout(1, 2, 10, 0));
        modeRow.setOpaque(false);
        modeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        modeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        modeRow.setPreferredSize(new Dimension(380, 42));

        fullPaymentToggle = new PaymentModeCardButton("Pago total ($0)", true);
        partialPaymentToggle = new PaymentModeCardButton("Pago parcial (Abono)", false);
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(fullPaymentToggle);
        modeGroup.add(partialPaymentToggle);
        modeRow.add(fullPaymentToggle);
        modeRow.add(partialPaymentToggle);

        // Entrada condicional de abono para modalidad Pago parcial (en la columna izquierda)
        partialInputPanel = new JPanel(new BorderLayout());
        partialInputPanel.setOpaque(false);
        partialInputPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        partialInputPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        partialInputPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        RoundedPanel partialBox = new RoundedPanel(10, new Color(186, 230, 238), 1);
        partialBox.setBackground(new Color(240, 249, 250));
        partialBox.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JLabel partialLabel = new JLabel("Monto a abonar:");
        partialLabel.setFont(ResourceManager.getBoldFont(13f));
        partialLabel.setForeground(UiStyleHelper.TEXT_DARK);

        partialAmountField = createCashAmountField("Ej. 30.000", 14.5f, 32);
        partialAmountField.setPreferredSize(new Dimension(150, 32));

        partialMaxHintLabel = new JLabel("Máximo: $0");
        partialMaxHintLabel.setFont(ResourceManager.getRegularFont(12f));
        partialMaxHintLabel.setForeground(new Color(71, 85, 105));

        partialBox.add(partialLabel);
        partialBox.add(partialAmountField);
        partialBox.add(partialMaxHintLabel);
        partialInputPanel.add(partialBox, BorderLayout.CENTER);
        partialInputPanel.setVisible(false);

        invoiceSummaryCaptionLabel = new JLabel(" ");
        invoiceSummaryCaptionLabel.setFont(ResourceManager.getRegularFont(12.5f));
        invoiceSummaryCaptionLabel.setForeground(new Color(71, 85, 105));
        invoiceSummaryCaptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        col.add(sectionTitle);
        col.add(Box.createVerticalStrut(8));
        col.add(methodLabel);
        col.add(Box.createVerticalStrut(4));
        col.add(chipsRow);
        col.add(Box.createVerticalStrut(8));
        col.add(modeLabel);
        col.add(Box.createVerticalStrut(4));
        col.add(modeRow);
        col.add(partialInputPanel);
        col.add(Box.createVerticalStrut(8));
        col.add(invoiceSummaryCaptionLabel);
        col.add(Box.createVerticalGlue());
        return col;
    }

    private JPanel buildCashDetailsColumn() {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setOpaque(false);

        JLabel sectionTitle = new JLabel("2. Detalles de Caja");
        sectionTitle.setFont(ResourceManager.getBoldFont(14.5f));
        sectionTitle.setForeground(UiStyleHelper.TEXT_DARK);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel detailsBox = new RoundedPanel(14, new Color(203, 213, 225), 1);
        detailsBox.setBackground(new Color(248, 250, 252));
        detailsBox.setLayout(new BoxLayout(detailsBox, BoxLayout.Y_AXIS));
        detailsBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        detailsBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Fila superior con el total a pagar destacado
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyleHelper.BORDER_SOFT),
                BorderFactory.createEmptyBorder(0, 0, 8, 0)));
        totalRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel totalCaption = new JLabel("Total a pagar");
        totalCaption.setFont(ResourceManager.getBoldFont(14f));
        totalCaption.setForeground(UiStyleHelper.TEXT_DARK);

        totalToPayValueLabel = new JLabel("$0");
        totalToPayValueLabel.setFont(ResourceManager.getBoldFont(26f));
        totalToPayValueLabel.setForeground(new Color(15, 23, 42));

        totalRow.add(totalCaption, BorderLayout.WEST);
        totalRow.add(totalToPayValueLabel, BorderLayout.EAST);

        // Entrada condicional de efectivo recibido y cambio para medio Efectivo
        cashFieldsPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        cashFieldsPanel.setOpaque(false);
        cashFieldsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cashFieldsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        cashFieldsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JPanel cashLeft = new JPanel(new BorderLayout(0, 4));
        cashLeft.setOpaque(false);
        JLabel cashLabel = new JLabel("Efectivo recibido");
        cashLabel.setFont(ResourceManager.getBoldFont(12.5f));
        cashLabel.setForeground(UiStyleHelper.TEXT_DARK);
        cashReceivedField = createCashAmountField("Ej. 50.000", 16f, 38);
        cashLeft.add(cashLabel, BorderLayout.NORTH);
        cashLeft.add(cashReceivedField, BorderLayout.CENTER);

        JPanel cashRight = new JPanel(new BorderLayout(0, 4));
        cashRight.setOpaque(false);
        JLabel changeCaption = new JLabel("Cambio a entregar");
        changeCaption.setFont(ResourceManager.getBoldFont(12.5f));
        changeCaption.setForeground(UiStyleHelper.TEXT_DARK);

        RoundedPanel changeBox = new RoundedPanel(10, new Color(167, 243, 208), 1);
        changeBox.setBackground(UiStyleHelper.MINT_BG);
        changeBox.setLayout(new BorderLayout());
        changeBox.setPreferredSize(new Dimension(120, 38));

        changeLabel = new JLabel("$0");
        changeLabel.setFont(ResourceManager.getBoldFont(17f));
        changeLabel.setForeground(UiStyleHelper.MINT_FG);
        changeLabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
        changeBox.add(changeLabel, BorderLayout.CENTER);

        cashRight.add(changeCaption, BorderLayout.NORTH);
        cashRight.add(changeBox, BorderLayout.CENTER);

        cashFieldsPanel.add(cashLeft);
        cashFieldsPanel.add(cashRight);

        // Nota condicional para medios electrónicos
        electronicInfoPanel = new JPanel(new BorderLayout());
        electronicInfoPanel.setOpaque(false);
        electronicInfoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        electronicInfoPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        electronicInfoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        RoundedPanel electronicBox = new RoundedPanel(10, UiStyleHelper.BORDER_SOFT, 1);
        electronicBox.setBackground(UiStyleHelper.TEAL_PALE_BG);
        electronicBox.setLayout(new BorderLayout());
        electronicBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        electronicInfoLabel = new JLabel("Pago electrónico exacto.");
        electronicInfoLabel.setFont(ResourceManager.getRegularFont(12.5f));
        electronicInfoLabel.setForeground(new Color(15, 23, 42));
        electronicBox.add(electronicInfoLabel, BorderLayout.CENTER);

        electronicInfoPanel.add(electronicBox, BorderLayout.CENTER);
        electronicInfoPanel.setVisible(false);

        remainingBalanceLabel = new JLabel("Abona: $0   |   Resta: $0");
        remainingBalanceLabel.setFont(ResourceManager.getRegularFont(12.5f));
        remainingBalanceLabel.setForeground(new Color(71, 85, 105));
        remainingBalanceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        remainingBalanceLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        payWarningLabel = new JLabel(" ");
        payWarningLabel.setFont(ResourceManager.getBoldFont(12f));
        payWarningLabel.setForeground(UiStyleHelper.DANGER_RED);
        payWarningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        payWarningLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        detailsBox.add(totalRow);
        detailsBox.add(cashFieldsPanel);
        detailsBox.add(electronicInfoPanel);
        detailsBox.add(remainingBalanceLabel);
        detailsBox.add(payWarningLabel);

        col.add(sectionTitle);
        col.add(Box.createVerticalStrut(8));
        col.add(detailsBox);
        col.add(Box.createVerticalGlue());
        return col;
    }

    private JTextField createCashAmountField(String placeholder, float fontSize, int height) {
        JTextField field = new JTextField();
        field.setFont(ResourceManager.getBoldFont(fontSize));
        field.setForeground(UiStyleHelper.TEXT_DARK);
        field.setPreferredSize(new Dimension(120, height));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderWidth: 2; borderColor: #0E8FA3; focusedBorderColor: #0A7282; "
                        + "background: #FFFFFF; margin: 4,10,4,10");
        return field;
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

    // --- Métodos expuestos para BillingController ---

    public void showBillingCard(String cardName) {
        billingCardLayout.show(billingContainer, cardName);
    }

    public void showPatientHeader(String headerCard) {
        patientHeaderCardLayout.show(patientHeaderContainer, headerCard);
    }

    public void displayPatient(Patient patient, String extraCategoryText, BigDecimal debtAmount) {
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

        String debtText = "Deuda: " + UiStyleHelper.formatCurrency(debtAmount);
        patientDebtBadge.setText(debtText);
        if (debtAmount != null && debtAmount.compareTo(BigDecimal.ZERO) > 0) {
            UiStyleHelper.styleStatusLabel(patientDebtBadge, "DEUDA");
        } else {
            UiStyleHelper.styleStatusLabel(patientDebtBadge, "PAGADA");
        }
        showPatientHeader(HEADER_FOUND);
    }

    public void setNotFoundMessage(String docType, String docNumber) {
        notFoundMessageLabel.setText("No se encontró el paciente " + docType + " " + docNumber
                + ". ¿Deseas registrarlo ahora?");
        showPatientHeader(HEADER_NOT_FOUND);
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

    public void clearSearchFields() {
        docTypeCombo.setSelectedIndex(0);
        docNumberField.setText("");
        showPatientHeader(HEADER_NONE);
        statusFilterCombo.setSelectedIndex(0);
        filterDateField.setText("");
        filterCodeField.setText("");
        searchWarningLabel.setText(" ");
        invoiceTableModel.setRowCount(0);
        invoiceCountLabel.setText("(0 facturas)");
        selectedInvoiceLabel.setText("Factura seleccionada: Ninguna");
        chooseInvoiceButton.setEnabled(false);
        showBillingCard(CARD_SEARCH_INVOICE);
    }

    public void bindInvoiceActionColumn(TableActionListener listener) {
        TableColumn col = invoiceTable.getColumnModel().getColumn(5);
        col.setCellRenderer(new ActionButtonRenderer());
        col.setCellEditor(new ActionButtonEditor(listener));
    }

    public void populatePayDetails(Invoice invoice, String specialtyName,
                                   List<AppointmentServiceCharge> charges,
                                   List<PrescriptionItem> prescriptions) {
        payInvoiceCodeLabel.setText("Factura #" + invoice.getInvoiceNumber());

        BigDecimal netConsultation = invoice.getConsultationCost().subtract(invoice.getDiscountAmount());
        if (netConsultation.compareTo(BigDecimal.ZERO) < 0) {
            netConsultation = BigDecimal.ZERO;
        }
        payBreakdownLabel.setText("Especialidad: " + specialtyName
                + "   |   Consulta neta: " + UiStyleHelper.formatCurrency(netConsultation)
                + "   |   Servicios: " + UiStyleHelper.formatCurrency(invoice.getServicesSubtotal())
                + "   |   Medicamentos: " + UiStyleHelper.formatCurrency(invoice.getMedicationsSubtotal())
                + "   |   Abonado: " + UiStyleHelper.formatCurrency(invoice.getPaidAmount()));

        servicesTableModel.setRowCount(0);
        boolean hasItems = false;
        if (charges != null && !charges.isEmpty()) {
            hasItems = true;
            for (int i = 0; i < charges.size(); i++) {
                AppointmentServiceCharge c = charges.get(i);
                servicesTableModel.addRow(new Object[]{
                    c.getServiceName(),
                    "Servicio",
                    c.getQuantity(),
                    UiStyleHelper.formatCurrency(c.getUnitCost()),
                    UiStyleHelper.formatCurrency(c.getSubtotal())
                });
            }
        }
        if (prescriptions != null && !prescriptions.isEmpty()) {
            hasItems = true;
            for (int i = 0; i < prescriptions.size(); i++) {
                PrescriptionItem p = prescriptions.get(i);
                String medName = "Medicamento";
                BigDecimal unitPrice = BigDecimal.ZERO;
                if (p.getMedication() != null) {
                    medName = p.getMedication().toString();
                    unitPrice = p.getMedication().getUnitPrice();
                }
                servicesTableModel.addRow(new Object[]{
                    medName,
                    "Medicamento",
                    p.getQuantity(),
                    UiStyleHelper.formatCurrency(unitPrice),
                    UiStyleHelper.formatCurrency(p.getSubtotal())
                });
            }
        }
        if (!hasItems) {
            servicesTableModel.addRow(new Object[]{
                "Sin servicios ni medicamentos adicionales", "-", "-", "-", "$0"
            });
        }

        BigDecimal pending = invoice.getPendingBalance();
        BigDecimal grossTotal = invoice.getConsultationCost()
                .add(invoice.getServicesSubtotal())
                .add(invoice.getMedicationsSubtotal());
        String summaryLine = "Total Factura: " + UiStyleHelper.formatCurrency(grossTotal);
        if (invoice.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            summaryLine = summaryLine + " \u00B7 Descuento convenio/EPS: -"
                    + UiStyleHelper.formatCurrency(invoice.getDiscountAmount());
        }
        if (invoice.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            summaryLine = summaryLine + " \u00B7 Abonado previo: -"
                    + UiStyleHelper.formatCurrency(invoice.getPaidAmount());
        }
        summaryLine = summaryLine + " \u00B7 Neto a pagar: " + UiStyleHelper.formatCurrency(pending);
        invoiceSummaryCaptionLabel.setText(summaryLine);

        fullPaymentToggle.setText("Pago total (" + UiStyleHelper.formatCurrency(pending) + ")");
        totalToPayValueLabel.setText(UiStyleHelper.formatCurrency(pending));
        payFooterSummaryLabel.setText("Factura #" + invoice.getInvoiceNumber()
                + " \u00B7 " + specialtyName
                + " \u00B7 " + invoice.getPatientName());

        fullPaymentToggle.setSelected(true);
        cashToggle.setSelected(true);
        partialAmountField.setText("");
        cashReceivedField.setText("");
        payWarningLabel.setText(" ");
    }

    public void updatePaymentUiState(BigDecimal totalToPayNow, BigDecimal pendingBalance,
                                     boolean isPartial, boolean isCash, String methodName,
                                     String abonaRestaText, String changeValueText,
                                     String warningText, boolean canPay) {
        fullPaymentToggle.setText("Pago total (" + UiStyleHelper.formatCurrency(pendingBalance) + ")");
        totalToPayValueLabel.setText(UiStyleHelper.formatCurrency(totalToPayNow));

        partialInputPanel.setVisible(isPartial);
        partialMaxHintLabel.setText("Máximo: " + UiStyleHelper.formatCurrency(pendingBalance));
        cashFieldsPanel.setVisible(isCash);
        electronicInfoPanel.setVisible(!isCash);
        if (!isCash) {
            electronicInfoLabel.setText("Pago electrónico exacto vía " + methodName + ": "
                    + UiStyleHelper.formatCurrency(totalToPayNow));
        }

        remainingBalanceLabel.setText(abonaRestaText);
        changeLabel.setText(changeValueText);
        payWarningLabel.setText(warningText);

        payButton.setText("Confirmar y Pagar " + UiStyleHelper.formatCurrency(totalToPayNow));
        payButton.setEnabled(canPay);

        paymentCard.revalidate();
        paymentCard.repaint();
    }

    public String getSelectedPaymentMethod() {
        if (cashToggle.isSelected()) {
            return METHOD_CASH;
        }
        if (debitToggle.isSelected()) {
            return METHOD_DEBIT;
        }
        if (creditToggle.isSelected()) {
            return METHOD_CREDIT;
        }
        if (transferToggle.isSelected()) {
            return METHOD_TRANSFER;
        }
        return METHOD_BREB;
    }

    public boolean isPartialPaymentSelected() {
        return partialPaymentToggle.isSelected();
    }

    public void addSearchListener(ActionListener listener) {
        searchButton.addActionListener(listener);
        docNumberField.addActionListener(listener);
    }

    public void addClearSearchListener(ActionListener listener) {
        clearSearchButton.addActionListener(listener);
    }

    public void addUpdatePatientListener(ActionListener listener) {
        updatePatientButton.addActionListener(listener);
    }

    public void addRegisterPatientListener(ActionListener listener) {
        registerPatientButton.addActionListener(listener);
    }

    public void addPaymentMethodListener(ActionListener listener) {
        cashToggle.addActionListener(listener);
        debitToggle.addActionListener(listener);
        creditToggle.addActionListener(listener);
        transferToggle.addActionListener(listener);
        brebToggle.addActionListener(listener);
    }

    public void addPaymentModeListener(ActionListener listener) {
        fullPaymentToggle.addActionListener(listener);
        partialPaymentToggle.addActionListener(listener);
    }

    public void addTextFieldChangeListener(JTextField field, DocumentListener listener) {
        field.getDocument().addDocumentListener(listener);
    }

    public JComboBox<String> getStatusFilterCombo() {
        return statusFilterCombo;
    }

    public JTextField getFilterDateField() {
        return filterDateField;
    }

    public JButton getFilterDateButton() {
        return filterDateButton;
    }

    public JTextField getFilterCodeField() {
        return filterCodeField;
    }

    public JButton getValidateFilterButton() {
        return validateFilterButton;
    }

    public JLabel getSearchWarningLabel() {
        return searchWarningLabel;
    }

    public JLabel getInvoiceCountLabel() {
        return invoiceCountLabel;
    }

    public DefaultTableModel getInvoiceTableModel() {
        return invoiceTableModel;
    }

    public JTable getInvoiceTable() {
        return invoiceTable;
    }

    public JLabel getSelectedInvoiceLabel() {
        return selectedInvoiceLabel;
    }

    public JButton getChooseInvoiceButton() {
        return chooseInvoiceButton;
    }

    public JButton getBackToSearchButton() {
        return backToSearchButton;
    }

    public JTextField getPartialAmountField() {
        return partialAmountField;
    }

    public JLabel getRemainingBalanceLabel() {
        return remainingBalanceLabel;
    }

    public JTextField getCashReceivedField() {
        return cashReceivedField;
    }

    public JLabel getChangeLabel() {
        return changeLabel;
    }

    public JLabel getPayWarningLabel() {
        return payWarningLabel;
    }

    public JButton getMarkDebtButton() {
        return markDebtButton;
    }

    public JButton getPayButton() {
        return payButton;
    }
}
