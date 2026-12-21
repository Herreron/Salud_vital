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

// Tarjeta seleccionable tipo radio para la modalidad de pago (total o parcial)
public class PaymentModeCardButton extends JToggleButton {

    private static final Color SELECTED_BG = new Color(224, 244, 247);
    private static final Color UNSELECTED_BG = new Color(248, 250, 252);
    private static final Color HOVER_BG = new Color(241, 245, 249);
    private static final Color UNSELECTED_BORDER = new Color(203, 213, 225);
    private static final Color RADIO_OFF_BORDER = new Color(148, 163, 184);
    private static final Color SELECTED_TEXT = new Color(15, 23, 42);
    private static final Color UNSELECTED_TEXT = new Color(51, 65, 85);

    private boolean hovered;

    public PaymentModeCardButton(String text, boolean selected) {
        super(text, selected);
        this.hovered = false;

        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(180, 40));
    }

    @Override
    protected void init(String text, javax.swing.Icon icon) {
        super.init(text, icon);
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
        float strokeWidth;
        Font font;

        if (selected) {
            bgColor = SELECTED_BG;
            borderColor = UiStyleHelper.PRIMARY_TEAL;
            textColor = SELECTED_TEXT;
            strokeWidth = 2.0f;
            font = ResourceManager.getBoldFont(13.5f);
        } else {
            if (hovered) {
                bgColor = HOVER_BG;
            } else {
                bgColor = UNSELECTED_BG;
            }
            borderColor = UNSELECTED_BORDER;
            textColor = UNSELECTED_TEXT;
            strokeWidth = 1.0f;
            font = ResourceManager.getRegularFont(13.5f);
        }

        int inset = Math.round(strokeWidth);
        g2.setColor(bgColor);
        g2.fillRoundRect(inset, inset, w - inset * 2, h - inset * 2, 10, 10);

        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(strokeWidth));
        g2.drawRoundRect(inset, inset, w - inset * 2, h - inset * 2, 10, 10);

        // Indicador circular de radio a la izquierda
        int outerD = 14;
        int radioX = 12;
        int radioY = (h - outerD) / 2;

        if (selected) {
            g2.setColor(Color.WHITE);
            g2.fillOval(radioX, radioY, outerD, outerD);
            g2.setColor(UiStyleHelper.PRIMARY_TEAL);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(radioX, radioY, outerD, outerD);
            g2.fillOval(radioX + 4, radioY + 4, 6, 6);
        } else {
            g2.setColor(Color.WHITE);
            g2.fillOval(radioX, radioY, outerD, outerD);
            g2.setColor(RADIO_OFF_BORDER);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawOval(radioX, radioY, outerD, outerD);
        }

        g2.setFont(font);
        g2.setColor(textColor);
        FontMetrics fm = g2.getFontMetrics(font);
        String text = getText();
        if (text != null) {
            int textY = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, 34, textY);
        }

        g2.dispose();
    }
}
