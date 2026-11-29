package dao;

import model.MonHoc;
import util.DBConnect;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MonHocDAO {

    public List<MonHoc> getAll() throws SQLException { return search(""); }

    public List<MonHoc> search(String keyword) throws SQLException {
        List<MonHoc> list = new ArrayList<>();
        String sql = "SELECT MaMon, TenMon, SoTinChi FROM MONHOC WHERE MaMon LIKE ? OR TenMon LIKE ? ORDER BY MaMon";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String kw = "%" + keyword.trim() + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new MonHoc(rs.getString(1), rs.getString(2), rs.getInt(3)));
            }
        }
        return list;
    }

    public boolean exists(String maMon) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM MONHOC WHERE MaMon = ?")) {
            ps.setString(1, maMon);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public int insert(MonHoc m) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO MONHOC(MaMon,TenMon,SoTinChi) VALUES(?,?,?)")) {
            ps.setString(1, m.getMaMon());
            ps.setString(2, m.getTenMon());
            ps.setInt(3, m.getSoTinChi());
            return ps.executeUpdate();
        }
    }

    public int update(MonHoc m) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE MONHOC SET TenMon=?, SoTinChi=? WHERE MaMon=?")) {
            ps.setString(1, m.getTenMon());
            ps.setInt(2, m.getSoTinChi());
            ps.setString(3, m.getMaMon());
            return ps.executeUpdate();
        }
    }

    public int delete(String maMon) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM MONHOC WHERE MaMon = ?")) {
            ps.setString(1, maMon);
            return ps.executeUpdate();
        }
    }
}
