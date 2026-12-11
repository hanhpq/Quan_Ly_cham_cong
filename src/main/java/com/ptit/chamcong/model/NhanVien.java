package com.ptit.chamcong.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * <b>Nhân viên</b>: check-in / check-out, xem lịch sử chấm công, gửi đơn nghỉ và đăng ký tăng ca.
 * Giá trị phân biệt {@code NHAN_VIEN}.
 */
@Entity
@DiscriminatorValue("NHAN_VIEN")
public class NhanVien extends NguoiDung {

    /** {@inheritDoc} */
    @Override
    public VaiTro getVaiTro() { return VaiTro.NHAN_VIEN; }

    /** Nhân viên phải chấm công. */
    @Override
    public boolean phaiChamCong() { return true; }
}
