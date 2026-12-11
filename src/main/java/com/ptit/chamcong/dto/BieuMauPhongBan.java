package com.ptit.chamcong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** DTO form thêm / sửa phòng ban và chọn trưởng phòng (trang {@code admin-departments.html}). */
public class BieuMauPhongBan {
    /** Id phòng ban khi sửa; null khi thêm mới. */
    private Long id;
    @NotBlank(message = "Tên phòng ban không được để trống")
    @Size(max = 100)
    private String ten;
    @Size(max = 255)
    private String moTa;
    /** Id tài khoản Quản lý được chọn làm trưởng phòng (có thể null). */
    private Long maQuanLy;

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public Long getMaQuanLy() { return maQuanLy; }
    public void setMaQuanLy(Long maQuanLy) { this.maQuanLy = maQuanLy; }
}
