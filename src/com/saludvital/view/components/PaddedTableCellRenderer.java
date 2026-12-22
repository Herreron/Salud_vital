package com.saludvital.view.components;

import com.saludvital.util.ResourceManager;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

// Renderizador con padding horizontal interno y alineación coherente para celdas y encabezados
public class PaddedTableCellRenderer extends DefaultTableCellRenderer {

    private final boolean isHeader;

    public PaddedTableCellRenderer(int horizontalAlignment) {
        this(horizontalAlignment, false);
    }

    public PaddedTableCellRenderer(int horizontalAlignment, boolean isHeader) {
        this.isHeader = isHeader;
        setHorizontalAlignment(horizontalAlignment);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);
        label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        if (isHeader) {
            label.setBackground(UiStyleHelper.TABLE_HEADER_BG);
            label.setForeground(UiStyleHelper.TEXT_MUTED);
            label.setFont(ResourceManager.getBoldFont(13f));
            label.setOpaque(true);
        } else {
            label.setFont(ResourceManager.getRegularFont(14f));
            label.setForeground(UiStyleHelper.TEXT_DARK);
            if (isSelected) {
                label.setBackground(UiStyleHelper.ROW_SELECTED_BG);
            } else {
                label.setBackground(UiStyleHelper.BG_CARD);
            }
        }
        return label;
    }
}
