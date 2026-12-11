package com.ptit.chamcong.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Đơn <b>nghỉ ốm</b>: có lương, không trừ phép năm. Giá trị phân biệt {@code NGHI_OM}. */
@Entity
@DiscriminatorValue("NGHI_OM")
public class NghiOm extends DonNghi {

    /** {@inheritDoc} */
    @Override
    public LoaiNghi getLoaiNghi() { return LoaiNghi.NGHI_OM; }

    /** Nghỉ ốm vẫn được tính lương. */
    @Override
    public boolean isCoLuong() { return true; }

    /** Không trừ vào quỹ phép năm. */
    @Override
    public boolean truPhepNam() { return false; }
}
