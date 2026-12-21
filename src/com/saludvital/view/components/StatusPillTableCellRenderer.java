package com.saludvital.view.components;

import com.saludvital.util.ResourceManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

// Renderizador de pastilla de estado centrada con código de color suave para JTable
public class StatusPillTableCellRenderer extends DefaultTableCellRenderer {

    private final JPanel container;
    private final RoundedPanel pill;
    private final JLabel statusLabel;

    public StatusPillTableCellRenderer() {
        this.container = new JPanel(new GridBagLayout());
        this.container.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        this.pill = new RoundedPanel(999);
        this.pill.setLayout(new GridBagLayout());
        this.pill.setPreferredSize(new Dimension(96, 26));

        this.statusLabel = new JLabel("", SwingConstants.CENTER);
        this.statusLabel.setFont(ResourceManager.getBoldFont(12f));
        this.pill.add(this.statusLabel);
        this.container.add(this.pill);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        if (isSelected) {
            container.setBackground(UiStyleHelper.ROW_SELECTED_BG);
        } else {
            container.setBackground(Color.WHITE);
        }

        String text = "";
        if (value != null) {
            text = value.toString().trim();
        }
        statusLabel.setText(text);

        String normalized = text.toUpperCase();
        if (normalized.equals("FINALIZADA")) {
            pill.setBackground(new Color(209, 250, 229));
            statusLabel.setForeground(new Color(6, 95, 70));
        } else if (normalized.equals("EN CURSO") || normalized.equals("EN_CURSO")) {
            pill.setBackground(new Color(224, 242, 241));
            statusLabel.setForeground(new Color(14, 143, 163));
        } else if (normalized.equals("PROGRAMADA")) {
            pill.setBackground(new Color(224, 231, 255));
            statusLabel.setForeground(new Color(55, 48, 163));
        } else if (normalized.equals("CANCELADA")) {
            pill.setBackground(new Color(254, 226, 226));
            statusLabel.setForeground(new Color(220, 53, 69));
        } else {
            pill.setBackground(new Color(254, 243, 199));
            statusLabel.setForeground(new Color(180, 83, 9));
        }

        return container;
    }
}
