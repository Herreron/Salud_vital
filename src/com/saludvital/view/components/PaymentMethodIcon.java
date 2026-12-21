package com.saludvital.view.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import javax.swing.Icon;

// Íconos vectoriales 2D para los medios de pago de Facturación
public class PaymentMethodIcon implements Icon {

    public static final int TYPE_CASH = 1;
    public static final int TYPE_DEBIT = 2;
    public static final int TYPE_CREDIT = 3;
    public static final int TYPE_TRANSFER = 4;
    public static final int TYPE_BREB = 5;

    private final int type;
    private final Color color;
    private final int size;

    public PaymentMethodIcon(int type, Color color, int size) {
        this.type = type;
        this.color = color;
        this.size = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (type == TYPE_CASH) {
            paintCash(g2, x, y);
        } else if (type == TYPE_DEBIT) {
            paintDebit(g2, x, y);
        } else if (type == TYPE_CREDIT) {
            paintCredit(g2, x, y);
        } else if (type == TYPE_TRANSFER) {
            paintTransfer(g2, x, y);
        } else {
            paintBreb(g2, x, y);
        }

        g2.dispose();
    }

    private void paintCash(Graphics2D g2, int x, int y) {
        int bx = x + 1;
        int by = y + Math.round(size * 0.20f);
        int bw = size - 2;
        int bh = Math.round(size * 0.60f);
        g2.drawRoundRect(bx, by, bw, bh, 3, 3);

        int ovalD = Math.max(4, Math.round(size * 0.28f));
        int ox = bx + (bw - ovalD) / 2;
        int oy = by + (bh - ovalD) / 2;
        g2.drawOval(ox, oy, ovalD, ovalD);

        int dotY = by + bh / 2 - 1;
        g2.fillOval(bx + 2, dotY, 2, 2);
        g2.fillOval(bx + bw - 4, dotY, 2, 2);
    }

    private void paintDebit(Graphics2D g2, int x, int y) {
        int cx = x + 1;
        int cy = y + Math.round(size * 0.18f);
        int cw = size - 2;
        int ch = Math.round(size * 0.64f);
        g2.drawRoundRect(cx, cy, cw, ch, 3, 3);

        int stripeY = cy + Math.round(ch * 0.25f);
        int stripeH = Math.max(2, Math.round(ch * 0.22f));
        g2.fillRect(cx + 1, stripeY, cw - 1, stripeH);

        int lineY = cy + Math.round(ch * 0.72f);
        g2.drawLine(cx + 3, lineY, cx + Math.round(cw * 0.45f), lineY);
    }

    private void paintCredit(Graphics2D g2, int x, int y) {
        int cx = x + 1;
        int cy = y + Math.round(size * 0.18f);
        int cw = size - 2;
        int ch = Math.round(size * 0.64f);
        g2.drawRoundRect(cx, cy, cw, ch, 3, 3);

        int chipX = cx + 3;
        int chipY = cy + Math.round(ch * 0.30f);
        int chipW = Math.max(3, Math.round(cw * 0.26f));
        int chipH = Math.max(3, Math.round(ch * 0.32f));
        g2.drawRoundRect(chipX, chipY, chipW, chipH, 2, 2);

        int lx1 = chipX + chipW + 2;
        int lx2 = cx + cw - 3;
        int ly1 = cy + Math.round(ch * 0.36f);
        int ly2 = cy + Math.round(ch * 0.62f);
        g2.drawLine(lx1, ly1, lx2, ly1);
        g2.drawLine(lx1, ly2, lx2 - 2, ly2);
    }

    private void paintTransfer(Graphics2D g2, int x, int y) {
        int left = x + 1;
        int right = x + size - 1;
        int midX = x + size / 2;
        int roofTop = y + Math.round(size * 0.10f);
        int roofBase = y + Math.round(size * 0.38f);
        int baseTop = y + Math.round(size * 0.80f);
        int baseBottom = y + Math.round(size * 0.90f);

        Polygon roof = new Polygon();
        roof.addPoint(midX, roofTop);
        roof.addPoint(left, roofBase);
        roof.addPoint(right, roofBase);
        g2.drawPolygon(roof);

        int colTop = roofBase + 2;
        int colBottom = baseTop - 1;
        int c1 = x + Math.round(size * 0.28f);
        int c2 = midX;
        int c3 = x + Math.round(size * 0.72f);
        g2.drawLine(c1, colTop, c1, colBottom);
        g2.drawLine(c2, colTop, c2, colBottom);
        g2.drawLine(c3, colTop, c3, colBottom);

        g2.drawLine(left + 1, baseTop, right - 1, baseTop);
        g2.drawLine(left, baseBottom, right, baseBottom);
    }

    private void paintBreb(Graphics2D g2, int x, int y) {
        int pw = Math.max(8, Math.round(size * 0.60f));
        int ph = Math.max(12, Math.round(size * 0.88f));
        int px = x + (size - pw) / 2;
        int py = y + (size - ph) / 2;
        g2.drawRoundRect(px, py, pw, ph, 3, 3);

        int speakerY = py + 2;
        g2.drawLine(px + 3, speakerY, px + pw - 3, speakerY);

        int homeX = px + pw / 2 - 1;
        int homeY = py + ph - 4;
        g2.fillOval(homeX, homeY, 2, 2);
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
