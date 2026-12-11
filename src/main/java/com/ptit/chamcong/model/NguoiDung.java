package com.ptit.chamcong.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Lớp <b>trừu tượng</b> cha của mọi người dùng (bảng {@code nguoi_dung}).
 * <p>Không có người dùng "chung chung": luôn là {@link NhanVien}, {@link QuanLy} hoặc {@link QuanTriVien}.
 * Kế thừa SINGLE_TABLE, cột phân biệt {@code loai_nguoi_dung}.
 * <ul>
 *   <li><b>Đa hình</b>: {@link #getVaiTro()}, {@link #phaiChamCong()} do lớp con định nghĩa.</li>
 *   <li><b>Đóng gói</b>: thuộc tính private; setter tên đăng nhập, mật khẩu, họ tên, email có kiểm tra hợp lệ.</li>
 * </ul>
 */
@Entity
@Table(name = "nguoi_dung")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "loai_nguoi_dung", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class NguoiDung {

    /** Khoá chính, tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên đăng nhập, duy nhất. */
    @Column(nullable = false, unique = true, length = 50)
    private String tenDangNhap;

    /** Mật khẩu đã băm bằng BCrypt (không lưu mật khẩu gốc). */
    @Column(nullable = false, length = 100)
    private String matKhau;

    /** Họ tên đầy đủ. */
    @Column(nullable = false, length = 100)
    private String hoTen;

    /** Email (tuỳ chọn). */
    @Column(length = 100)
    private String email;

    /** Số điện thoại (tuỳ chọn). */
    @Column(length = 20)
    private String soDienThoai;

    /** false = tài khoản bị khoá, không đăng nhập được. */
    @Column(nullable = false)
    private boolean hoatDong = true;

    /** Ngày vào làm; các ngày trước đó không bị tính vắng. */
    @Column
    private LocalDate ngayVaoLam;

    /** Phòng ban (khoá ngoại {@code phong_ban_id}). */
    @ManyToOne
    @JoinColumn
    private PhongBan phongBan;

    /** Ca làm việc; chỉ Nhân viên có, Quản lý / Quản trị viên để null. */
    @ManyToOne
    @JoinColumn
    private CaLamViec caLamViec;

    // ---------- Hành vi trừu tượng: mỗi lớp con tự định nghĩa (ĐA HÌNH) ----------

    /**
     * Vai trò dùng cho phân quyền Spring Security (ROLE_NHAN_VIEN, ROLE_QUAN_LY, ROLE_QUAN_TRI).
     *
     * @return vai trò của lớp con
     */
    public abstract VaiTro getVaiTro();

    /**
     * Người dùng có phải chấm công, gửi đơn nghỉ, đăng ký tăng ca không (chỉ Nhân viên).
     *
     * @return true nếu phải chấm công
     */
    public abstract boolean phaiChamCong();

    /** @return true nếu là Quản trị viên */
    public boolean isQuanTri() { return getVaiTro() == VaiTro.QUAN_TRI; }

    /** @return true nếu là Quản lý (Trưởng phòng) */
    public boolean isQuanLy() { return getVaiTro() == VaiTro.QUAN_LY; }

    // ---------- ĐÓNG GÓI: setter có kiểm tra hợp lệ ----------

    /**
     * Đặt tên đăng nhập (tự cắt khoảng trắng hai đầu).
     *
     * @param tenDangNhap tên đăng nhập
     * @throws IllegalArgumentException nếu rỗng
     */
    public void setTenDangNhap(String tenDangNhap) {
        if (tenDangNhap == null || tenDangNhap.isBlank()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống");
        }
        this.tenDangNhap = tenDangNhap.trim();
    }

    /**
     * Đặt mật khẩu (đã được băm ở tầng service trước khi gọi).
     *
     * @param matKhau mật khẩu đã băm
     * @throws IllegalArgumentException nếu rỗng
     */
    public void setMatKhau(String matKhau) {
        if (matKhau == null || matKhau.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống");
        }
        this.matKhau = matKhau;
    }

    /**
     * Đặt họ tên.
     *
     * @param hoTen họ tên
     * @throws IllegalArgumentException nếu rỗng
     */
    public void setHoTen(String hoTen) {
        if (hoTen == null || hoTen.isBlank()) {
            throw new IllegalArgumentException("Họ tên không được để trống");
        }
        this.hoTen = hoTen.trim();
    }

    /**
     * Đặt email; chuỗi rỗng được hiểu là không có email.
     *
     * @param email email
     * @throws IllegalArgumentException nếu không chứa ký tự '@'
     */
    public void setEmail(String email) {
        if (email == null || email.isBlank()) {
            this.email = null;
            return;
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        this.email = email.trim();
    }

    // ----- Getter / Setter còn lại -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public String getHoTen() { return hoTen; }
    public String getEmail() { return email; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public boolean isHoatDong() { return hoatDong; }
    public void setHoatDong(boolean hoatDong) { this.hoatDong = hoatDong; }
    public LocalDate getNgayVaoLam() { return ngayVaoLam; }
    public void setNgayVaoLam(LocalDate ngayVaoLam) { this.ngayVaoLam = ngayVaoLam; }
    public PhongBan getPhongBan() { return phongBan; }
    public void setPhongBan(PhongBan phongBan) { this.phongBan = phongBan; }
    public CaLamViec getCaLamViec() { return caLamViec; }
    public void setCaLamViec(CaLamViec caLamViec) { this.caLamViec = caLamViec; }
}
