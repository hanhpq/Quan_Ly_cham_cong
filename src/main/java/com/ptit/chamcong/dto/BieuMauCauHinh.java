package com.ptit.chamcong.dto;

/**
 * DTO form cấu hình quy định (trang {@code admin-config.html}).
 * Miền giá trị được kiểm tra ở setter của {@code CauHinhHeThong}.
 */
public class BieuMauCauHinh {
    private int soPhutTreChoPhep;
    private double heSoTangCa;
    private int soNgayPhepNam;

    // ----- Getter / Setter -----
    public int getSoPhutTreChoPhep() { return soPhutTreChoPhep; }
    public void setSoPhutTreChoPhep(int soPhutTreChoPhep) { this.soPhutTreChoPhep = soPhutTreChoPhep; }
    public double getHeSoTangCa() { return heSoTangCa; }
    public void setHeSoTangCa(double heSoTangCa) { this.heSoTangCa = heSoTangCa; }
    public int getSoNgayPhepNam() { return soNgayPhepNam; }
    public void setSoNgayPhepNam(int soNgayPhepNam) { this.soNgayPhepNam = soNgayPhepNam; }
}
