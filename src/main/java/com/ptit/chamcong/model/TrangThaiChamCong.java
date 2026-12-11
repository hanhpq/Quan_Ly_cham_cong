package com.ptit.chamcong.model;

/**
 * Trạng thái của một ngày chấm công.
 * <p>DUNG_GIO, DI_TRE, VE_SOM, TRE_VA_VE_SOM được lưu trong CSDL; các giá trị còn lại
 * (VANG, NGHI_PHEP, CUOI_TUAN, NGAY_LE, CHUA_CHAM) chỉ dùng để hiển thị lịch tháng.
 */
public enum TrangThaiChamCong {
    DUNG_GIO("Đúng giờ", "success"),
    DI_TRE("Đi trễ", "warning"),
    VE_SOM("Về sớm", "warning"),
    TRE_VA_VE_SOM("Trễ & về sớm", "danger"),
    VANG("Vắng", "danger"),
    NGHI_PHEP("Nghỉ phép", "info"),
    CUOI_TUAN("Cuối tuần", "secondary"),
    NGAY_LE("Ngày lễ", "secondary"),
    CHUA_CHAM("", "light");

    /** Nhãn tiếng Việt. */
    private final String nhan;
    /** Màu badge Bootstrap (success, warning, danger...). */
    private final String mauNhan;
    TrangThaiChamCong(String nhan, String mauNhan) { this.nhan = nhan; this.mauNhan = mauNhan; }
    /** @return nhãn hiển thị */
    public String getNhan() { return nhan; }
    /** @return tên màu Bootstrap */
    public String getMauNhan() { return mauNhan; }
}
