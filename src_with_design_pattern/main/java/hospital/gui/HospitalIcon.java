package hospital.gui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

/** Small vector icons drawn in the same clean style as the reference screens. */
public final class HospitalIcon implements Icon {
    public enum Type { HOSPITAL, DASHBOARD, PATIENTS, DOCTOR, APPOINTMENT,
        QUEUE, MEDICAL, PHARMACY, BILLING, REPORTS, LOGOUT, PLUS, REFRESH, TRASH }

    private final Type type;
    private final int size;
    private final Color color;

    public HospitalIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override public int getIconWidth() { return size; }
    @Override public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(x, y);
        g.scale(size / 48.0, size / 48.0);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        g.setStroke(new BasicStroke(2.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (type) {
            case HOSPITAL -> {
                g.drawRoundRect(7, 5, 34, 38, 3, 3);
                g.drawLine(24, 11, 24, 30); g.drawLine(15, 20, 33, 20);
                g.drawRect(14, 34, 7, 9); g.drawRect(27, 34, 7, 9);
            }
            case DASHBOARD -> {
                g.drawRoundRect(5, 5, 17, 17, 3, 3); g.drawRoundRect(26, 5, 17, 17, 3, 3);
                g.drawRoundRect(5, 26, 17, 17, 3, 3); g.drawRoundRect(26, 26, 17, 17, 3, 3);
            }
            case PATIENTS -> {
                g.drawOval(18, 5, 12, 12); g.draw(new Arc2D.Double(11, 20, 26, 23, 0, 180, Arc2D.OPEN));
                g.drawOval(3, 13, 8, 8); g.drawOval(37, 13, 8, 8);
            }
            case DOCTOR -> {
                g.drawOval(17, 4, 14, 14); g.draw(new Arc2D.Double(10, 20, 28, 24, 0, 180, Arc2D.OPEN));
                g.drawLine(24, 25, 24, 38); g.drawLine(18, 31, 30, 31);
            }
            case APPOINTMENT -> {
                g.drawRoundRect(5, 9, 38, 34, 3, 3); g.drawLine(5, 18, 43, 18);
                g.drawLine(15, 5, 15, 13); g.drawLine(33, 5, 33, 13);
                g.drawLine(14, 25, 20, 31); g.drawLine(20, 31, 33, 22);
            }
            case QUEUE -> {
                for (int i = 0; i < 3; i++) { int yy = 9 + i * 14; g.drawOval(5, yy, 8, 8); g.drawLine(20, yy + 4, 42, yy + 4); }
            }
            case MEDICAL -> {
                g.drawRoundRect(5, 7, 38, 34, 4, 4); g.drawLine(24, 14, 24, 34); g.drawLine(14, 24, 34, 24);
            }
            case PHARMACY -> {
                g.drawRoundRect(8, 6, 32, 36, 8, 8); g.drawLine(8, 24, 40, 24); g.drawLine(24, 6, 24, 24);
            }
            case BILLING -> {
                g.drawRoundRect(7, 5, 34, 38, 3, 3); g.drawLine(15, 14, 33, 14); g.drawLine(15, 22, 33, 22);
                g.drawString("$", 19, 37);
            }
            case REPORTS -> {
                g.drawLine(7, 41, 42, 41); g.drawLine(10, 38, 10, 26); g.drawLine(20, 38, 20, 16);
                g.drawLine(30, 38, 30, 21); g.drawLine(40, 38, 40, 7);
            }
            case LOGOUT -> { g.drawRoundRect(26, 5, 15, 38, 2, 2); g.drawLine(5, 24, 31, 24); g.drawLine(5, 24, 14, 15); g.drawLine(5, 24, 14, 33); }
            case PLUS -> { g.drawLine(24, 7, 24, 41); g.drawLine(7, 24, 41, 24); }
            case REFRESH -> { g.drawArc(7, 7, 34, 34, 35, 150); g.drawArc(7, 7, 34, 34, 215, 150); }
            case TRASH -> { g.drawRoundRect(12, 13, 24, 30, 3, 3); g.drawLine(8, 10, 40, 10); g.drawLine(18, 18, 18, 38); g.drawLine(24, 18, 24, 38); g.drawLine(30, 18, 30, 38); }
        }
        g.dispose();
    }
}
