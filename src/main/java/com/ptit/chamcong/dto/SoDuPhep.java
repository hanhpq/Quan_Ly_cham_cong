package com.ptit.chamcong.dto;

/** DTO quỹ phép năm của một người trong năm: được hưởng / đã dùng / đang chờ duyệt / còn lại. */
public class SoDuPhep {
    private final int soNgayDuocHuong;
    private final int daDung;
    private final int choDuyet;

    /**
     * @param soNgayDuocHuong số ngày phép theo cấu hình
     * @param daDung          số ngày của đơn phép năm đã duyệt
     * @param choDuyet        số ngày của đơn phép năm đang chờ duyệt
     */
    public SoDuPhep(int soNgayDuocHuong, int daDung, int choDuyet) {
        this.soNgayDuocHuong = soNgayDuocHuong;
        this.daDung = daDung;
        this.choDuyet = choDuyet;
    }

    // ----- Getter -----
    public int getSoNgayDuocHuong() { return soNgayDuocHuong; }
    public int getDaDung() { return daDung; }
    public int getChoDuyet() { return choDuyet; }
    /** @return số ngày phép còn lại = được hưởng - đã dùng - chờ duyệt (không âm) */
    public int getConLai() { return Math.max(soNgayDuocHuong - daDung - choDuyet, 0); }
}
