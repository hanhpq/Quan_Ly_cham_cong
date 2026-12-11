package com.ptit.chamcong.model;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.LocalTime;

/**
 * Thực thể <b>Ca làm việc</b> (bảng {@code ca_lam_viec}).
 * <p>Mỗi ca có giờ vào, giờ ra và khoảng nghỉ trưa (tuỳ chọn). Nhân viên được gán một ca;
 * lớp {@link com.ptit.chamcong.util.TinhCong} dùng ca để tính đi trễ, về sớm và số phút làm việc.
 */
@Entity
@Table(name = "ca_lam_viec")
public class CaLamViec {

    /** Khoá chính, tự tăng (IDENTITY). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên ca, duy nhất (vd "Hành chính"). */
    @Column(nullable = false, unique = true, length = 100)
    private String ten;

    /** Giờ vào ca. */
    @Column(nullable = false)
    private LocalTime gioBatDau;

    /** Giờ ra ca. */
    @Column(nullable = false)
    private LocalTime gioKetThuc;

    /** Giờ bắt đầu nghỉ trưa; {@code null} nếu ca không nghỉ trưa. */
    @Column
    private LocalTime gioNghiTrua;

    /** Giờ kết thúc nghỉ trưa; {@code null} nếu ca không nghỉ trưa. */
    @Column
    private LocalTime gioHetNghiTrua;

    /** Constructor rỗng bắt buộc cho JPA. */
    public CaLamViec() { }

    /**
     * Tạo ca làm việc đầy đủ thông tin (dùng trong kiểm thử và dữ liệu mẫu).
     *
     * @param ten            tên ca
     * @param gioBatDau      giờ vào
     * @param gioKetThuc     giờ ra
     * @param gioNghiTrua    bắt đầu nghỉ trưa (có thể null)
     * @param gioHetNghiTrua kết thúc nghỉ trưa (có thể null)
     */
    public CaLamViec(String ten, LocalTime gioBatDau, LocalTime gioKetThuc, LocalTime gioNghiTrua, LocalTime gioHetNghiTrua) {
        this.ten = ten;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
        this.gioNghiTrua = gioNghiTrua;
        this.gioHetNghiTrua = gioHetNghiTrua;
    }

    /**
     * Số phút nghỉ trưa của ca.
     *
     * @return số phút nghỉ trưa, 0 nếu ca không khai báo nghỉ trưa
     */
    public int getSoPhutNghiTrua() {
        if (gioNghiTrua == null || gioHetNghiTrua == null) return 0;
        return (int) Duration.between(gioNghiTrua, gioHetNghiTrua).toMinutes();
    }

    /**
     * Số phút làm việc chuẩn của ca = (giờ ra - giờ vào) - nghỉ trưa.
     *
     * @return số phút làm việc chuẩn
     */
    public int getSoPhutChuan() {
        return (int) Duration.between(gioBatDau, gioKetThuc).toMinutes() - getSoPhutNghiTrua();
    }

    /**
     * Chuỗi hiển thị trên giao diện, ví dụ "Hành chính (08:00 - 17:00)".
     *
     * @return tên ca kèm khung giờ
     */
    public String getTenHienThi() {
        return ten + " (" + gioBatDau + " - " + gioKetThuc + ")";
    }

    // ----- Getter / Setter (đóng gói thuộc tính private) -----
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
