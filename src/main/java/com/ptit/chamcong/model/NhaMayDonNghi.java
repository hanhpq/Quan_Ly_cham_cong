package com.ptit.chamcong.model;

/**
 * Mẫu <b>Factory</b>: tạo đúng lớp con của {@link DonNghi} theo loại nghỉ người dùng chọn,
 * giúp tầng service không phải biết tên lớp con cụ thể.
 */
public final class NhaMayDonNghi {

    /** Lớp tiện ích, không cho tạo đối tượng. */
    private NhaMayDonNghi() { }

    /**
     * Tạo đơn nghỉ rỗng đúng loại.
     *
     * @param loai loại nghỉ
     * @return đối tượng NghiPhepNam / NghiOm / NghiKhongLuong
     * @throws IllegalArgumentException nếu loại không hợp lệ (null)
     */
    public static DonNghi tao(LoaiNghi loai) {
        if (loai == LoaiNghi.PHEP_NAM) {
            return new NghiPhepNam();
        } else if (loai == LoaiNghi.NGHI_OM) {
            return new NghiOm();
        } else if (loai == LoaiNghi.KHONG_LUONG) {
            return new NghiKhongLuong();
        } else {
            throw new IllegalArgumentException("Loại nghỉ không hợp lệ: " + loai);
        }
    }
}
