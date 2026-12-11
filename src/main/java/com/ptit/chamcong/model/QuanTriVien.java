package com.ptit.chamcong.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * <b>Quản trị viên (Nhân sự)</b>: quản lý danh mục, tài khoản, cấu hình quy định, báo cáo và thống kê.
 * Không chấm công. Giá trị phân biệt {@code QUAN_TRI}.
 */
@Entity
@DiscriminatorValue("QUAN_TRI")
public class QuanTriVien extends NguoiDung {

    /** {@inheritDoc} */
    @Override
    public VaiTro getVaiTro() { return VaiTro.QUAN_TRI; }

    /** Quản trị viên không chấm công. */
    @Override
    public boolean phaiChamCong() { return false; }
}
