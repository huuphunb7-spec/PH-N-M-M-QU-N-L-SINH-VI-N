package model;

import java.sql.Date;

public class SinhVien {
    private String maSV, hoTen, gioiTinh, diaChi, soDienThoai, email, maLop;
    private Date ngaySinh;

    public SinhVien() {}
    public SinhVien(String maSV, String hoTen, Date ngaySinh, String gioiTinh, String diaChi,
                    String soDienThoai, String email, String maLop) {
        this.maSV = maSV; this.hoTen = hoTen; this.ngaySinh = ngaySinh; this.gioiTinh = gioiTinh;
        this.diaChi = diaChi; this.soDienThoai = soDienThoai; this.email = email; this.maLop = maLop;
    }
    public String getMaSV() { return maSV; }
    public String getHoTen() { return hoTen; }
    public Date getNgaySinh() { return ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public String getDiaChi() { return diaChi; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getEmail() { return email; }
    public String getMaLop() { return maLop; }
    @Override public String toString() { return maSV + " - " + hoTen; }
}
