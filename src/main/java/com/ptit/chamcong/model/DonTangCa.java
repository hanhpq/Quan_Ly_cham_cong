package com.ptit.chamcong.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Thực thể <b>Đơn đăng ký tăng ca</b> (bảng {@code don_tang_ca}).
 * <p>Hệ số tăng ca được chụp lại tại thời điểm đăng ký nên khi Quản trị viên đổi cấu hình,
 * các đơn cũ vẫn giữ hệ số cũ.
 */
@Entity
@Table(name = "don_tang_ca")
public class DonTangCa {

    /** Khoá chính, tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nhân viên đăng ký. */
    @ManyToOne(optional = false)
    @JoinColumn
    private NguoiDung nguoiDung;

    /** Ngày tăng ca. */
    @Column(nullable = false)
    private LocalDate ngayLam;

    /** Giờ bắt đầu tăng ca. */
    @Column(nullable = false)
    private LocalTime gioBatDau;

    /** Giờ kết thúc tăng ca. */
    @Column(nullable = false)
    private LocalTime gioKetThuc;

    /** Số giờ tăng ca thực tế (làm tròn 2 chữ số). */
    @Column(nullable = false)
    private double soGio;

    /** Hệ số tăng ca tại thời điểm đăng ký (lấy từ cấu hình quy định). */
    @Column(nullable = false)
    private double heSo;

    /** Lý do tăng ca. */
    @Column(nullable = false, length = 500)
    private String lyDo;

    /** Trạng thái đơn, mặc định chờ duyệt. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiDon trangThai = TrangThaiDon.CHO_DUYET;

    /** Người duyệt. */
    @ManyToOne
    @JoinColumn
    private NguoiDung nguoiDuyet;

    /** Ghi chú / lý do từ chối. */
    @Column(length = 500)
    private String ghiChuDuyet;

    /** Thời điểm tạo đơn. */
    @Column(nullable = false)
    private LocalDateTime ngayTao;

    /** Thời điểm duyệt. */
    @Column
    private LocalDateTime ngayDuyet;

    /** Callback JPA trước khi INSERT: tự gán thời điểm tạo đơn. */
    @PrePersist
    void khiTao() {
        if (ngayTao == null) ngayTao = LocalDateTime.now();
    }

    /**
     * Số giờ tăng ca quy đổi = số giờ thực tế x hệ số, làm tròn 2 chữ số.
     *
     * @return số giờ quy đổi
     */
    public double getGioQuyDoi() {
        return Math.round(soGio * heSo * 100.0) / 100.0;
    }

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public LocalDate getNgayLam() { return ngayLam; }
    public void setNgayLam(LocalDate ngayLam) { this.ngayLam = ngayLam; }
    public LocalTime getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(LocalTime gioBatDau) { this.gioBatDau = gioBatDau; }
    public LocalTime getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(LocalTime gioKetThuc) { this.gioKetThuc = gioKetThuc; }
    public double getSoGio() { return soGio; }
    public void setSoGio(double soGio) { this.soGio = soGio; }
    public double getHeSo() { return heSo; }
    public void setHeSo(double heSo) { this.heSo = heSo; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public TrangThaiDon getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiDon trangThai) { this.trangThai = trangThai; }
    public NguoiDung getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(NguoiDung nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }
    public String getGhiChuDuyet() { return ghiChuDuyet; }
    public void setGhiChuDuyet(String ghiChuDuyet) { this.ghiChuDuyet = ghiChuDuyet; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
    public LocalDateTime getNgayDuyet() { return ngayDuyet; }
    public void setNgayDuyet(LocalDateTime ngayDuyet) { this.ngayDuyet = ngayDuyet; }
}
