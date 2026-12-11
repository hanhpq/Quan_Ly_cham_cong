package com.ptit.chamcong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO form Quản lý điều chỉnh / bổ sung công (trang {@code manager-adjust.html}).
 * Bắt buộc: nhân viên, ngày, giờ vào, lý do; giờ ra có thể để trống.
 */
public class BieuMauDieuChinh {
    @NotNull(message = "Hãy chọn nhân viên")
    private Long maNguoiDung;
    @NotNull(message = "Hãy chọn ngày")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayLam;
    @NotNull(message = "Hãy nhập giờ vào")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime chamVao;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime chamRa;
    @NotBlank(message = "Hãy nhập lý do điều chỉnh")
    @Size(max = 255)
    private String ghiChu;

    // ----- Getter / Setter -----
    public Long getMaNguoiDung() { return maNguoiDung; }
    public void setMaNguoiDung(Long maNguoiDung) { this.maNguoiDung = maNguoiDung; }
    public LocalDate getNgayLam() { return ngayLam; }
    public void setNgayLam(LocalDate ngayLam) { this.ngayLam = ngayLam; }
    public LocalTime getChamVao() { return chamVao; }
    public void setChamVao(LocalTime chamVao) { this.chamVao = chamVao; }
    public LocalTime getChamRa() { return chamRa; }
    public void setChamRa(LocalTime chamRa) { this.chamRa = chamRa; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
