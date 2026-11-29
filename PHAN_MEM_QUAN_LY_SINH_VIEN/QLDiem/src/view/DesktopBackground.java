package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public class DesktopBackground extends JDesktopPane {
    private static final Color TOP = Color.WHITE;
    private static final Color BOTTOM = new Color(0xDCE8F7);
    private static final String TITLE = "Phần mềm Quản lý điểm";

    private String nguoiDung = "";

    public void setNguoiDung(String ten) {
        this.nguoiDung = ten == null ? "" : ten;
        repaint();
    }

    public DesktopBackground() {
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth(), h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, TOP, 0, h, BOTTOM));
        g2.fillRect(0, 0, w, h);

        double s = Math.max(0.6, Math.min(1.4, Math.min(w / 1100.0, h / 615.0)));
        drawGraduationCap(g2, w / 2, (int) (h * 0.39), s);
        drawTitleBox(g2, w / 2, (int) (h * 0.61), s);
        drawGreeting(g2, w / 2, (int) (h * 0.61 + 88 * s / 2 + 34 * s), s);
        g2.dispose();
    }

    private void drawGraduationCap(Graphics2D g2, int cx, int cy, double s) {
        AffineTransform old = g2.getTransform();
        g2.translate(cx, cy);
        g2.scale(s, s);
        g2.translate(0, -44);

        g2.setColor(new Color(0x1F5BB5));
        g2.fill(new RoundRectangle2D.Double(-30, 30, 60, 26, 8, 8));

        Path2D board = new Path2D.Double();
        board.moveTo(0, 0);
        board.lineTo(58, 22);
        board.lineTo(0, 44);
        board.lineTo(-58, 22);
        board.closePath();
        g2.setColor(new Color(0x2F6FC9));
        g2.fill(board);

        g2.setColor(new Color(0x3F7FD8));
        g2.fill(new RoundRectangle2D.Double(-60, 52, 120, 18, 6, 6));
        g2.setColor(new Color(0x205BB5));
        g2.fill(new RoundRectangle2D.Double(-68, 70, 136, 17, 6, 6));

        g2.setColor(new Color(0xE8B923));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(50, 24, 50, 56);
        g2.fill(new Ellipse2D.Double(44, 53, 12, 12));

        g2.setTransform(old);
    }

    private void drawGreeting(Graphics2D g2, int cx, int y, double s) {
        if (nguoiDung.isEmpty()) return;
        String text = "Xin chào, " + nguoiDung;
        g2.setFont(new Font("Arial", Font.PLAIN, (int) Math.round(20 * s)));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(0x3F5E8C));
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private void drawTitleBox(Graphics2D g2, int cx, int cy, double s) {
        g2.setFont(new Font("Arial", Font.BOLD, (int) Math.round(40 * s)));
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(TITLE);
        int boxW = textW + (int) (100 * s), boxH = (int) (88 * s);
        int x = cx - boxW / 2, y = cy - boxH / 2;

        g2.setColor(new Color(0xCFE0F5));
        g2.fill(new RoundRectangle2D.Double(x, y, boxW, boxH, 30 * s, 30 * s));
        g2.setColor(new Color(0x0D2B6B));
        g2.drawString(TITLE, cx - textW / 2, y + (boxH - fm.getHeight()) / 2 + fm.getAscent());
    }
}
