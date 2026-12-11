package com.ptit.chamcong.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Thực thể trừu tượng <b>Đơn xin nghỉ</b> (bảng {@code don_nghi}).
 * <p><b>Kế thừa</b> theo chiến lược SINGLE_TABLE: ba lớp con {@link NghiPhepNam}, {@link NghiOm},
 * {@link NghiKhongLuong} dùng chung một bảng, phân biệt bằng cột {@code loai_nghi}.
 * <p><b>Đa hình</b>: mỗi lớp con tự định nghĩa {@link #isCoLuong()} và {@link #truPhepNam()}.
 * <p><b>Trừu tượng</b>: không tồn tại "đơn nghỉ chung chung" nên lớp được khai báo abstract.
 */
@Entity
@Table(name = "don_nghi")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "loai_nghi", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class DonNghi {

    /** Khoá chính, tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Người gửi đơn. */
    @ManyToOne(optional = false)
    @JoinColumn
    private NguoiDung nguoiDung;

    /** Ngày bắt đầu nghỉ. */
    @Column(nullable = false)
    private LocalDate ngayBatDau;

    /** Ngày kết thúc nghỉ (bao gồm). */
    @Column(nullable = false)
    private LocalDate ngayKetThuc;

    /** Số ngày làm việc thực tế trong khoảng nghỉ (đã loại thứ 7, chủ nhật, ngày lễ). */
    @Column(nullable = false)
    private int soNgay;

    /** Lý do xin nghỉ. */
    @Column(nullable = false, length = 500)
    private String lyDo;

    /** Trạng thái đơn, mặc định chờ duyệt. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiDon trangThai = TrangThaiDon.CHO_DUYET;

    /** Người duyệt (trưởng phòng); null khi chưa duyệt. */
    @ManyToOne
    @JoinColumn
    private NguoiDung nguoiDuyet;

    /** Ghi chú / lý do từ chối của người duyệt. */
    @Column(length = 500)
    private String ghiChuDuyet;

    /** Thời điểm tạo đơn. */
    @Column(nullable = false)
    private LocalDateTime ngayTao;

    /** Thời điểm duyệt / từ chối. */
    @Column
    private LocalDateTime ngayDuyet;

    /** Callback JPA trước khi INSERT: tự gán thời điểm tạo đơn. */
    @PrePersist
    void khiTao() {
        if (ngayTao == null) ngayTao = LocalDateTime.now();
    }

    /**
     * Loại đơn nghỉ tương ứng với lớp con.
     *
     * @return loại nghỉ
     */
    public abstract LoaiNghi getLoaiNghi();

    /**
     * Ngày nghỉ của loại đơn này có được tính lương không (đa hình).
     *
     * @return true nếu có lương
     */
    public abstract boolean isCoLuong();

    /**
     * Loại đơn này có trừ vào quỹ phép năm không (đa hình).
     *
     * @return true nếu trừ phép năm
     */
    public abstract boolean truPhepNam();

    /**
     * Kiểm tra một ngày có nằm trong khoảng nghỉ [ngayBatDau, ngayKetThuc] không.
     *
     * @param ngay ngày cần kiểm tra
     * @return true nếu ngày thuộc khoảng nghỉ
     */
    public boolean baoGom(LocalDate ngay) {
        return !ngay.isBefore(ngayBatDau) && !ngay.isAfter(ngayKetThuc);
    }

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }
    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }
    public int getSoNgay() { return soNgay; }
    public void setSoNgay(int soNgay) { this.soNgay = soNgay; }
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
