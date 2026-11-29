package dao;

import model.TaiKhoan;
import util.DBConnect;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

public class TaiKhoanDAO {

    public static String bam(String matKhau) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(matKhau.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02X", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) throws SQLException {
        String sql = "SELECT TenDangNhap, HoTen, VaiTro FROM TAIKHOAN "
                + "WHERE TenDangNhap = ? AND MatKhau = ? AND TrangThai = 1";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, bam(matKhau));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new TaiKhoan(rs.getString(1), rs.getString(2), rs.getString(3));
            }
        }
        return null;
    }

    public boolean doiMatKhau(String tenDangNhap, String matKhauCu, String matKhauMoi) throws SQLException {
        String sql = "UPDATE TAIKHOAN SET MatKhau = ? WHERE TenDangNhap = ? AND MatKhau = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, bam(matKhauMoi));
            ps.setString(2, tenDangNhap);
            ps.setString(3, bam(matKhauCu));
            return ps.executeUpdate() > 0;
        }
    }
}
