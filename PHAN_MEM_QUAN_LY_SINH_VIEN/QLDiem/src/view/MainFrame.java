package view;

import model.TaiKhoan;
import util.DBConnect;

import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class MainFrame extends JFrame {
    private final DesktopBackground desktop = new DesktopBackground();
    private final Map<Class<?>, JInternalFrame> opened = new HashMap<>();
    private final TaiKhoan taiKhoan;

    public MainFrame(TaiKhoan taiKhoan) {
        super("PHẦN MỀM QUẢN LÝ ĐIỂM SINH VIÊN");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1180, 740);
        setLocationRelativeTo(null);
        this.taiKhoan = taiKhoan;
        desktop.setNguoiDung(taiKhoan.getHoTen());
        setContentPane(desktop);
        setJMenuBar(buildMenuBar());
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { thoat(); }
        });
    }

    private JMenuBar buildMenuBar() {
        AppMenuBar bar = new AppMenuBar();

        JMenu mHeThong = bar.addMenu("Hệ thống", KeyEvent.VK_H);
        mHeThong.add(item("Kiểm tra kết nối CSDL", null, e -> kiemTraKetNoi(true)));
        mHeThong.add(item("Đóng tất cả cửa sổ", null, e -> dongTatCa()));
        mHeThong.addSeparator();
        mHeThong.add(item("Đổi mật khẩu", null, e -> doiMatKhau()));
        mHeThong.add(item("Đăng xuất", key(KeyEvent.VK_L), e -> dangXuat()));
        mHeThong.add(item("Thoát", key(KeyEvent.VK_Q), e -> thoat()));

        JMenu mQuanLy = bar.addMenu("Quản lý", KeyEvent.VK_Q);
        mQuanLy.add(item("Quản lý sinh viên", key(KeyEvent.VK_1),
                e -> open(FrmSinhVien.class, FrmSinhVien::new)));
        mQuanLy.add(item("Quản lý môn học", key(KeyEvent.VK_2),
                e -> open(FrmMonHoc.class, FrmMonHoc::new)));
        mQuanLy.add(item("Quản lý điểm", key(KeyEvent.VK_3),
                e -> open(FrmDiem.class, FrmDiem::new)));

        JMenu mTraCuu = bar.addMenu("Tra cứu", KeyEvent.VK_T);
        mTraCuu.add(item("Tra cứu bảng điểm sinh viên", key(KeyEvent.VK_4),
                e -> open(FrmTraCuu.class, FrmTraCuu::new)));
        mTraCuu.add(item("Thống kê điểm trung bình học kỳ", key(KeyEvent.VK_5),
                e -> open(FrmThongKe.class, FrmThongKe::new)));

        JMenu mTroGiup = bar.addMenu("Trợ giúp", KeyEvent.VK_G);
        mTroGiup.add(item("Hướng dẫn sử dụng", key(KeyEvent.VK_F1), e -> huongDan()));
        mTroGiup.add(item("Giới thiệu", null, e -> gioiThieu()));
        return bar;
    }

    private static KeyStroke key(int vk) {
        if (vk == KeyEvent.VK_F1) return KeyStroke.getKeyStroke(vk, 0);
        return KeyStroke.getKeyStroke(vk, InputEvent.CTRL_DOWN_MASK);
    }

    private static JMenuItem item(String text, KeyStroke ks, java.awt.event.ActionListener al) {
        JMenuItem mi = new JMenuItem(text);
        if (ks != null) mi.setAccelerator(ks);
        mi.addActionListener(al);
        return mi;
    }

    private void open(Class<?> cls, Supplier<JInternalFrame> factory) {
        JInternalFrame f = opened.get(cls);
        if (f == null || f.isClosed()) {
            f = factory.get();
            desktop.add(f);
            centre(f);
            opened.put(cls, f);
        }
        f.setVisible(true);
        try {
            f.setIcon(false);
            f.setSelected(true);
        } catch (PropertyVetoException ignored) { }
        f.toFront();
    }

    private void centre(JInternalFrame f) {
        Dimension d = desktop.getSize();
        int w = Math.min(f.getWidth(), Math.max(300, d.width - 40));
        int h = Math.min(f.getHeight(), Math.max(300, d.height - 40));
        f.setSize(w, h);
        f.setLocation(Math.max(0, (d.width - w) / 2), Math.max(0, (d.height - h) / 2));
    }

    private void dongTatCa() {
        for (JInternalFrame f : desktop.getAllFrames()) f.dispose();
        opened.clear();
    }

    private void kiemTraKetNoi(boolean baoThanhCong) {
        String kq = DBConnect.chanDoan();
        if (DBConnect.hopLe(kq)) {
            if (baoThanhCong) UI.info(this, kq);
        } else {
            UI.error(this, kq);
        }
    }

    private void dangXuat() {
        if (!UI.confirm(this, "Đăng xuất tài khoản " + taiKhoan.getTenDangNhap() + "?")) return;
        dispose();
        new FrmDangNhap().setVisible(true);
    }

    private void doiMatKhau() {
        JPasswordField cu = new JPasswordField(16), moi = new JPasswordField(16), nhapLai = new JPasswordField(16);
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Mật khẩu hiện tại:")); p.add(cu);
        p.add(new JLabel("Mật khẩu mới:")); p.add(moi);
        p.add(new JLabel("Nhập lại mật khẩu mới:")); p.add(nhapLai);
        int kq = JOptionPane.showConfirmDialog(this, p, "Đổi mật khẩu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (kq != JOptionPane.OK_OPTION) return;
        String mCu = new String(cu.getPassword()), mMoi = new String(moi.getPassword());
        if (mCu.isEmpty() || mMoi.isEmpty()) { UI.error(this, "Vui lòng nhập đầy đủ thông tin."); return; }
        if (mMoi.length() < 6) { UI.error(this, "Mật khẩu mới phải có ít nhất 6 ký tự."); return; }
        if (!mMoi.equals(new String(nhapLai.getPassword()))) { UI.error(this, "Mật khẩu nhập lại không khớp."); return; }
        try {
            if (new dao.TaiKhoanDAO().doiMatKhau(taiKhoan.getTenDangNhap(), mCu, mMoi)) UI.info(this, "Đổi mật khẩu thành công.");
            else UI.error(this, "Mật khẩu hiện tại không đúng.");
        } catch (java.sql.SQLException ex) {
            UI.error(this, "Không đổi được mật khẩu: " + ex.getMessage());
        }
    }

    private void thoat() {
        if (UI.confirm(this, "Bạn có chắc muốn thoát chương trình?")) System.exit(0);
    }

    private void huongDan() {
        UI.info(this,
                "HƯỚNG DẪN SỬ DỤNG\n\n"
                + "1. Quản lý > Quản lý sinh viên (Ctrl+1): thêm, sửa, xóa, tìm kiếm, lọc theo lớp.\n"
                + "2. Quản lý > Quản lý môn học (Ctrl+2): thêm, sửa, xóa, tìm kiếm môn học.\n"
                + "3. Quản lý > Quản lý điểm (Ctrl+3): nhập điểm CC, GK, Thi; hệ thống tự tính điểm TB và điểm chữ.\n"
                + "4. Tra cứu > Tra cứu bảng điểm (Ctrl+4): xem điểm một sinh viên, lọc theo học kỳ.\n"
                + "5. Tra cứu > Thống kê (Ctrl+5): điểm trung bình học kỳ và số lượng theo xếp loại.\n\n"
                + "Để sửa/xóa: bấm chọn một dòng trong bảng, chỉnh dữ liệu rồi bấm Sửa hoặc Xóa.\n"
                + "Điểm TB = 10% chuyên cần + 30% giữa kỳ + 60% thi.");
    }

    private void gioiThieu() {
        UI.info(this,
                "PHẦN MỀM QUẢN LÝ ĐIỂM SINH VIÊN\n\n"
                + "Công nghệ: Java Swing kết hợp SQL Server (JDBC)\n"
                + "Cơ sở dữ liệu: QLDiem (KHOA, LOP, SINHVIEN, MONHOC, KETQUA, TAIKHOAN)\n"
                + "Phiên bản 1.0");
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) { UIManager.setLookAndFeel(info.getClassName()); break; }
            }
        } catch (Exception ignored) { }
        UIManager.put("OptionPane.yesButtonText", "Có");
        UIManager.put("OptionPane.noButtonText", "Không");
        UIManager.put("OptionPane.okButtonText", "Đồng ý");
        UIManager.put("OptionPane.cancelButtonText", "Hủy");

        SwingUtilities.invokeLater(() -> {
            new FrmDangNhap().setVisible(true);
        });
    }
}
