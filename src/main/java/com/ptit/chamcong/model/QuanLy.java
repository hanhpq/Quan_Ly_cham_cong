package com.ptit.chamcong.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * <b>Quản lý (Trưởng phòng)</b>: duyệt đơn, điều chỉnh công, theo dõi chấm công và báo cáo
 * của phòng ban mình phụ trách. Giá trị phân biệt {@code QUAN_LY}.
 */
@Entity
@DiscriminatorValue("QUAN_LY")
public class QuanLy extends NguoiDung {

    /** {@inheritDoc} */
    @Override
    public VaiTro getVaiTro() { return VaiTro.QUAN_LY; }

    /** Quản lý không chấm công trên hệ thống. */
    @Override
    public boolean phaiChamCong() { return false; }
}
