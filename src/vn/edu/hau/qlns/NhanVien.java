package vn.edu.hau.qlns;

public class NhanVien {
    private String maNV;
    private String hoTen;
    private String maPB;
    private double luongCoBan;

    public NhanVien(String maNV, String hoTen, String maPB, double luongCoBan) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.maPB = maPB;
        this.luongCoBan = luongCoBan;
    }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getMaPB() { return maPB; }
    public void setMaPB(String maPB) { this.maPB = maPB; }

    public double getLuongCoBan() { return luongCoBan; }
    public void setLuongCoBan(double luongCoBan) { this.luongCoBan = luongCoBan; }
}