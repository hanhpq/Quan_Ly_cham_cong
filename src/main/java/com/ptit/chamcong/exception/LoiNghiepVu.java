package com.ptit.chamcong.exception;

/**
 * Ngoại lệ <b>lỗi nghiệp vụ</b> (vd "Hôm nay bạn đã check-in rồi").
 * <p>Tầng service ném ra; tầng controller bắt lại và hiển thị thông điệp trực tiếp cho người dùng.
 * Kế thừa {@link RuntimeException} nên không bắt buộc khai báo throws và vẫn kích hoạt rollback giao dịch.
 */
public class LoiNghiepVu extends RuntimeException {
    /** @param thongBao thông điệp tiếng Việt hiển thị cho người dùng */
    public LoiNghiepVu(String thongBao) {
        super(thongBao);
    }
}
