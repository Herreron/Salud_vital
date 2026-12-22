package com.saludvital.view.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.saludvital.util.ResourceManager;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.JTableHeader;

// Paleta de colores y utilidades estáticas para aplicar estilos FlatLaf consistentes
public class UiStyleHelper {

    public static final Color BG_APP = new Color(244, 247, 249);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BORDER_SOFT = new Color(226, 232, 240);
    public static final Color PRIMARY_TEAL = new Color(14, 143, 163);
    public static final Color PRIMARY_TEAL_HOVER = new Color(10, 114, 130);
    public static final Color PRIMARY_TEAL_PRESSED = new Color(8, 91, 104);
    public static final Color TEAL_PALE_BG = new Color(217, 242, 247);
    public static final Color ROW_SELECTED_BG = new Color(224, 244, 247);
    public static final Color AMBER_BG = new Color(254, 243, 199);
    public static final Color AMBER_FG = new Color(180, 83, 9);
    public static final Color AMBER_BORDER = new Color(217, 119, 6);
    public static final Color DANGER_RED = new Color(220, 53, 69);
    public static final Color DANGER_RED_HOVER = new Color(185, 28, 28);
    public static final Color MINT_BG = new Color(209, 250, 229);
    public static final Color MINT_FG = new Color(6, 95, 70);
    public static final Color TABLE_HEADER_BG = new Color(248, 250, 252);
    public static final Color TEXT_DARK = new Color(17, 24, 39);
    public static final Color TEXT_MUTED = new Color(107, 114, 128);

    private UiStyleHelper() {
    }

    public static RoundedPanel createCardPanel(int radius) {
        RoundedPanel panel = new RoundedPanel(radius, BORDER_SOFT, 1);
        panel.setBackground(BG_CARD);
        return panel;
    }

    public static void stylePillTextField(JTextField field, String placeholder) {
        field.setFont(ResourceManager.getRegularFont(15f));
        field.setForeground(TEXT_DARK);
        if (placeholder != null && !placeholder.isEmpty()) {
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        }
        field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999;"
                + "background: #FFFFFF;"
                + "borderColor: #0E8FA3;"
                + "focusedBorderColor: #0A7282;"
                + "disabledBackground: #F1F5F9;"
                + "borderWidth: 2;"
                + "focusWidth: 1;"
                + "innerFocusWidth: 0;"
                + "margin: 0, 12, 0, 12;");
    }

    public static void stylePillComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(ResourceManager.getRegularFont(15f));
        comboBox.setForeground(TEXT_DARK);
        comboBox.setBackground(Color.WHITE);
        comboBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        comboBox.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999;"
                + "background: #FFFFFF;"
                + "borderColor: #0E8FA3;"
                + "focusedBorderColor: #0A7282;"
                + "disabledBackground: #F1F5F9;"
                + "borderWidth: 2;"
                + "focusWidth: 1;"
                + "buttonStyle: none;"
                + "arrowType: chevron;"
                + "buttonArrowColor: #0E8FA3;"
                + "padding: 2, 12, 2, 8;");
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFont(ResourceManager.getBoldFont(15f));
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999;"
                + "background: #0E8FA3;"
                + "hoverBackground: #0A7282;"
                + "pressedBackground: #085B68;"
                + "disabledBackground: #CBD5E1;"
                + "disabledText: #64748B;"
                + "foreground: #FFFFFF;"
                + "borderWidth: 0;"
                + "focusWidth: 0;"
                + "margin: 6, 18, 6, 18;");
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFont(ResourceManager.getBoldFont(15f));
        button.setForeground(PRIMARY_TEAL);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999;"
                + "background: #FFFFFF;"
                + "hoverBackground: #E6F6F9;"
                + "pressedBackground: #D1EFF5;"
                + "disabledBackground: #F8FAFC;"
                + "disabledText: #94A3B8;"
                + "foreground: #0E8FA3;"
                + "borderColor: #0E8FA3;"
                + "disabledBorderColor: #CBD5E1;"
                + "borderWidth: 2;"
                + "focusWidth: 0;"
                + "margin: 5, 16, 5, 16;");
    }

    public static void styleDangerButton(JButton button) {
        button.setFont(ResourceManager.getBoldFont(15f));
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999;"
                + "background: #DC3545;"
                + "hoverBackground: #B91C1C;"
                + "pressedBackground: #991B1B;"
                + "disabledBackground: #FECACA;"
                + "disabledText: #991B1B;"
                + "foreground: #FFFFFF;"
                + "borderWidth: 0;"
                + "focusWidth: 0;"
                + "margin: 6, 18, 6, 18;");
    }

    public static void styleStatusLabel(JLabel label, String status) {
        label.setOpaque(true);
        label.setFont(ResourceManager.getBoldFont(12f));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        String normalized = "";
        if (status != null) {
            normalized = status.trim().toUpperCase();
        }
        if (normalized.equals("FINALIZADA") || normalized.equals("PAGADA") || normalized.equals("ACTIVO")) {
            label.setBackground(MINT_BG);
            label.setForeground(MINT_FG);
        } else if (normalized.equals("CANCELADA") || normalized.equals("ANULADA") || normalized.equals("DEUDA")) {
            label.setBackground(new Color(254, 226, 226));
            label.setForeground(DANGER_RED);
        } else if (normalized.equals("EN_CURSO") || normalized.equals("EN CURSO")) {
            label.setBackground(TEAL_PALE_BG);
            label.setForeground(PRIMARY_TEAL_HOVER);
        } else if (normalized.equals("PROGRAMADA")) {
            label.setBackground(new Color(224, 231, 255));
            label.setForeground(new Color(55, 48, 163));
        } else {
            // EN_ESPERA / PENDIENTE / otros estados en espera
            label.setBackground(AMBER_BG);
            label.setForeground(AMBER_FG);
        }
    }

    public static RoundedPanel createAmberNoticePill(String text) {
        RoundedPanel pill = new RoundedPanel(14, AMBER_BORDER, 1);
        pill.setBackground(AMBER_BG);
        pill.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 4));
        pill.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 10));

        JLabel iconLabel = new JLabel(ResourceManager.loadIcon("advertencia.png", 18, 18));

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(ResourceManager.getBoldFont(12f));
        textLabel.setForeground(AMBER_FG);

        pill.add(iconLabel);
        pill.add(textLabel);
        return pill;
    }

    public static void styleCleanTable(JTable table) {
        table.setFont(ResourceManager.getRegularFont(14f));
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(48);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_SOFT);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(ROW_SELECTED_BG);
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(ResourceManager.getBoldFont(13f));
        header.setForeground(TEXT_MUTED);
        header.setBackground(TABLE_HEADER_BG);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SOFT));
    }

    public static void styleTableScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
    }

    public static String formatCurrency(BigDecimal amount) {
        BigDecimal value = BigDecimal.ZERO;
        if (amount != null) {
            value = amount;
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return "$" + df.format(value);
    }
}
