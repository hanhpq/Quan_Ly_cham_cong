package com.ptit.chamcong.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Thực thể <b>Ngày lễ</b> (bảng {@code ngay_le}). Ngày lễ không tính là ngày làm việc,
 * không chấm công và không bị tính vắng. Mỗi ngày chỉ khai báo một lần (cột {@code ngay} duy nhất).
 */
@Entity
@Table(name = "ngay_le")
public class NgayLe {

    /** Khoá chính, tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ngày lễ (duy nhất). */
    @Column(nullable = false, unique = true)
    private LocalDate ngay;

    /** Tên ngày lễ, vd "Quốc khánh". */
    @Column(nullable = false, length = 100)
    private String ten;

    /** Constructor rỗng bắt buộc cho JPA. */
    public NgayLe() { }

    /**
     * @param ngay ngày lễ
     * @param ten  tên ngày lễ
     */
    public NgayLe(LocalDate ngay, String ten) {
        this.ngay = ngay;
        this.ten = ten;
    }

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getNgay() { return ngay; }
    public void setNgay(LocalDate ngay) { this.ngay = ngay; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
}
