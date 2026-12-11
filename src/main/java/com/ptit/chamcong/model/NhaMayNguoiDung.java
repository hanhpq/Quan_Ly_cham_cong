package com.ptit.chamcong.model;

/**
 * Mẫu <b>Factory</b>: tạo đúng lớp con của {@link NguoiDung} theo vai trò
 * Quản trị viên chọn khi tạo tài khoản.
 */
public final class NhaMayNguoiDung {

    /** Lớp tiện ích, không cho tạo đối tượng. */
    private NhaMayNguoiDung() { }

    /**
     * Tạo người dùng rỗng đúng loại.
     *
     * @param vaiTro vai trò
     * @return NhanVien / QuanLy / QuanTriVien
     * @throws IllegalArgumentException nếu vai trò không hợp lệ (null)
     */
    public static NguoiDung tao(VaiTro vaiTro) {
        if (vaiTro == VaiTro.NHAN_VIEN) {
            return new NhanVien();
        } else if (vaiTro == VaiTro.QUAN_LY) {
            return new QuanLy();
        } else if (vaiTro == VaiTro.QUAN_TRI) {
            return new QuanTriVien();
        } else {
            throw new IllegalArgumentException("Vai trò không hợp lệ: " + vaiTro);
        }
    }
}
