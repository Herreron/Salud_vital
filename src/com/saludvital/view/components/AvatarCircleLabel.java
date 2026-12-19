package com.saludvital.view.components;

import com.saludvital.util.ResourceManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

// Avatar circular con iniciales del usuario autenticado
public class AvatarCircleLabel extends JComponent {

    private String initials;
    private Color circleColor;

    public AvatarCircleLabel(String initials) {
        this.initials = initials;
        this.circleColor = UiStyleHelper.PRIMARY_TEAL;
        Dimension size = new Dimension(30, 30);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);
    }

    public void setInitials(String initials) {
        this.initials = initials;
        repaint();
    }

    public void setCircleColor(Color circleColor) {
        this.circleColor = circleColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight());
        g2.setColor(circleColor);
        g2.fillOval(0, 0, size, size);

        if (initials != null && !initials.isEmpty()) {
            Font font = ResourceManager.getBoldFont(12f);
            g2.setFont(font);
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(initials);
            int x = (size - textWidth) / 2;
            int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(initials, x, y);
        }

        g2.dispose();
    }
}
