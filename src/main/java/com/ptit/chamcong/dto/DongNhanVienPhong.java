package com.ptit.chamcong.dto;

import com.ptit.chamcong.model.NguoiDung;

/** DTO một dòng trong bảng chấm công phòng ban theo ngày (trang {@code manager-team.html}). */
public class DongNhanVienPhong {
    private final NguoiDung nguoiDung;
    private final BanGhiNgay banGhi;

    /**
     * @param nguoiDung nhân viên trong phòng
     * @param banGhi    trạng thái chấm công của nhân viên trong ngày
     */
    public DongNhanVienPhong(NguoiDung nguoiDung, BanGhiNgay banGhi) {
        this.nguoiDung = nguoiDung;
        this.banGhi = banGhi;
    }

    // ----- Getter -----
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public BanGhiNgay getBanGhi() { return banGhi; }
}
