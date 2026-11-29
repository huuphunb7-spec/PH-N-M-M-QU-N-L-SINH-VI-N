package dao;

import model.Lop;
import model.SinhVien;
import util.DBConnect;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SinhVienDAO {

    private SinhVien map(ResultSet rs) throws SQLException {
        return new SinhVien(rs.getString("MaSV"), rs.getString("HoTen"), rs.getDate("NgaySinh"),
                rs.getString("GioiTinh"), rs.getString("DiaChi"), rs.getString("SoDienThoai"),
                rs.getString("Email"), rs.getString("MaLop"));
    }

    public List<Lop> getAllLop() throws SQLException {
        List<Lop> list = new ArrayList<>();
        String sql = "SELECT MaLop, TenLop FROM LOP ORDER BY MaLop";
        try (Connection c = DBConnect.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new Lop(rs.getString(1), rs.getString(2)));
        }
        return list;
    }

    public List<SinhVien> getAll() throws SQLException {
        return search("", null);
    }

    public List<SinhVien> search(String keyword, String maLop) throws SQLException {
        List<SinhVien> list = new ArrayList<>();
        String sql = "SELECT * FROM SINHVIEN WHERE (MaSV LIKE ? OR HoTen LIKE ?)"
                + (maLop != null ? " AND MaLop = ?" : "") + " ORDER BY MaSV";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String kw = "%" + keyword.trim() + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            if (maLop != null) ps.setString(3, maLop);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public boolean exists(String maSV) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM SINHVIEN WHERE MaSV = ?")) {
            ps.setString(1, maSV);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public int insert(SinhVien s) throws SQLException {
        String sql = "INSERT INTO SINHVIEN(MaSV,HoTen,NgaySinh,GioiTinh,DiaChi,SoDienThoai,Email,MaLop) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getMaSV());
            ps.setString(2, s.getHoTen());
            ps.setDate(3, s.getNgaySinh());
            ps.setString(4, s.getGioiTinh());
            ps.setString(5, s.getDiaChi());
            ps.setString(6, s.getSoDienThoai());
            ps.setString(7, s.getEmail());
            ps.setString(8, s.getMaLop());
            return ps.executeUpdate();
        }
    }

    public int update(SinhVien s) throws SQLException {
        String sql = "UPDATE SINHVIEN SET HoTen=?, NgaySinh=?, GioiTinh=?, DiaChi=?, SoDienThoai=?, Email=?, MaLop=? WHERE MaSV=?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getHoTen());
            ps.setDate(2, s.getNgaySinh());
            ps.setString(3, s.getGioiTinh());
            ps.setString(4, s.getDiaChi());
            ps.setString(5, s.getSoDienThoai());
            ps.setString(6, s.getEmail());
            ps.setString(7, s.getMaLop());
            ps.setString(8, s.getMaSV());
            return ps.executeUpdate();
        }
    }

    public int delete(String maSV) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM SINHVIEN WHERE MaSV = ?")) {
            ps.setString(1, maSV);
            return ps.executeUpdate();
        }
    }
}
