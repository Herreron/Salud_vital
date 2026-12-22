package com.saludvital.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

// Ícono vectorial de lupa independiente de los glifos de la fuente
public class SearchIcon implements Icon {

    private final Color color;
    private final int size;

    public SearchIcon(Color color, int size) {
        this.color = color;
        this.size = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(color);

        float strokeWidth = Math.max(2.0f, size * 0.085f);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int pad = Math.max(2, Math.round(strokeWidth));
        int diameter = Math.round(size * 0.56f);
        int cx = x + pad;
        int cy = y + pad;
        g2.drawOval(cx, cy, diameter, diameter);

        // Mango diagonal desde el borde inferior derecho de la lente
        double angle = Math.toRadians(45.0);
        int centerX = cx + diameter / 2;
        int centerY = cy + diameter / 2;
        int radius = diameter / 2;
        int hx1 = centerX + (int) Math.round(Math.cos(angle) * radius);
        int hy1 = centerY + (int) Math.round(Math.sin(angle) * radius);
        int hx2 = x + size - pad;
        int hy2 = y + size - pad;
        g2.drawLine(hx1, hy1, hx2, hy2);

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
