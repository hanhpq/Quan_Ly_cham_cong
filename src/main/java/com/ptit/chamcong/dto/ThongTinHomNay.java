package com.ptit.chamcong.dto;

import com.ptit.chamcong.model.ChamCong;

/** DTO trạng thái chấm công hôm nay của người dùng: hiện nút Check-in / Check-out hay thông báo (trang chủ). */
public class ThongTinHomNay {
    /** Bản ghi chấm công hôm nay (null nếu chưa check-in). */
    private ChamCong chamCong;
    /** true: hiển thị nút Check-in. */
    private boolean coTheChamVao;
    /** true: hiển thị nút Check-out. */
    private boolean coTheChamRa;
    /** Thông báo khi không thể chấm công (ngày lễ, đang nghỉ phép, chưa gán ca). */
    private String thongBao;

    // ----- Getter / Setter -----
    public ChamCong getChamCong() { return chamCong; }
    public void setChamCong(ChamCong chamCong) { this.chamCong = chamCong; }
    public boolean isCoTheChamVao() { return coTheChamVao; }
    public void setCoTheChamVao(boolean coTheChamVao) { this.coTheChamVao = coTheChamVao; }
    public boolean isCoTheChamRa() { return coTheChamRa; }
    public void setCoTheChamRa(boolean coTheChamRa) { this.coTheChamRa = coTheChamRa; }
    public String getThongBao() { return thongBao; }
    public void setThongBao(String thongBao) { this.thongBao = thongBao; }
}
