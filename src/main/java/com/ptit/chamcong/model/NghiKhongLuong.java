package com.ptit.chamcong.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Đơn <b>nghỉ không lương</b>: không tính lương, không trừ phép năm. Giá trị phân biệt {@code KHONG_LUONG}. */
@Entity
@DiscriminatorValue("KHONG_LUONG")
public class NghiKhongLuong extends DonNghi {

    /** {@inheritDoc} */
    @Override
    public LoaiNghi getLoaiNghi() { return LoaiNghi.KHONG_LUONG; }

    /** Nghỉ không lương: không được tính lương. */
    @Override
    public boolean isCoLuong() { return false; }

    /** Không trừ vào quỹ phép năm. */
    @Override
    public boolean truPhepNam() { return false; }
}
