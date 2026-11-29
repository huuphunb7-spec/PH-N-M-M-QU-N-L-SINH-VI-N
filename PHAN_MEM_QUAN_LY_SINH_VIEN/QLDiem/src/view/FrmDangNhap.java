package view;

import dao.TaiKhoanDAO;
import model.TaiKhoan;
import util.DBConnect;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class FrmDangNhap extends JFrame {
    private static final int SO_LAN_TOI_DA = 5;

    private final TaiKhoanDAO dao = new TaiKhoanDAO();
    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JCheckBox chkHien = new JCheckBox("Hiện mật khẩu");
    private int soLanSai = 0;

    public FrmDangNhap() {
        super("ĐĂNG NHẬP - PHẦN MỀM QUẢN LÝ ĐIỂM SINH VIÊN");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 360);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), new Color(0xDCE8F7)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(18, 30, 20, 30));
        setContentPane(root);

        JLabel tieuDe = new JLabel("ĐĂNG NHẬP HỆ THỐNG", SwingConstants.CENTER);
        tieuDe.setFont(new Font("Arial", Font.BOLD, 24));
        tieuDe.setForeground(new Color(0x0D2B6B));
        JLabel phu = new JLabel("Phần mềm Quản lý điểm sinh viên", SwingConstants.CENTER);
        phu.setForeground(new Color(0x3F5E8C));
        JPanel dau = new JPanel(new GridLayout(2, 1, 0, 4));
        dau.setOpaque(false);
        dau.add(tieuDe);
        dau.add(phu);
        root.add(dau, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 6, 8, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        form.add(new JLabel("Tên đăng nhập:"), c);
        c.gridx = 1; c.weightx = 1;
        form.add(txtUser, c);
        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        form.add(new JLabel("Mật khẩu:"), c);
        c.gridx = 1; c.weightx = 1;
        form.add(txtPass, c);
        c.gridx = 1; c.gridy = 2;
        chkHien.setOpaque(false);
        form.add(chkHien, c);
        root.add(form, BorderLayout.CENTER);

        JButton btnDangNhap = UI.button("Đăng nhập");
        JButton btnThoat = UI.button("Thoát");
        JButton btnKiemTra = UI.button("Kiểm tra kết nối");
        btnDangNhap.setPreferredSize(new Dimension(120, 32));
        btnThoat.setPreferredSize(new Dimension(120, 32));
        btnKiemTra.setPreferredSize(new Dimension(150, 32));
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        nut.setOpaque(false);
        nut.add(btnDangNhap);
        nut.add(btnKiemTra);
        nut.add(btnThoat);
        root.add(nut, BorderLayout.SOUTH);

        char macDinh = txtPass.getEchoChar();
        chkHien.addActionListener(e -> txtPass.setEchoChar(chkHien.isSelected() ? (char) 0 : macDinh));
        btnDangNhap.addActionListener(e -> dangNhap());
        btnThoat.addActionListener(e -> System.exit(0));
        btnKiemTra.addActionListener(e -> {
            String kq = DBConnect.chanDoan();
            if (DBConnect.hopLe(kq)) UI.info(this, kq);
            else UI.error(this, kq);
        });
        getRootPane().setDefaultButton(btnDangNhap);
    }

    private void dangNhap() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            UI.error(this, "Vui lòng nhập tên đăng nhập và mật khẩu.");
            return;
        }
        try {
            TaiKhoan tk = dao.dangNhap(user, pass);
            if (tk != null) {
                dispose();
                new MainFrame(tk).setVisible(true);
                return;
            }
            soLanSai++;
            if (soLanSai >= SO_LAN_TOI_DA) {
                UI.error(this, "Bạn đã nhập sai " + SO_LAN_TOI_DA + " lần. Chương trình sẽ đóng.");
                System.exit(0);
            }
            UI.error(this, "Tên đăng nhập hoặc mật khẩu không đúng.\nCòn " + (SO_LAN_TOI_DA - soLanSai) + " lần thử.");
            txtPass.setText("");
            txtPass.requestFocus();
        } catch (SQLException ex) {
            UI.error(this, "Không đăng nhập được: " + ex.getMessage() + "\n\n" + DBConnect.chanDoan());
        }
    }
}
