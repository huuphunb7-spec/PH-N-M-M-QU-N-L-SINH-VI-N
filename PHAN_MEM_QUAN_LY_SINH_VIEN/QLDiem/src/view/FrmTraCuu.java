package view;

import dao.KetQuaDAO;
import dao.SinhVienDAO;
import model.SinhVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FrmTraCuu extends JInternalFrame {
    private final KetQuaDAO dao = new KetQuaDAO();
    private final JComboBox<SinhVien> cboSV = new JComboBox<>();
    private final JComboBox<String> cboHK = new JComboBox<>();
    private final JLabel lblHoTen = new JLabel("-"), lblLop = new JLabel("-"), lblNgaySinh = new JLabel("-"),
            lblTC = new JLabel("-"), lblDTB = new JLabel("-"), lblXL = new JLabel("-");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã môn", "Tên môn", "Số TC", "Học kỳ", "CC", "GK", "Thi", "Điểm TB", "Điểm chữ"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);
    private boolean loading = false;

    public FrmTraCuu() {
        super("Tra cứu bảng điểm sinh viên", true, true, true, true);
        setSize(900, 560);
        setLayout(new BorderLayout(8, 8));

        JButton btnTra = UI.button("Tra cứu");
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filter.setBorder(BorderFactory.createTitledBorder("Điều kiện tra cứu"));
        filter.add(new JLabel("Sinh viên:")); filter.add(cboSV);
        filter.add(new JLabel("Học kỳ:"));    filter.add(cboHK);
        filter.add(btnTra);
        cboSV.setPreferredSize(new Dimension(240, 26));
        cboHK.setPreferredSize(new Dimension(170, 26));

        JPanel info = new JPanel(new GridLayout(3, 4, 8, 6));
        info.setBorder(BorderFactory.createTitledBorder("Thông tin và kết quả"));
        info.add(new JLabel("Họ tên:"));            info.add(lblHoTen);
        info.add(new JLabel("Lớp:"));               info.add(lblLop);
        info.add(new JLabel("Ngày sinh:"));         info.add(lblNgaySinh);
        info.add(new JLabel("Tổng số tín chỉ:"));   info.add(lblTC);
        info.add(new JLabel("Điểm TB (trọng số TC):")); info.add(lblDTB);
        info.add(new JLabel("Xếp loại:"));          info.add(lblXL);
        for (JLabel l : new JLabel[]{lblHoTen, lblLop, lblNgaySinh, lblTC, lblDTB, lblXL})
            l.setFont(l.getFont().deriveFont(Font.BOLD));

        JPanel north = new JPanel(new BorderLayout());
        north.add(UI.title("TRA CỨU BẢNG ĐIỂM"), BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout());
        mid.add(filter, BorderLayout.NORTH);
        mid.add(info, BorderLayout.SOUTH);
        north.add(mid, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        tbl.setRowHeight(24);

        btnTra.addActionListener(e -> traCuu());
        cboSV.addActionListener(e -> { if (!loading) traCuu(); });
        cboHK.addActionListener(e -> { if (!loading) traCuu(); });

        loadCombo();
        traCuu();
    }

    private void loadCombo() {
        loading = true;
        try {
            for (SinhVien s : new SinhVienDAO().getAll()) cboSV.addItem(s);
            cboHK.addItem("Tất cả");
            for (String hk : dao.getHocKyList()) cboHK.addItem(hk);
        } catch (SQLException ex) {
            UI.error(this, "Không tải được danh sách: " + ex.getMessage());
        }
        loading = false;
    }

    private void traCuu() {
        SinhVien sv = (SinhVien) cboSV.getSelectedItem();
        model.setRowCount(0);
        if (sv == null) return;
        lblHoTen.setText(sv.getHoTen());
        lblLop.setText(sv.getMaLop());
        lblNgaySinh.setText(sv.getNgaySinh() == null ? "-" : sv.getNgaySinh().toString());
        String hk = (String) cboHK.getSelectedItem();
        boolean all = hk == null || hk.equals("Tất cả");
        try {
            List<Object[]> rows = dao.getBangDiem(sv.getMaSV());
            int tongTC = 0;
            double tong = 0;
            for (Object[] r : rows) {
                if (!all && !hk.equals(r[3])) continue;
                model.addRow(r);
                int tc = (Integer) r[2];
                tongTC += tc;
                tong += ((Double) r[7]) * tc;
            }
            lblTC.setText(String.valueOf(tongTC));
            if (tongTC == 0) { lblDTB.setText("-"); lblXL.setText("Chưa có điểm"); return; }
            double dtb = Math.round(tong / tongTC * 100.0) / 100.0;
            lblDTB.setText(String.valueOf(dtb));
            lblXL.setText(KetQuaDAO.xepLoai(dtb));
        } catch (SQLException ex) {
            UI.error(this, "Lỗi tra cứu: " + ex.getMessage());
        }
    }
}
