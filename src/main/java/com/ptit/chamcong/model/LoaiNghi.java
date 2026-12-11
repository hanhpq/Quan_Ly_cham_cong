package com.ptit.chamcong.model;

/** Các loại đơn nghỉ. Tên hằng cũng là giá trị cột phân biệt {@code loai_nghi} trong bảng {@code don_nghi}. */
public enum LoaiNghi {
    PHEP_NAM("Nghỉ phép năm"), NGHI_OM("Nghỉ ốm"), KHONG_LUONG("Nghỉ không lương");

    /** Nhãn tiếng Việt hiển thị trên giao diện. */
    private final String nhan;
    LoaiNghi(String nhan) { this.nhan = nhan; }
    /** @return nhãn hiển thị */
    public String getNhan() { return nhan; }
}
