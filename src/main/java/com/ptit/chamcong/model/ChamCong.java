package com.ptit.chamcong.model;

import com.ptit.chamcong.util.KetQuaTinhCong;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Thực thể <b>Chấm công</b> (bảng {@code cham_cong}): mỗi nhân viên tối đa một dòng mỗi ngày
 * (ràng buộc duy nhất {@code nguoi_dung_id + ngay_lam}).
 * <p>Lưu giờ check-in, check-out và kết quả tính công (trạng thái, phút trễ, phút về sớm, phút làm việc).
 */
@Entity
@Table(name = "cham_cong",
        uniqueConstraints = @UniqueConstraint(columnNames = {"nguoi_dung_id", "ngay_lam"}))
public class ChamCong {

    /** Khoá chính, tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nhân viên chấm công (khoá ngoại {@code nguoi_dung_id}). */
    @ManyToOne(optional = false)
    @JoinColumn
    private NguoiDung nguoiDung;

    /** Ngày làm việc. */
    @Column(nullable = false)
    private LocalDate ngayLam;

    /** Giờ check-in. */
    @Column
    private LocalTime chamVao;

    /** Giờ check-out; {@code null} khi chưa check-out. */
    @Column
    private LocalTime chamRa;

    /** Trạng thái: đúng giờ, đi trễ, về sớm, trễ và về sớm (lưu dạng chuỗi). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrangThaiChamCong trangThai = TrangThaiChamCong.DUNG_GIO;

    /** Số phút đi trễ (tính từ giờ vào của ca). */
    @Column(nullable = false)
    private int soPhutTre;

    /** Số phút về sớm so với giờ ra của ca. */
    @Column(nullable = false)
    private int soPhutVeSom;

    /** Số phút làm việc trong ca, đã trừ nghỉ trưa. */
    @Column(nullable = false)
    private int soPhutLam;

    /** Đánh dấu bản ghi do Quản lý điều chỉnh / bổ sung. */
    @Column(nullable = false)
    private boolean daDieuChinh;

    /** Ghi chú (vd lý do điều chỉnh). */
    @Column(length = 255)
    private String ghiChu;

    /** Constructor rỗng bắt buộc cho JPA. */
    public ChamCong() { }

    /**
     * Tạo bản ghi chấm công mới cho một người trong một ngày.
     *
     * @param nguoiDung nhân viên
     * @param ngayLam   ngày chấm công
     */
    public ChamCong(NguoiDung nguoiDung, LocalDate ngayLam) {
        this.nguoiDung = nguoiDung;
        this.ngayLam = ngayLam;
    }

    /**
     * Sao chép kết quả tính công (từ {@link com.ptit.chamcong.util.TinhCong}) vào bản ghi.
     *
     * @param r kết quả tính công
     */
    public void apDungKetQua(KetQuaTinhCong r) {
        this.trangThai = r.getTrangThai();
        this.soPhutTre = r.getSoPhutTre();
        this.soPhutVeSom = r.getSoPhutVeSom();
        this.soPhutLam = r.getSoPhutLam();
    }

    /**
     * Thời gian làm việc dạng "8h00" để hiển thị.
     *
     * @return chuỗi giờ-phút
     */
    public String getThoiGianLam() {
        return (soPhutLam / 60) + "h" + String.format("%02d", soPhutLam % 60);
    }

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public LocalDate getNgayLam() { return ngayLam; }
    public void setNgayLam(LocalDate ngayLam) { this.ngayLam = ngayLam; }
    public LocalTime getChamVao() { return chamVao; }
    public void setChamVao(LocalTime chamVao) { this.chamVao = chamVao; }
    public LocalTime getChamRa() { return chamRa; }
    public void setChamRa(LocalTime chamRa) { this.chamRa = chamRa; }
    public TrangThaiChamCong getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiChamCong trangThai) { this.trangThai = trangThai; }
    public int getSoPhutTre() { return soPhutTre; }
    public void setSoPhutTre(int soPhutTre) { this.soPhutTre = soPhutTre; }
    public int getSoPhutVeSom() { return soPhutVeSom; }
    public void setSoPhutVeSom(int soPhutVeSom) { this.soPhutVeSom = soPhutVeSom; }
    public int getSoPhutLam() { return soPhutLam; }
    public void setSoPhutLam(int soPhutLam) { this.soPhutLam = soPhutLam; }
    public boolean isDaDieuChinh() { return daDieuChinh; }
    public void setDaDieuChinh(boolean daDieuChinh) { this.daDieuChinh = daDieuChinh; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
