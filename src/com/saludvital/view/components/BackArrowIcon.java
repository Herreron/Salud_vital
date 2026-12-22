package com.saludvital.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

// Ícono vectorial de flecha hacia la izquierda independiente de la fuente
public class BackArrowIcon implements Icon {

    private final Color color;
    private final int size;

    public BackArrowIcon(Color color, int size) {
        this.color = color;
        this.size = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(color);

        float strokeWidth = Math.max(1.6f, size * 0.14f);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int leftX = x + Math.round(size * 0.20f);
        int midX = x + Math.round(size * 0.48f);
        int rightX = x + Math.round(size * 0.85f);
        int topY = y + Math.round(size * 0.22f);
        int midY = y + Math.round(size * 0.50f);
        int bottomY = y + Math.round(size * 0.78f);

        g2.drawLine(leftX, midY, rightX, midY);
        g2.drawLine(leftX, midY, midX, topY);
        g2.drawLine(leftX, midY, midX, bottomY);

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
