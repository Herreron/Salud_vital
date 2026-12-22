package com.saludvital.view.components;

import com.saludvital.util.ResourceManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JToggleButton;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

// Botón tipo chip redondeado para seleccionar el medio de pago con ícono vectorial
public class PaymentMethodChipButton extends JToggleButton {

    private static final Color SELECTED_BG = new Color(224, 244, 247);
    private static final Color HOVER_BG = new Color(241, 245, 249);
    private static final Color UNSELECTED_BORDER = new Color(203, 213, 225);
    private static final Color UNSELECTED_TEXT = new Color(51, 65, 85);
    private static final Color UNSELECTED_ICON = new Color(71, 85, 105);

    private static final int ICON_SIZE = 15;
    private static final int CHECK_SIZE = 10;
    private static final int PADDING_X = 10;
    private static final int GAP = 6;
    private static final int CHIP_HEIGHT = 36;

    private final int iconType;
    private boolean hovered;

    public PaymentMethodChipButton(String text, int iconType, boolean selected) {
        super(text, selected);
        this.iconType = iconType;
        this.hovered = false;

        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(ResourceManager.getBoldFont(13f));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });

        addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                revalidate();
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Font measureFont = ResourceManager.getBoldFont(13f);
        FontMetrics fm = getFontMetrics(measureFont);
        String text = getText();
        int textWidth = 0;
        if (text != null) {
            textWidth = fm.stringWidth(text);
        }
        int width = PADDING_X + ICON_SIZE + GAP + textWidth + PADDING_X;
        if (isSelected()) {
            width = width + GAP + CHECK_SIZE;
        }
        return new Dimension(width + 2, CHIP_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        boolean selected = isSelected();

        Color bgColor;
        Color borderColor;
        Color textColor;
        Color iconColor;
        float strokeWidth;
        Font font;

        if (selected) {
            bgColor = SELECTED_BG;
            borderColor = UiStyleHelper.PRIMARY_TEAL;
            textColor = UiStyleHelper.TEXT_DARK;
            iconColor = UiStyleHelper.PRIMARY_TEAL;
            strokeWidth = 2.0f;
            font = ResourceManager.getBoldFont(13f);
        } else {
            if (hovered) {
                bgColor = HOVER_BG;
            } else {
                bgColor = Color.WHITE;
            }
            borderColor = UNSELECTED_BORDER;
            textColor = UNSELECTED_TEXT;
            iconColor = UNSELECTED_ICON;
            strokeWidth = 1.0f;
            font = ResourceManager.getRegularFont(13f);
        }

        int inset = Math.round(strokeWidth);
        g2.setColor(bgColor);
        g2.fillRoundRect(inset, inset, w - inset * 2, h - inset * 2, 10, 10);

        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(strokeWidth));
        g2.drawRoundRect(inset, inset, w - inset * 2, h - inset * 2, 10, 10);

        int curX = PADDING_X;
        PaymentMethodIcon icon = new PaymentMethodIcon(iconType, iconColor, ICON_SIZE);
        int iconY = (h - ICON_SIZE) / 2;
        icon.paintIcon(this, g2, curX, iconY);
        curX = curX + ICON_SIZE + GAP;

        g2.setFont(font);
        g2.setColor(textColor);
        FontMetrics fm = g2.getFontMetrics(font);
        String text = getText();
        if (text != null) {
            int textY = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, curX, textY);
            curX = curX + fm.stringWidth(text);
        }

        if (selected) {
            CheckmarkIcon check = new CheckmarkIcon(UiStyleHelper.PRIMARY_TEAL, CHECK_SIZE);
            int checkX = curX + GAP;
            int checkY = (h - CHECK_SIZE) / 2;
            check.paintIcon(this, g2, checkX, checkY);
        }

        g2.dispose();
    }
}
