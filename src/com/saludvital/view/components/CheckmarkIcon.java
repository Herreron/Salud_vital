package com.saludvital.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

// Ícono vectorial de verificación (checkmark) independiente de los glifos de la fuente
public class CheckmarkIcon implements Icon {

    private final Color color;
    private final int size;

    public CheckmarkIcon(Color color, int size) {
        this.color = color;
        this.size = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        float strokeWidth = Math.max(1.8f, size * 0.16f);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int x1 = x + Math.round(size * 0.15f);
        int y1 = y + Math.round(size * 0.54f);
        int x2 = x + Math.round(size * 0.40f);
        int y2 = y + Math.round(size * 0.79f);
        int x3 = x + Math.round(size * 0.86f);
        int y3 = y + Math.round(size * 0.24f);

        g2.drawLine(x1, y1, x2, y2);
        g2.drawLine(x2, y2, x3, y3);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
