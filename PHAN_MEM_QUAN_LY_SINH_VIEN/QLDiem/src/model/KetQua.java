package model;

public class KetQua {
    private String maSV, maMon, hocKy;
    private double diemCC, diemGK, diemThi;
    public KetQua(String maSV, String maMon, String hocKy, double diemCC, double diemGK, double diemThi) {
        this.maSV = maSV; this.maMon = maMon; this.hocKy = hocKy;
        this.diemCC = diemCC; this.diemGK = diemGK; this.diemThi = diemThi;
    }
    public String getMaSV() { return maSV; }
    public String getMaMon() { return maMon; }
    public String getHocKy() { return hocKy; }
    public double getDiemCC() { return diemCC; }
    public double getDiemGK() { return diemGK; }
    public double getDiemThi() { return diemThi; }
}
