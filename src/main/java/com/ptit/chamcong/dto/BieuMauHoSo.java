package com.ptit.chamcong.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** DTO form cập nhật thông tin cá nhân (trang {@code profile.html}). */
public class BieuMauHoSo {
    @NotBlank(message = "Họ tên không được để trống")
    @Size(max = 100)
    private String hoTen;
    @Email(message = "Email không hợp lệ")
    private String email;
    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String soDienThoai;

    // ----- Getter / Setter -----
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
}
