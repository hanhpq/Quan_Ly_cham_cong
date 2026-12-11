package com.ptit.chamcong.model;

import jakarta.persistence.*;

/**
 * Thực thể <b>Phòng ban</b> (bảng {@code phong_ban}). Mỗi phòng có thể có một trưởng phòng
 * (tài khoản Quản lý) là người duyệt đơn và điều chỉnh công cho nhân viên trong phòng.
 */
@Entity
@Table(name = "phong_ban")
public class PhongBan {

    /** Khoá chính, tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên phòng ban, duy nhất. */
    @Column(nullable = false, unique = true, length = 100)
    private String ten;

    /** Mô tả phòng ban. */
    @Column(length = 255)
    private String moTa;

    /** Trưởng phòng (có thể chưa có), nạp lười (LAZY). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private NguoiDung quanLy;

    /** Constructor rỗng bắt buộc cho JPA. */
    public PhongBan() { }

    /**
     * @param ten  tên phòng ban
     * @param moTa mô tả
     */
    public PhongBan(String ten, String moTa) {
        this.ten = ten;
        this.moTa = moTa;
    }

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public NguoiDung getQuanLy() { return quanLy; }
    public void setQuanLy(NguoiDung quanLy) { this.quanLy = quanLy; }
}
