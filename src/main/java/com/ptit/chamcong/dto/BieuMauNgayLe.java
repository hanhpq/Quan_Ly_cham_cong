package com.ptit.chamcong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** DTO form thêm ngày lễ (trang {@code admin-holidays.html}). */
public class BieuMauNgayLe {
    @NotNull(message = "Hãy chọn ngày")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngay;
    @NotBlank(message = "Hãy nhập tên ngày lễ")
    @Size(max = 100)
    private String ten;

    // ----- Getter / Setter -----
    public LocalDate getNgay() { return ngay; }
    public void setNgay(LocalDate ngay) { this.ngay = ngay; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
}
