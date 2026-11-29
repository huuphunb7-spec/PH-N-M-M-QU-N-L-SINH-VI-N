package view;

import dao.MonHocDAO;
import model.MonHoc;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FrmMonHoc extends JInternalFrame {
    private final MonHocDAO dao = new MonHocDAO();
    private final JTextField txtMa = new JTextField(), txtTen = new JTextField(),
            txtTC = new JTextField(), txtTim = new JTextField(18);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã môn", "Tên môn", "Số tín chỉ"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);

    public FrmMonHoc() {
        super("Quản lý môn học", true, true, true, true);
        setSize(720, 520);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin môn học"));
        form.add(new JLabel("Mã môn:"));      form.add(txtMa);
        form.add(new JLabel("Tên môn:"));     form.add(txtTen);
        form.add(new JLabel("Số tín chỉ (1–10):")); form.add(txtTC);

        JButton btnThem = UI.button("Thêm"), btnSua = UI.button("Sửa"),
                btnXoa = UI.button("Xóa"), btnMoi = UI.button("Làm mới"), btnTim = UI.button("Tìm kiếm");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa); btns.add(btnMoi);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        search.setBorder(BorderFactory.createTitledBorder("Tìm kiếm"));
        search.add(new JLabel("Mã hoặc tên môn:")); search.add(txtTim); search.add(btnTim);

        JPanel top = new JPanel(new BorderLayout());
        top.add(UI.title("QUẢN LÝ MÔN HỌC"), BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout());
        mid.add(form, BorderLayout.NORTH);
        mid.add(btns, BorderLayout.CENTER);
        mid.add(search, BorderLayout.SOUTH);
        top.add(mid, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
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
        tbl.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });
        load("");
    }

    private void load(String kw) {
        try {
            List<MonHoc> list = dao.search(kw);
            model.setRowCount(0);
            for (MonHoc m : list) model.addRow(new Object[]{m.getMaMon(), m.getTenMon(), m.getSoTinChi()});
        } catch (SQLException ex) { UI.error(this, "Lỗi tải dữ liệu: " + ex.getMessage()); }
    }

    private void fillForm() {
        int r = tbl.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(String.valueOf(model.getValueAt(r, 0)));
        txtTen.setText(String.valueOf(model.getValueAt(r, 1)));
        txtTC.setText(String.valueOf(model.getValueAt(r, 2)));
        txtMa.setEnabled(false);
    }

    private void clearForm() {
        txtMa.setText(""); txtTen.setText(""); txtTC.setText("");
        txtMa.setEnabled(true);
        tbl.clearSelection();
    }

    private MonHoc readForm() {
        String ma = txtMa.getText().trim(), ten = txtTen.getText().trim();
        if (ma.isEmpty() || ten.isEmpty()) { UI.error(this, "Mã môn và tên môn không được để trống."); return null; }
        int tc;
        try { tc = Integer.parseInt(txtTC.getText().trim()); }
        catch (NumberFormatException e) { UI.error(this, "Số tín chỉ phải là số nguyên."); return null; }
        if (tc < 1 || tc > 10) { UI.error(this, "Số tín chỉ phải từ 1 đến 10."); return null; }
        return new MonHoc(ma, ten, tc);
    }

    private void them() {
        MonHoc m = readForm();
        if (m == null) return;
        try {
            if (dao.exists(m.getMaMon())) { UI.error(this, "Mã môn đã tồn tại."); return; }
            dao.insert(m);
            UI.info(this, "Thêm môn học thành công.");
            clearForm(); load("");
        } catch (SQLException ex) { UI.error(this, "Không thêm được: " + ex.getMessage()); }
    }

    private void sua() {
        if (tbl.getSelectedRow() < 0) { UI.error(this, "Hãy chọn một môn trong bảng để sửa."); return; }
        MonHoc m = readForm();
        if (m == null) return;
        try {
            dao.update(m);
            UI.info(this, "Cập nhật thành công.");
            clearForm(); load("");
        } catch (SQLException ex) { UI.error(this, "Không sửa được: " + ex.getMessage()); }
    }

    private void xoa() {
        int r = tbl.getSelectedRow();
        if (r < 0) { UI.error(this, "Hãy chọn một môn trong bảng để xóa."); return; }
        String ma = String.valueOf(model.getValueAt(r, 0));
        if (!UI.confirm(this, "Xóa môn học " + ma + "?")) return;
        try {
            dao.delete(ma);
            clearForm(); load("");
        } catch (SQLException ex) {
            UI.error(this, "Không xóa được (môn đã có điểm): " + ex.getMessage());
        }
    }
}
