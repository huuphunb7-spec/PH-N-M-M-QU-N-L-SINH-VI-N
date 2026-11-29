package view;

import dao.KetQuaDAO;
import dao.MonHocDAO;
import dao.SinhVienDAO;
import model.KetQua;
import model.MonHoc;
import model.SinhVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FrmDiem extends JInternalFrame {
    private final KetQuaDAO dao = new KetQuaDAO();
    private final JComboBox<SinhVien> cboSV = new JComboBox<>();
    private final JComboBox<MonHoc> cboMon = new JComboBox<>();
    private final JTextField txtHocKy = new JTextField(), txtCC = new JTextField(),
            txtGK = new JTextField(), txtThi = new JTextField(), txtTim = new JTextField(18);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Mã môn", "Tên môn", "Học kỳ", "CC", "GK", "Thi", "Điểm TB", "Điểm chữ"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);

    public FrmDiem() {
        super("Quản lý kết quả học tập", true, true, true, true);
        setSize(1060, 640);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Nhập điểm (Điểm TB = 10% CC + 30% GK + 60% Thi)"));
        form.add(new JLabel("Sinh viên:"));  form.add(cboSV);
        form.add(new JLabel("Môn học:"));    form.add(cboMon);
        form.add(new JLabel("Học kỳ (VD 2026-2027_HK1):")); form.add(txtHocKy);
        form.add(new JLabel("Điểm chuyên cần:"));  form.add(txtCC);
        form.add(new JLabel("Điểm giữa kỳ:"));     form.add(txtGK);
        form.add(new JLabel("Điểm thi:"));         form.add(txtThi);

        JButton btnThem = UI.button("Thêm"), btnSua = UI.button("Sửa"), btnXoa = UI.button("Xóa"),
                btnMoi = UI.button("Làm mới"), btnTK = UI.button("Thống kê ĐTB học kỳ"), btnTim = UI.button("Tìm kiếm");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi); btns.add(btnTK);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        search.setBorder(BorderFactory.createTitledBorder("Tìm kiếm"));
        search.add(new JLabel("Mã/tên sinh viên hoặc môn:")); search.add(txtTim); search.add(btnTim);

        JPanel mid = new JPanel(new BorderLayout());
        mid.add(form, BorderLayout.NORTH);
        mid.add(btns, BorderLayout.CENTER);
        mid.add(search, BorderLayout.SOUTH);
        JPanel north = new JPanel(new BorderLayout());
        north.add(UI.title("QUẢN LÝ KẾT QUẢ HỌC TẬP"), BorderLayout.NORTH);
        north.add(mid, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setRowHeight(24);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> { clearForm(); txtTim.setText(""); load(""); });
        btnTim.addActionListener(e -> load(txtTim.getText()));
        txtTim.addActionListener(e -> load(txtTim.getText()));
        btnTK.addActionListener(e -> thongKe());
        tbl.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });

        loadCombo();
        load("");
    }

    private void loadCombo() {
        try {
            for (SinhVien s : new SinhVienDAO().getAll()) cboSV.addItem(s);
            for (MonHoc m : new MonHocDAO().getAll()) cboMon.addItem(m);
        } catch (SQLException ex) { UI.error(this, "Không tải được danh sách sinh viên/môn học: " + ex.getMessage()); }
    }

    private void load(String kw) {
        try {
            List<Object[]> rows = dao.search(kw);
            model.setRowCount(0);
            for (Object[] r : rows) model.addRow(r);
        } catch (SQLException ex) { UI.error(this, "Lỗi tải dữ liệu: " + ex.getMessage()); }
    }

    private void fillForm() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        String maSV = String.valueOf(model.getValueAt(r, 0)), maMon = String.valueOf(model.getValueAt(r, 2));
        for (int i = 0; i < cboSV.getItemCount(); i++)
            if (cboSV.getItemAt(i).getMaSV().equals(maSV)) { cboSV.setSelectedIndex(i); break; }
        for (int i = 0; i < cboMon.getItemCount(); i++)
            if (cboMon.getItemAt(i).getMaMon().equals(maMon)) { cboMon.setSelectedIndex(i); break; }
        txtHocKy.setText(String.valueOf(model.getValueAt(r, 4)));
        txtCC.setText(String.valueOf(model.getValueAt(r, 5)));
        txtGK.setText(String.valueOf(model.getValueAt(r, 6)));
        txtThi.setText(String.valueOf(model.getValueAt(r, 7)));
        cboSV.setEnabled(false); cboMon.setEnabled(false); txtHocKy.setEnabled(false);
    }

    private void clearForm() {
        txtHocKy.setText(""); txtCC.setText(""); txtGK.setText(""); txtThi.setText("");
        cboSV.setEnabled(true); cboMon.setEnabled(true); txtHocKy.setEnabled(true);
        tbl.clearSelection();
    }

    private double diem(JTextField f, String ten) {
        double d;
        try { d = Double.parseDouble(f.getText().trim().replace(',', '.')); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(ten + " phải là số."); }
        if (d < 0 || d > 10) throw new IllegalArgumentException(ten + " phải nằm trong khoảng 0–10.");
        return d;
    }

    private KetQua readForm() {
        SinhVien sv = (SinhVien) cboSV.getSelectedItem();
        MonHoc mh = (MonHoc) cboMon.getSelectedItem();
        String hk = txtHocKy.getText().trim();
        if (sv == null || mh == null) { UI.error(this, "Cần có sinh viên và môn học trước khi nhập điểm."); return null; }
        if (hk.isEmpty()) { UI.error(this, "Học kỳ không được để trống."); return null; }
        try {
            return new KetQua(sv.getMaSV(), mh.getMaMon(), hk,
                    diem(txtCC, "Điểm chuyên cần"), diem(txtGK, "Điểm giữa kỳ"), diem(txtThi, "Điểm thi"));
        } catch (IllegalArgumentException ex) {
            UI.error(this, ex.getMessage());
            return null;
        }
    }

    private void them() {
        KetQua k = readForm();
        if (k == null) return;
        try {
            if (dao.exists(k.getMaSV(), k.getMaMon(), k.getHocKy())) {
                UI.error(this, "Sinh viên này đã có điểm môn này trong học kỳ đó. Hãy chọn dòng trong bảng và bấm Sửa.");
                return;
            }
            dao.insert(k);
            UI.info(this, "Thêm điểm thành công.");
            clearForm(); load("");
        } catch (SQLException ex) { UI.error(this, "Không thêm được: " + ex.getMessage()); }
    }

    private void sua() {
        if (tbl.getSelectedRow() < 0) { UI.error(this, "Hãy chọn một dòng trong bảng để sửa."); return; }
        KetQua k = readForm();
        if (k == null) return;
        try {
            dao.update(k);
            UI.info(this, "Cập nhật điểm thành công.");
            clearForm(); load("");
        } catch (SQLException ex) { UI.error(this, "Không sửa được: " + ex.getMessage()); }
    }

    private void xoa() {
        int r = tbl.getSelectedRow();
        if (r < 0) { UI.error(this, "Hãy chọn một dòng trong bảng để xóa."); return; }
        if (!UI.confirm(this, "Xóa điểm đã chọn?")) return;
        try {
            dao.delete(String.valueOf(model.getValueAt(r, 0)), String.valueOf(model.getValueAt(r, 2)),
                    String.valueOf(model.getValueAt(r, 4)));
            clearForm(); load("");
        } catch (SQLException ex) { UI.error(this, "Không xóa được: " + ex.getMessage()); }
    }

    private void thongKe() {
        try {
            DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Mã SV", "Họ tên", "Học kỳ", "Tổng tín chỉ", "ĐTB học kỳ", "Xếp loại"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            for (Object[] r : dao.thongKeHocKy()) m.addRow(r);
            JTable t = new JTable(m);
            t.setRowHeight(24);
            JScrollPane sp = new JScrollPane(t);
            sp.setPreferredSize(new Dimension(640, 320));
            JOptionPane.showMessageDialog(this, sp, "Thống kê điểm trung bình học kỳ", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException ex) { UI.error(this, "Lỗi thống kê: " + ex.getMessage()); }
    }
}
