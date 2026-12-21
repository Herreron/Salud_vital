package com.saludvital.view.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.saludvital.util.ResourceManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

// Editor de celda para botones de acción en JTable
public class ActionButtonEditor extends AbstractCellEditor implements TableCellEditor {

    private final JPanel container;
    private final JButton button;
    private final CheckmarkIcon chosenIcon;
    private final TableActionListener actionListener;
    private Object currentValue;
    private int editingRow;
    private int editingColumn;
    private boolean currentDisabled;

    public ActionButtonEditor(TableActionListener actionListener) {
        this.actionListener = actionListener;
        this.container = new JPanel(new GridBagLayout());
        this.button = new JButton();
        this.button.setFont(ResourceManager.getBoldFont(13f));
        this.button.setPreferredSize(new Dimension(122, 30));
        this.button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.button.setFocusPainted(false);
        this.button.setIconTextGap(6);
        this.chosenIcon = new CheckmarkIcon(Color.WHITE, 12);
        this.button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object valueSnapshot = currentValue;
                int rowSnapshot = editingRow;
                int colSnapshot = editingColumn;
                boolean disabledSnapshot = currentDisabled;
                fireEditingStopped();
                if (!disabledSnapshot && ActionButtonEditor.this.actionListener != null) {
                    ActionButtonEditor.this.actionListener.onAction(rowSnapshot, colSnapshot, valueSnapshot);
                }
            }
        });
        this.container.add(this.button);
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
                                                 boolean isSelected, int row, int column) {
        this.currentValue = value;
        this.editingRow = row;
        this.editingColumn = column;

        String text = "";
        if (value != null) {
            text = value.toString();
        }
        this.currentDisabled = ActionButtonRenderer.isDisabledState(text);

        if (ActionButtonRenderer.isChosenState(text)) {
            container.setBackground(UiStyleHelper.ROW_SELECTED_BG);
            button.setEnabled(true);
            button.setIcon(chosenIcon);
            button.setText("Elegido");
            button.setForeground(Color.WHITE);
            button.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999;"
                    + "background: #0E8FA3;"
                    + "hoverBackground: #0A7282;"
                    + "foreground: #FFFFFF;"
                    + "borderWidth: 0;"
                    + "focusWidth: 0;"
                    + "margin: 2, 10, 2, 10;");
        } else if (currentDisabled) {
            container.setBackground(Color.WHITE);
            button.setEnabled(false);
            button.setIcon(null);
            String label = text;
            if (text.startsWith("DISABLED:")) {
                label = text.substring("DISABLED:".length());
            }
            button.setText(label);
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
            container.setBackground(UiStyleHelper.ROW_SELECTED_BG);
            button.setEnabled(true);
            button.setIcon(null);
            button.setText(text);
            button.setForeground(UiStyleHelper.PRIMARY_TEAL);
            button.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999;"
                    + "background: #FFFFFF;"
                    + "hoverBackground: #E6F6F9;"
                    + "foreground: #0E8FA3;"
                    + "borderColor: #0E8FA3;"
                    + "borderWidth: 1;"
                    + "focusWidth: 0;"
                    + "margin: 2, 10, 2, 10;");
        }

        return container;
    }

    @Override
    public Object getCellEditorValue() {
        return currentValue;
    }
}
