package model;

public class MonHoc {
    private String maMon, tenMon;
    private int soTinChi;
    public MonHoc(String maMon, String tenMon, int soTinChi) {
        this.maMon = maMon; this.tenMon = tenMon; this.soTinChi = soTinChi;
    }
    public String getMaMon() { return maMon; }
    public String getTenMon() { return tenMon; }
    public int getSoTinChi() { return soTinChi; }
    @Override public String toString() { return maMon + " - " + tenMon; }
}
