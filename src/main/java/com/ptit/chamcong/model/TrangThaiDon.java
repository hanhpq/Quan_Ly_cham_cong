package com.ptit.chamcong.model;

/** Trạng thái xử lý của đơn nghỉ và đơn tăng ca. */
public enum TrangThaiDon {
    CHO_DUYET("Chờ duyệt", "warning"), DA_DUYET("Đã duyệt", "success"), TU_CHOI("Từ chối", "danger");

    /** Nhãn tiếng Việt. */
    private final String nhan;
    /** Màu badge Bootstrap. */
    private final String mauNhan;
    TrangThaiDon(String nhan, String mauNhan) { this.nhan = nhan; this.mauNhan = mauNhan; }
    /** @return nhãn hiển thị */
    public String getNhan() { return nhan; }
    /** @return tên màu Bootstrap */
    public String getMauNhan() { return mauNhan; }
}
