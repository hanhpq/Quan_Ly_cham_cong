package com.ptit.chamcong.dto;

/**
 * DTO form đổi mật khẩu (trang {@code profile.html}).
 * Các điều kiện (đúng mật khẩu cũ, tối thiểu 6 ký tự, xác nhận khớp) kiểm tra ở {@code XuLyNguoiDung.doiMatKhau}.
 */
public class BieuMauMatKhau {
    private String matKhauHienTai;
    private String matKhauMoi;
    private String xacNhanMatKhau;

    // ----- Getter / Setter -----
    public String getMatKhauHienTai() { return matKhauHienTai; }
    public void setMatKhauHienTai(String matKhauHienTai) { this.matKhauHienTai = matKhauHienTai; }
    public String getMatKhauMoi() { return matKhauMoi; }
    public void setMatKhauMoi(String matKhauMoi) { this.matKhauMoi = matKhauMoi; }
    public String getXacNhanMatKhau() { return xacNhanMatKhau; }
    public void setXacNhanMatKhau(String xacNhanMatKhau) { this.xacNhanMatKhau = xacNhanMatKhau; }
}
