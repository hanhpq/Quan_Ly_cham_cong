package com.ptit.chamcong.dto;

import com.ptit.chamcong.model.NguoiDung;

import java.time.YearMonth;

/**
 * DTO bảng tổng hợp công tháng của một người: dùng cho trang lịch sử chấm công,
 * báo cáo phòng ban, báo cáo công ty và file Excel.
 * <p>Tổng công = số ngày đi làm + phép năm + nghỉ ốm.
 */
public class TongHopThang {
    private NguoiDung nguoiDung;
    private YearMonth thang;
    /** Số ngày công chuẩn (thứ 2 - thứ 6, không phải lễ). */
    private int soNgayCongChuan;
    private int soNgayDiLam;
    private int soLanTre;
    private int soLanVeSom;
    private int soPhutTre;
    private int soNgayVang;
    private int soNgayPhepNam;
    private int soNgayNghiOm;
    private int soNgayNghiKhongLuong;
    /** Tổng công = đi làm + phép năm + nghỉ ốm. */
    private double tongCong;
    private double soGioTangCa;
    /** Tổng giờ tăng ca quy đổi theo hệ số. */
    private double soGioTangCaQuyDoi;

    /** @return tỉ lệ đi trễ (%) = số lần trễ / số ngày đi làm */
    public double getTiLeTre() {
        return soNgayDiLam == 0 ? 0 : Math.round(soLanTre * 1000.0 / soNgayDiLam) / 10.0;
    }

    /** @return tổng số ngày nghỉ (phép năm + nghỉ ốm + không lương) */
    public int getSoNgayNghi() {
        return soNgayPhepNam + soNgayNghiOm + soNgayNghiKhongLuong;
    }

    // ----- Getter / Setter -----
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public YearMonth getThang() { return thang; }
    public void setThang(YearMonth thang) { this.thang = thang; }
    public int getSoNgayCongChuan() { return soNgayCongChuan; }
    public void setSoNgayCongChuan(int soNgayCongChuan) { this.soNgayCongChuan = soNgayCongChuan; }
    public int getSoNgayDiLam() { return soNgayDiLam; }
    public void setSoNgayDiLam(int soNgayDiLam) { this.soNgayDiLam = soNgayDiLam; }
    public int getSoLanTre() { return soLanTre; }
    public void setSoLanTre(int soLanTre) { this.soLanTre = soLanTre; }
    public int getSoLanVeSom() { return soLanVeSom; }
    public void setSoLanVeSom(int soLanVeSom) { this.soLanVeSom = soLanVeSom; }
    public int getSoPhutTre() { return soPhutTre; }
    public void setSoPhutTre(int soPhutTre) { this.soPhutTre = soPhutTre; }
    public int getSoNgayVang() { return soNgayVang; }
    public void setSoNgayVang(int soNgayVang) { this.soNgayVang = soNgayVang; }
    public int getSoNgayPhepNam() { return soNgayPhepNam; }
    public void setSoNgayPhepNam(int soNgayPhepNam) { this.soNgayPhepNam = soNgayPhepNam; }
    public int getSoNgayNghiOm() { return soNgayNghiOm; }
    public void setSoNgayNghiOm(int soNgayNghiOm) { this.soNgayNghiOm = soNgayNghiOm; }
    public int getSoNgayNghiKhongLuong() { return soNgayNghiKhongLuong; }
    public void setSoNgayNghiKhongLuong(int soNgayNghiKhongLuong) { this.soNgayNghiKhongLuong = soNgayNghiKhongLuong; }
    public double getTongCong() { return tongCong; }
    public void setTongCong(double tongCong) { this.tongCong = tongCong; }
    public double getSoGioTangCa() { return soGioTangCa; }
    public void setSoGioTangCa(double soGioTangCa) { this.soGioTangCa = soGioTangCa; }
    public double getSoGioTangCaQuyDoi() { return soGioTangCaQuyDoi; }
    public void setSoGioTangCaQuyDoi(double soGioTangCaQuyDoi) { this.soGioTangCaQuyDoi = soGioTangCaQuyDoi; }
}
