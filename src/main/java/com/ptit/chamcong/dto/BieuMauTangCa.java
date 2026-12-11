package com.ptit.chamcong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/** DTO form đăng ký tăng ca (trang {@code overtime-form.html}). */
public class BieuMauTangCa {
    @NotNull(message = "Hãy chọn ngày tăng ca")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayLam;
    @NotNull(message = "Hãy nhập giờ bắt đầu")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioBatDau;
    @NotNull(message = "Hãy nhập giờ kết thúc")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime gioKetThuc;
    @NotBlank(message = "Hãy nhập lý do")
    @Size(max = 500)
    private String lyDo;

    // ----- Getter / Setter -----
    public LocalDate getNgayLam() { return ngayLam; }
    public void setNgayLam(LocalDate ngayLam) { this.ngayLam = ngayLam; }
    public LocalTime getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(LocalTime gioBatDau) { this.gioBatDau = gioBatDau; }
    public LocalTime getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(LocalTime gioKetThuc) { this.gioKetThuc = gioKetThuc; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
}
