package com.ptit.chamcong.dto;

import com.ptit.chamcong.model.LoaiNghi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * DTO form gửi đơn xin nghỉ (trang {@code leave-form.html}).
 * Bắt buộc: loại nghỉ, ngày bắt đầu, ngày kết thúc, lý do (tối đa 500 ký tự).
 */
public class BieuMauDonNghi {
    @NotNull(message = "Hãy chọn loại nghỉ")
    private LoaiNghi loaiNghi = LoaiNghi.PHEP_NAM;
    @NotNull(message = "Hãy chọn ngày bắt đầu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayBatDau;
    @NotNull(message = "Hãy chọn ngày kết thúc")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayKetThuc;
    @NotBlank(message = "Hãy nhập lý do")
    @Size(max = 500)
    private String lyDo;

    // ----- Getter / Setter -----
    public LoaiNghi getLoaiNghi() { return loaiNghi; }
    public void setLoaiNghi(LoaiNghi loaiNghi) { this.loaiNghi = loaiNghi; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
}
