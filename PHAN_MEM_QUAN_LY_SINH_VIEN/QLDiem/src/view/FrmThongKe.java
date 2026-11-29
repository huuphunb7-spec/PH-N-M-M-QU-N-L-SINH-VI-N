package view;

import dao.KetQuaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FrmThongKe extends JInternalFrame {
    private final KetQuaDAO dao = new KetQuaDAO();
    private final JComboBox<String> cboHK = new JComboBox<>();
    private final JLabel lblTong = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã SV", "Họ tên", "Học kỳ", "Tổng tín chỉ", "ĐTB học kỳ", "Xếp loại"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tbl = new JTable(model);
    private boolean loading = false;

    public FrmThongKe() {
        super("Thống kê điểm trung bình học kỳ", true, true, true, true);
        setSize(820, 540);
        setLayout(new BorderLayout(8, 8));

        JButton btnXem = UI.button("Xem thống kê");
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filter.setBorder(BorderFactory.createTitledBorder("Học kỳ"));
        filter.add(new JLabel("Học kỳ:")); filter.add(cboHK); filter.add(btnXem);
        cboHK.setPreferredSize(new Dimension(180, 26));

        JPanel north = new JPanel(new BorderLayout());
        north.add(UI.title("THỐNG KÊ ĐIỂM TRUNG BÌNH HỌC KỲ"), BorderLayout.NORTH);
        north.add(filter, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        lblTong.setBorder(BorderFactory.createEmptyBorder(4, 2, 2, 2));
        lblTong.setFont(lblTong.getFont().deriveFont(Font.BOLD));
        add(lblTong, BorderLayout.SOUTH);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        tbl.setRowHeight(24);

        btnXem.addActionListener(e -> thongKe());
        cboHK.addActionListener(e -> { if (!loading) thongKe(); });

        loading = true;
        try {
            cboHK.addItem("Tất cả");
            for (String hk : dao.getHocKyList()) cboHK.addItem(hk);
        } catch (SQLException ex) {
            UI.error(this, "Không tải được danh sách học kỳ: " + ex.getMessage());
        }
        loading = false;
        thongKe();
    }

    private void thongKe() {
        String hk = (String) cboHK.getSelectedItem();
        try {
            List<Object[]> rows = dao.thongKeHocKy(hk == null || hk.equals("Tất cả") ? null : hk);
            model.setRowCount(0);
            int xs = 0, gioi = 0, kha = 0, tb = 0, yeu = 0;
            for (Object[] r : rows) {
                model.addRow(r);
                switch ((String) r[5]) {
                    case "Xuất sắc": xs++; break;
                    case "Giỏi": gioi++; break;
                    case "Khá": kha++; break;
                    case "Trung bình": tb++; break;
                    default: yeu++;
                }
            }
            lblTong.setText("Tổng: " + rows.size() + " lượt | Xuất sắc: " + xs + " | Giỏi: " + gioi
                    + " | Khá: " + kha + " | Trung bình: " + tb + " | Yếu: " + yeu);
        } catch (SQLException ex) {
            UI.error(this, "Lỗi thống kê: " + ex.getMessage());
        }
    }
}
