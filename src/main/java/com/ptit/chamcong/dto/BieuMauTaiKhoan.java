package com.ptit.chamcong.dto;

import com.ptit.chamcong.model.VaiTro;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * DTO form thêm / sửa tài khoản của Quản trị viên (trang {@code admin-user-form.html}).
 * <p>Mật khẩu: bắt buộc khi tạo mới; khi sửa để trống nghĩa là giữ mật khẩu cũ.
 * Phòng ban và ca làm việc chỉ áp dụng cho tài khoản Nhân viên.
 */
public class BieuMauTaiKhoan {
    /** Id tài khoản khi sửa; null khi tạo mới. */
    private Long id;
    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 3, max = 50, message = "Tên đăng nhập từ 3 đến 50 ký tự")
    private String tenDangNhap;
    /** Mật khẩu gốc người dùng nhập (sẽ được băm BCrypt ở service). */
    private String matKhau;
    @NotBlank(message = "Họ tên không được để trống")
    @Size(max = 100)
    private String hoTen;
    @Email(message = "Email không hợp lệ")
    private String email;
    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String soDienThoai;
    @NotNull(message = "Hãy chọn loại tài khoản")
    private VaiTro vaiTro;
    /** Id phòng ban (chỉ Nhân viên). */
    private Long maPhongBan;
    /** Id ca làm việc (bắt buộc với Nhân viên). */
    private Long maCa;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayVaoLam;
    private boolean hoatDong = true;

    // ----- Getter / Setter -----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public VaiTro getVaiTro() { return vaiTro; }
    public void setVaiTro(VaiTro vaiTro) { this.vaiTro = vaiTro; }
    public Long getMaPhongBan() { return maPhongBan; }
    public void setMaPhongBan(Long maPhongBan) { this.maPhongBan = maPhongBan; }
    public Long getMaCa() { return maCa; }
    public void setMaCa(Long maCa) { this.maCa = maCa; }
    public LocalDate getNgayVaoLam() { return ngayVaoLam; }
    public void setNgayVaoLam(LocalDate ngayVaoLam) { this.ngayVaoLam = ngayVaoLam; }
    public boolean isHoatDong() { return hoatDong; }
    public void setHoatDong(boolean hoatDong) { this.hoatDong = hoatDong; }
}
