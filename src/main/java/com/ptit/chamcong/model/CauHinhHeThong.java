package com.ptit.chamcong.model;

import jakarta.persistence.*;

/**
 * Thực thể <b>Cấu hình quy định</b> (bảng {@code cau_hinh_he_thong}), luôn chỉ có một dòng {@code id = 1}.
 * <p>Quản trị viên thay đổi qua trang {@code /admin/config}. Thể hiện tính <b>đóng gói</b>:
 * các setter kiểm tra miền giá trị và ném {@link IllegalArgumentException} khi dữ liệu sai.
 */
@Entity
@Table(name = "cau_hinh_he_thong")
public class CauHinhHeThong {

    /** Khoá chính cố định = 1 (bảng chỉ có một dòng). */
    @Id
    private Long id = 1L;

    /** Số phút đi trễ được bỏ qua (mặc định 15). */
    @Column(nullable = false)
    private int soPhutTreChoPhep = 15;

    /** Hệ số tăng ca: giờ quy đổi = số giờ tăng ca x hệ số (mặc định 1,5). */
    @Column(nullable = false)
    private double heSoTangCa = 1.5;

    /** Số ngày phép năm của mỗi nhân viên (mặc định 12). */
    @Column(nullable = false)
    private int soNgayPhepNam = 12;

    /**
     * Đặt số phút đi trễ cho phép.
     *
     * @param v giá trị từ 0 đến 120
     * @throws IllegalArgumentException nếu ngoài khoảng cho phép
     */
    public void setSoPhutTreChoPhep(int v) {
        if (v < 0 || v > 120) throw new IllegalArgumentException("Số phút đi trễ cho phép phải từ 0 đến 120");
        this.soPhutTreChoPhep = v;
    }

    /**
     * Đặt hệ số tăng ca.
     *
     * @param v giá trị từ 1,0 đến 10,0
     * @throws IllegalArgumentException nếu ngoài khoảng cho phép
     */
    public void setHeSoTangCa(double v) {
        if (v < 1.0 || v > 10.0) throw new IllegalArgumentException("Hệ số tăng ca phải từ 1.0 đến 10.0");
        this.heSoTangCa = v;
    }

    /**
     * Đặt số ngày phép năm.
     *
     * @param v giá trị từ 0 đến 60
     * @throws IllegalArgumentException nếu ngoài khoảng cho phép
     */
    public void setSoNgayPhepNam(int v) {
        if (v < 0 || v > 60) throw new IllegalArgumentException("Số ngày phép năm phải từ 0 đến 60");
        this.soNgayPhepNam = v;
    }

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getSoPhutTreChoPhep() { return soPhutTreChoPhep; }
    public double getHeSoTangCa() { return heSoTangCa; }
    public int getSoNgayPhepNam() { return soNgayPhepNam; }
}
