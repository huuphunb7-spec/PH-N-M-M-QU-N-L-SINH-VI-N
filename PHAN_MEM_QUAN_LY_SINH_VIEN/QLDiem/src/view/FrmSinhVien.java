package view;

import dao.SinhVienDAO;
import model.Lop;
import model.SinhVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FrmSinhVien extends JInternalFrame {
    private final SinhVienDAO dao = new SinhVienDAO();

    private final JTextField txtMa = new JTextField(), txtTen = new JTextField(),
            txtNgaySinh = new JTextField(), txtDiaChi = new JTextField(),
            txtSdt = new JTextField(), txtEmail = new JTextField(), txtTim = new JTextField(16);
    private final JComboBox<String> cboGT = new JComboBox<>(new String[]{"Nam", "Nữ"});
    private final JComboBox<Lop> cboLop = new JComboBox<>();
    private final JComboBox<Object> cboLoc = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Địa chỉ", "SĐT", "Email", "Mã lớp"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);

    public FrmSinhVien() {
        super("Quản lý sinh viên", true, true, true, true);
        setSize(980, 620);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));
        form.add(new JLabel("Mã SV:"));          form.add(txtMa);
        form.add(new JLabel("Họ tên:"));         form.add(txtTen);
        form.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); form.add(txtNgaySinh);
        form.add(new JLabel("Giới tính:"));      form.add(cboGT);
        form.add(new JLabel("Địa chỉ:"));        form.add(txtDiaChi);
        form.add(new JLabel("Số điện thoại:"));  form.add(txtSdt);
        form.add(new JLabel("Email:"));          form.add(txtEmail);
        form.add(new JLabel("Lớp:"));            form.add(cboLop);

        JButton btnThem = UI.button("Thêm"), btnSua = UI.button("Sửa"),
                btnXoa = UI.button("Xóa"), btnMoi = UI.button("Làm mới");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);

        JButton btnTim = UI.button("Tìm kiếm");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        search.setBorder(BorderFactory.createTitledBorder("Tìm kiếm / lọc"));
        search.add(new JLabel("Mã hoặc tên:")); search.add(txtTim);
        search.add(new JLabel("Lớp:")); search.add(cboLoc);
        search.add(btnTim);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(btns, BorderLayout.CENTER);
        top.add(search, BorderLayout.SOUTH);
        JPanel north = new JPanel(new BorderLayout());
        north.add(UI.title("QUẢN LÝ SINH VIÊN"), BorderLayout.NORTH);
        north.add(top, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setRowHeight(24);

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnMoi.addActionListener(e -> { clearForm(); txtTim.setText(""); cboLoc.setSelectedIndex(0); loadTable(); });
        btnTim.addActionListener(e -> tim());
        txtTim.addActionListener(e -> tim());
        tbl.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });

        loadLop();
        loadTable();
    }

    private void loadLop() {
        try {
            cboLoc.addItem("Tất cả");
            for (Lop l : dao.getAllLop()) { cboLop.addItem(l); cboLoc.addItem(l); }
        } catch (SQLException ex) {
            UI.error(this, "Không tải được danh sách lớp: " + ex.getMessage());
        }
    }

    private void fillTable(List<SinhVien> list) {
        model.setRowCount(0);
        for (SinhVien s : list) {
            model.addRow(new Object[]{s.getMaSV(), s.getHoTen(), s.getNgaySinh(), s.getGioiTinh(),
                    s.getDiaChi(), s.getSoDienThoai(), s.getEmail(), s.getMaLop()});
        }
    }

    private void loadTable() {
        try { fillTable(dao.getAll()); }
        catch (SQLException ex) { UI.error(this, "Lỗi tải dữ liệu: " + ex.getMessage()); }
    }

    private void tim() {
        try {
            Object sel = cboLoc.getSelectedItem();
            String maLop = (sel instanceof Lop) ? ((Lop) sel).getMaLop() : null;
            fillTable(dao.search(txtTim.getText(), maLop));
        } catch (SQLException ex) { UI.error(this, "Lỗi tìm kiếm: " + ex.getMessage()); }
    }

    private void fillForm() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        Object ns = model.getValueAt(r, 2);
        txtNgaySinh.setText(ns == null ? "" : ns.toString());
        cboGT.setSelectedItem(model.getValueAt(r, 3));
        txtDiaChi.setText(nz(model.getValueAt(r, 4)));
        txtSdt.setText(nz(model.getValueAt(r, 5)));
        txtEmail.setText(nz(model.getValueAt(r, 6)));
        String maLop = String.valueOf(model.getValueAt(r, 7));
        for (int i = 0; i < cboLop.getItemCount(); i++) {
            if (cboLop.getItemAt(i).getMaLop().equals(maLop)) { cboLop.setSelectedIndex(i); break; }
        }
        txtMa.setEnabled(false);
    }

    private static String nz(Object o) { return o == null ? "" : o.toString(); }

    private void clearForm() {
        txtMa.setText(""); txtTen.setText(""); txtNgaySinh.setText(""); txtDiaChi.setText("");
        txtSdt.setText(""); txtEmail.setText("");
        cboGT.setSelectedIndex(0);
        if (cboLop.getItemCount() > 0) cboLop.setSelectedIndex(0);
        txtMa.setEnabled(true);
        tbl.clearSelection();
    }

    private SinhVien readForm() {
        String ma = txtMa.getText().trim(), ten = txtTen.getText().trim();
        if (ma.isEmpty() || ten.isEmpty()) { UI.error(this, "Mã SV và họ tên không được để trống."); return null; }
        if (ma.length() > 10) { UI.error(this, "Mã SV tối đa 10 ký tự."); return null; }
        java.sql.Date ns = null;
        String s = txtNgaySinh.getText().trim();
        if (!s.isEmpty()) {
            try { ns = java.sql.Date.valueOf(s); }
            catch (IllegalArgumentException e) { UI.error(this, "Ngày sinh phải theo dạng yyyy-MM-dd, ví dụ 2005-03-12."); return null; }
        }
        String sdt = txtSdt.getText().trim();
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) { UI.error(this, "Số điện thoại chỉ gồm 9–11 chữ số."); return null; }
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) { UI.error(this, "Email không hợp lệ."); return null; }
        Lop lop = (Lop) cboLop.getSelectedItem();
        if (lop == null) { UI.error(this, "Chưa có lớp nào, hãy thêm dữ liệu bảng LOP."); return null; }
        return new SinhVien(ma, ten, ns, (String) cboGT.getSelectedItem(), txtDiaChi.getText().trim(),
                sdt.isEmpty() ? null : sdt, email.isEmpty() ? null : email, lop.getMaLop());
    }

    private void them() {
        SinhVien sv = readForm();
        if (sv == null) return;
        try {
            if (dao.exists(sv.getMaSV())) { UI.error(this, "Mã sinh viên đã tồn tại."); return; }
            dao.insert(sv);
            UI.info(this, "Thêm sinh viên thành công.");
            clearForm(); loadTable();
        } catch (SQLException ex) { UI.error(this, "Không thêm được: " + ex.getMessage()); }
    }

    private void sua() {
        if (tbl.getSelectedRow() < 0) { UI.error(this, "Hãy chọn một sinh viên trong bảng để sửa."); return; }
        SinhVien sv = readForm();
        if (sv == null) return;
        try {
            dao.update(sv);
            UI.info(this, "Cập nhật thành công.");
            clearForm(); loadTable();
        } catch (SQLException ex) { UI.error(this, "Không sửa được: " + ex.getMessage()); }
    }

    private void xoa() {
        int r = tbl.getSelectedRow();
        if (r < 0) { UI.error(this, "Hãy chọn một sinh viên trong bảng để xóa."); return; }
        String ma = String.valueOf(model.getValueAt(r, 0));
        if (!UI.confirm(this, "Xóa sinh viên " + ma + "?")) return;
        try {
            dao.delete(ma);
            clearForm(); loadTable();
        } catch (SQLException ex) {
            UI.error(this, "Không xóa được (sinh viên có thể đã có điểm): " + ex.getMessage());
        }
    }
}
