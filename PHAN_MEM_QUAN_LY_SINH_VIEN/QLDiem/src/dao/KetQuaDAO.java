package dao;

import model.KetQua;
import util.DBConnect;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KetQuaDAO {

    public static String diemChu(double d) {
        if (d >= 8.5) return "A";
        if (d >= 7.0) return "B";
        if (d >= 5.5) return "C";
        if (d >= 4.0) return "D";
        return "F";
    }

    public static String xepLoai(double d) {
        if (d >= 9.0) return "Xuất sắc";
        if (d >= 8.0) return "Giỏi";
        if (d >= 7.0) return "Khá";
        if (d >= 5.0) return "Trung bình";
        return "Yếu";
    }

    public List<Object[]> search(String keyword) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT kq.MaSV, sv.HoTen, kq.MaMon, mh.TenMon, kq.HocKy, kq.DiemCC, kq.DiemGK, kq.DiemThi, kq.DiemTB "
                + "FROM KETQUA kq JOIN SINHVIEN sv ON kq.MaSV = sv.MaSV JOIN MONHOC mh ON kq.MaMon = mh.MaMon "
                + "WHERE kq.MaSV LIKE ? OR sv.HoTen LIKE ? OR kq.MaMon LIKE ? OR mh.TenMon LIKE ? "
                + "ORDER BY kq.HocKy, kq.MaSV, kq.MaMon";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String kw = "%" + keyword.trim() + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double tb = rs.getDouble("DiemTB");
                    rows.add(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getDouble(6), rs.getDouble(7), rs.getDouble(8), tb, diemChu(tb)});
                }
            }
        }
        return rows;
    }

    public boolean exists(String maSV, String maMon, String hocKy) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM KETQUA WHERE MaSV=? AND MaMon=? AND HocKy=?")) {
            ps.setString(1, maSV);
            ps.setString(2, maMon);
            ps.setString(3, hocKy);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public int insert(KetQua k) throws SQLException {
        String sql = "INSERT INTO KETQUA(MaSV,MaMon,HocKy,DiemCC,DiemGK,DiemThi) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getMaSV());
            ps.setString(2, k.getMaMon());
            ps.setString(3, k.getHocKy());
            ps.setDouble(4, k.getDiemCC());
            ps.setDouble(5, k.getDiemGK());
            ps.setDouble(6, k.getDiemThi());
            return ps.executeUpdate();
        }
    }

    public int update(KetQua k) throws SQLException {
        String sql = "UPDATE KETQUA SET DiemCC=?, DiemGK=?, DiemThi=? WHERE MaSV=? AND MaMon=? AND HocKy=?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, k.getDiemCC());
            ps.setDouble(2, k.getDiemGK());
            ps.setDouble(3, k.getDiemThi());
            ps.setString(4, k.getMaSV());
            ps.setString(5, k.getMaMon());
            ps.setString(6, k.getHocKy());
            return ps.executeUpdate();
        }
    }

    public int delete(String maSV, String maMon, String hocKy) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM KETQUA WHERE MaSV=? AND MaMon=? AND HocKy=?")) {
            ps.setString(1, maSV);
            ps.setString(2, maMon);
            ps.setString(3, hocKy);
            return ps.executeUpdate();
        }
    }

    public List<Object[]> thongKeHocKy() throws SQLException { return thongKeHocKy(null); }

    public List<Object[]> thongKeHocKy(String hocKy) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT sv.MaSV, sv.HoTen, kq.HocKy, SUM(mh.SoTinChi) AS TongTC, "
                + "ROUND(SUM(kq.DiemTB * mh.SoTinChi) / SUM(mh.SoTinChi), 2) AS DiemTBHK "
                + "FROM KETQUA kq JOIN SINHVIEN sv ON kq.MaSV = sv.MaSV JOIN MONHOC mh ON kq.MaMon = mh.MaMon "
                + (hocKy != null ? "WHERE kq.HocKy = ? " : "")
                + "GROUP BY sv.MaSV, sv.HoTen, kq.HocKy ORDER BY kq.HocKy, DiemTBHK DESC";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (hocKy != null) ps.setString(1, hocKy);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double tb = rs.getDouble("DiemTBHK");
                    rows.add(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getInt(4), tb, xepLoai(tb)});
                }
            }
        }
        return rows;
    }

    public List<String> getHocKyList() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT HocKy FROM KETQUA ORDER BY HocKy")) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    public List<Object[]> getBangDiem(String maSV) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT mh.MaMon, mh.TenMon, mh.SoTinChi, kq.HocKy, kq.DiemCC, kq.DiemGK, kq.DiemThi, kq.DiemTB "
                + "FROM KETQUA kq JOIN MONHOC mh ON kq.MaMon = mh.MaMon "
                + "WHERE kq.MaSV = ? ORDER BY kq.HocKy, mh.MaMon";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maSV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double tb = rs.getDouble("DiemTB");
                    rows.add(new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4),
                            rs.getDouble(5), rs.getDouble(6), rs.getDouble(7), tb, diemChu(tb)});
                }
            }
        }
        return rows;
    }
}
