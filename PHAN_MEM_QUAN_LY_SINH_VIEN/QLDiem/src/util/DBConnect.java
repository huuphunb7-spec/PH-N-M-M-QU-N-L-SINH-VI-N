package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class DBConnect {
    public static final String FILE_CAU_HINH = "ketnoi.properties";
    public static final String KET_QUA_HOP_LE = "Cấu trúc CSDL hợp lệ.";

    private static final Map<String, String[]> CAU_TRUC = new LinkedHashMap<>();
    static {
        CAU_TRUC.put("KHOA", new String[]{"MaKhoa", "TenKhoa"});
        CAU_TRUC.put("LOP", new String[]{"MaLop", "TenLop", "KhoaHoc", "MaKhoa"});
        CAU_TRUC.put("SINHVIEN", new String[]{"MaSV", "HoTen", "NgaySinh", "GioiTinh", "DiaChi", "SoDienThoai", "Email", "MaLop"});
        CAU_TRUC.put("MONHOC", new String[]{"MaMon", "TenMon", "SoTinChi"});
        CAU_TRUC.put("KETQUA", new String[]{"MaSV", "MaMon", "HocKy", "DiemCC", "DiemGK", "DiemThi", "DiemTB"});
        CAU_TRUC.put("TAIKHOAN", new String[]{"TenDangNhap", "MatKhau", "HoTen", "VaiTro", "TrangThai"});
    }

    private static Properties cauHinh() {
        Properties p = new Properties();
        p.setProperty("server", "localhost");
        p.setProperty("port", "1433");
        p.setProperty("instance", "");
        p.setProperty("database", "QLDiem");
        p.setProperty("user", "sa");
        p.setProperty("password", "123456");
        try (InputStream in = new FileInputStream(FILE_CAU_HINH);
             InputStreamReader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException ignored) {
        }
        for (String k : p.stringPropertyNames()) p.setProperty(k, p.getProperty(k).trim());
        return p;
    }

    private static String url(Properties p) {
        StringBuilder sb = new StringBuilder("jdbc:sqlserver://").append(p.getProperty("server"));
        if (!p.getProperty("instance").isEmpty()) {
            sb.append(";instanceName=").append(p.getProperty("instance"));
        } else if (!p.getProperty("port").isEmpty()) {
            sb.append(":").append(p.getProperty("port"));
        }
        sb.append(";databaseName=").append(p.getProperty("database"));
        sb.append(";encrypt=false;trustServerCertificate=true");
        return sb.toString();
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Chưa thêm thư viện mssql-jdbc vào project (thư mục lib).", e);
        }
        Properties p = cauHinh();
        return DriverManager.getConnection(url(p), p.getProperty("user"), p.getProperty("password"));
    }

    public static boolean hopLe(String ketQuaChanDoan) {
        return ketQuaChanDoan.contains(KET_QUA_HOP_LE);
    }

    public static String chanDoan() {
        Properties p = cauHinh();
        StringBuilder sb = new StringBuilder();
        sb.append("Cấu hình đang dùng (file ").append(FILE_CAU_HINH).append("):\n")
          .append(url(p)).append("\nTài khoản SQL: ").append(p.getProperty("user")).append("\n\n");
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT @@SERVERNAME, DB_NAME()")) {
                rs.next();
                sb.append("Đã kết nối máy chủ: ").append(rs.getString(1))
                  .append("\nCSDL đang dùng: ").append(rs.getString(2)).append("\n\n");
            }
            Map<String, Set<String>> co = new HashMap<>();
            try (ResultSet rs = st.executeQuery(
                    "SELECT UPPER(TABLE_NAME), UPPER(COLUMN_NAME) FROM INFORMATION_SCHEMA.COLUMNS")) {
                while (rs.next()) {
                    Set<String> cot = co.get(rs.getString(1));
                    if (cot == null) { cot = new HashSet<>(); co.put(rs.getString(1), cot); }
                    cot.add(rs.getString(2));
                }
            }
            List<String> thieu = new ArrayList<>();
            for (Map.Entry<String, String[]> e : CAU_TRUC.entrySet()) {
                Set<String> cot = co.get(e.getKey());
                if (cot == null) { thieu.add("bảng " + e.getKey()); continue; }
                for (String c2 : e.getValue())
                    if (!cot.contains(c2.toUpperCase())) thieu.add("cột " + e.getKey() + "." + c2);
            }
            if (thieu.isEmpty()) {
                sb.append(KET_QUA_HOP_LE);
            } else {
                sb.append("CSDL này CHƯA ĐÚNG cấu trúc của phần mềm. Còn thiếu: ")
                  .append(String.join(", ", thieu))
                  .append(".\nHãy chạy file database/QLDiem.sql trong SQL Server Management Studio, "
                        + "rồi kiểm tra lại đúng máy chủ và đúng tên CSDL ở trên.");
            }
        } catch (SQLException ex) {
            sb.append("KHÔNG kết nối được: ").append(ex.getMessage())
              .append("\n\nGợi ý: (1) đã chạy database/QLDiem.sql chưa; (2) mở file ").append(FILE_CAU_HINH)
              .append(" kiểm tra server, database, user, password; (3) nếu dùng SQL Server Express "
                    + "(tên máy\\SQLEXPRESS) thì đặt instance=SQLEXPRESS và để trống port, "
                    + "bật dịch vụ SQL Server Browser; (4) bật TCP/IP trong SQL Server Configuration Manager.");
        }
        return sb.toString();
    }
}
