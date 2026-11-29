package view;

import javax.swing.*;
import java.awt.*;

public class AppMenuBar extends JMenuBar {
    private static final Font MENU_FONT = new Font("Segoe UI", Font.BOLD, 14);

    public AppMenuBar() {
        setOpaque(true);
        setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
    }

    public JMenu addMenu(String text, int mnemonic) {
        JMenu m = new JMenu(text);
        m.setMnemonic(mnemonic);
        m.setFont(MENU_FONT);
        m.setForeground(Color.WHITE);
        add(m);
        return m;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, new Color(0x2E5FA8), 0, getHeight(), new Color(0x1B3F7A)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
