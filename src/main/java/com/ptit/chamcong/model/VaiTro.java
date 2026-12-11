package com.ptit.chamcong.model;

/**
 * Ba actor của hệ thống. Tên hằng vừa là giá trị cột {@code loai_nguoi_dung},
 * vừa là tên role của Spring Security (ROLE_ + tên hằng).
 */
public enum VaiTro {
    NHAN_VIEN("Nhân viên"),
    QUAN_LY("Quản lý (Trưởng phòng)"),
    QUAN_TRI("Quản trị viên (Nhân sự)");

    /** Nhãn tiếng Việt. */
    private final String nhan;
    VaiTro(String nhan) { this.nhan = nhan; }
    /** @return nhãn hiển thị */
    public String getNhan() { return nhan; }
}
