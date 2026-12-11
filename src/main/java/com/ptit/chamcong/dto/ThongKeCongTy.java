package com.ptit.chamcong.dto;

import java.time.YearMonth;
import java.util.List;

/**
 * DTO thống kê toàn công ty trong một tháng, gồm danh sách thống kê theo phòng ban (trang {@code admin-statistics.html}).
 */
public class ThongKeCongTy {
    private YearMonth thang;
    private int dsNhanVien;
    private int soNgayDiLam;
    private int soLanTre;
    private int soNgayVang;
    private int soNgayNghi;
    private double soGioTangCa;
    private List<ThongKePhongBan> dsPhongBan;

    /** @return tỉ lệ đi trễ (%) = số lần trễ / số ngày đi làm, làm tròn 1 chữ số */
    public double getTiLeTre() {
        return soNgayDiLam == 0 ? 0 : Math.round(soLanTre * 1000.0 / soNgayDiLam) / 10.0;
    }

    // ----- Getter / Setter -----
    public YearMonth getThang() { return thang; }
    public void setThang(YearMonth thang) { this.thang = thang; }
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
    public List<ThongKePhongBan> getDsPhongBan() { return dsPhongBan; }
    public void setDsPhongBan(List<ThongKePhongBan> dsPhongBan) { this.dsPhongBan = dsPhongBan; }
}
