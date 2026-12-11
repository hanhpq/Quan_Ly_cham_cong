package com.ptit.chamcong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalTime;

/**
 * DTO form thêm / sửa ca làm việc (trang {@code admin-shifts.html}).
 * Ràng buộc Bean Validation: tên không rỗng, giờ vào và giờ ra bắt buộc; định dạng giờ HH:mm.
 */
public class BieuMauCaLamViec {
    /** Id ca khi sửa; null khi thêm mới. */
    private Long id;
    @NotBlank(message = "Tên ca không được để trống")
    @Size(max = 100)
    private String ten;
    @NotNull(message = "Hãy nhập giờ vào")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioBatDau;
    @NotNull(message = "Hãy nhập giờ ra")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioKetThuc;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioNghiTrua;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioHetNghiTrua;

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public LocalTime getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(LocalTime gioBatDau) { this.gioBatDau = gioBatDau; }
    public LocalTime getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(LocalTime gioKetThuc) { this.gioKetThuc = gioKetThuc; }
    public LocalTime getGioNghiTrua() { return gioNghiTrua; }
    public void setGioNghiTrua(LocalTime gioNghiTrua) { this.gioNghiTrua = gioNghiTrua; }
    public LocalTime getGioHetNghiTrua() { return gioHetNghiTrua; }
    public void setGioHetNghiTrua(LocalTime gioHetNghiTrua) { this.gioHetNghiTrua = gioHetNghiTrua; }
}
