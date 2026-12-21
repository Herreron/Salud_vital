package com.saludvital.view.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.saludvital.util.ResourceManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

// Renderizador de botones de acción dentro de JTable (Elegir / Elegido con check / Deshabilitado)
public class ActionButtonRenderer implements TableCellRenderer {

    private final JPanel container;
    private final JButton button;
    private final CheckmarkIcon chosenIcon;

    public ActionButtonRenderer() {
        this.container = new JPanel(new GridBagLayout());
        this.button = new JButton();
        this.button.setFont(ResourceManager.getBoldFont(13f));
        this.button.setPreferredSize(new Dimension(122, 30));
        this.button.setFocusPainted(false);
        this.button.setIconTextGap(6);
        this.chosenIcon = new CheckmarkIcon(Color.WHITE, 12);
        this.container.add(this.button);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        String text = "";
        if (value != null) {
            text = value.toString();
        }

        if (isChosenState(text)) {
            container.setBackground(UiStyleHelper.ROW_SELECTED_BG);
            button.setEnabled(true);
            button.setIcon(chosenIcon);
            button.setText("Elegido");
            button.setForeground(Color.WHITE);
            button.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999;"
                    + "background: #0E8FA3;"
                    + "foreground: #FFFFFF;"
                    + "borderWidth: 0;"
                    + "focusWidth: 0;"
                    + "margin: 2, 10, 2, 10;");
        } else if (isDisabledState(text)) {
            if (isSelected) {
                container.setBackground(UiStyleHelper.ROW_SELECTED_BG);
            } else {
                container.setBackground(Color.WHITE);
            }
            button.setEnabled(false);
            button.setIcon(null);
            String label = text;
            if (text.startsWith("DISABLED:")) {
                label = text.substring("DISABLED:".length());
            }
            button.setText(label);
            button.setForeground(new Color(148, 163, 184));
            button.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999;"
                    + "background: #F1F5F9;"
                    + "disabledBackground: #F1F5F9;"
                    + "disabledText: #94A3B8;"
                    + "borderColor: #CBD5E1;"
                    + "borderWidth: 1;"
                    + "focusWidth: 0;"
                    + "margin: 2, 10, 2, 10;");
        } else {
            if (isSelected) {
                container.setBackground(UiStyleHelper.ROW_SELECTED_BG);
            } else {
                container.setBackground(Color.WHITE);
            }
            button.setEnabled(true);
            button.setIcon(null);
            button.setText(text);
            button.setForeground(UiStyleHelper.PRIMARY_TEAL);
            button.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999;"
                    + "background: #FFFFFF;"
                    + "foreground: #0E8FA3;"
                    + "borderColor: #0E8FA3;"
                    + "borderWidth: 1;"
                    + "focusWidth: 0;"
                    + "margin: 2, 10, 2, 10;");
        }
        return container;
    }

    public static boolean isChosenState(String text) {
        if (text == null) {
            return false;
        }
        return text.trim().equals("Elegido");
    }

    public static boolean isDisabledState(String text) {
        if (text == null) {
            return true;
        }
        return text.equals("Deshabilitado") || text.startsWith("DISABLED:");
    }
}
