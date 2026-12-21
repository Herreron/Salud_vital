package com.saludvital.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

// Panel con esquinas redondeadas y borde opcional para tarjetas y pastillas
public class RoundedPanel extends JPanel {

    private final int cornerRadius;
    private Color borderColor;
    private int borderThickness;

    public RoundedPanel(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        this.borderColor = null;
        this.borderThickness = 0;
        setOpaque(false);
    }

    public RoundedPanel(int cornerRadius, Color borderColor, int borderThickness) {
        this.cornerRadius = cornerRadius;
        this.borderColor = borderColor;
        this.borderThickness = borderThickness;
        setOpaque(false);
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setBorderThickness(int borderThickness) {
        this.borderThickness = borderThickness;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int inset = 0;
        if (borderColor != null && borderThickness > 0) {
            inset = Math.max(1, borderThickness / 2);
        }

        g2.setColor(getBackground());
        g2.fillRoundRect(inset, inset, width - (inset * 2) - 1, height - (inset * 2) - 1,
                cornerRadius, cornerRadius);

        if (borderColor != null && borderThickness > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderThickness));
            g2.drawRoundRect(inset, inset, width - (inset * 2) - 1, height - (inset * 2) - 1,
                    cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
