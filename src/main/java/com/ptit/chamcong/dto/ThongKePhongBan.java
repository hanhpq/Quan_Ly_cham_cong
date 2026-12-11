package com.ptit.chamcong.dto;

/** DTO thống kê của một phòng ban trong tháng (một cột trên biểu đồ thống kê). */
public class ThongKePhongBan {
    private String ten;
    private int dsNhanVien;
    private int soNgayDiLam;
    private int soLanTre;
    private int soNgayVang;
    private int soNgayNghi;
    private double soGioTangCa;

    /** @return tỉ lệ đi trễ (%) của phòng ban */
    public double getTiLeTre() {
        return soNgayDiLam == 0 ? 0 : Math.round(soLanTre * 1000.0 / soNgayDiLam) / 10.0;
    }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public int getDsNhanVien() { return dsNhanVien; }
    public void setDsNhanVien(int dsNhanVien) { this.dsNhanVien = dsNhanVien; }
    public int getSoNgayDiLam() { return soNgayDiLam; }
    public void setSoNgayDiLam(int soNgayDiLam) { this.soNgayDiLam = soNgayDiLam; }
    public int getSoLanTre() { return soLanTre; }
    public void setSoLanTre(int soLanTre) { this.soLanTre = soLanTre; }
    public int getSoNgayVang() { return soNgayVang; }
    public void setSoNgayVang(int soNgayVang) { this.soNgayVang = soNgayVang; }
    public int getSoNgayNghi() { return soNgayNghi; }
    public void setSoNgayNghi(int soNgayNghi) { this.soNgayNghi = soNgayNghi; }
    public double getSoGioTangCa() { return soGioTangCa; }
    public void setSoGioTangCa(double soGioTangCa) { this.soGioTangCa = soGioTangCa; }
}
