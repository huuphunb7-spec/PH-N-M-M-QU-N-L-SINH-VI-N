package view;

import javax.swing.*;
import java.awt.*;

public class UI {
    public static void info(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
    public static void error(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
    public static boolean confirm(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    public static JLabel title(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l.setForeground(new Color(0x1F3864));
        l.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        return l;
    }
    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        return b;
    }
}
