package com.ptit.chamcong.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Đơn <b>nghỉ phép năm</b>: có lương và trừ vào quỹ phép năm. Giá trị phân biệt {@code PHEP_NAM}. */
@Entity
@DiscriminatorValue("PHEP_NAM")
public class NghiPhepNam extends DonNghi {

    /** {@inheritDoc} */
    @Override
    public LoaiNghi getLoaiNghi() { return LoaiNghi.PHEP_NAM; }

    /** Nghỉ phép năm được tính lương. */
    @Override
    public boolean isCoLuong() { return true; }

    /** Trừ số ngày nghỉ vào quỹ phép năm. */
    @Override
    public boolean truPhepNam() { return true; }
}
