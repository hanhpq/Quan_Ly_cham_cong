package com.ptit.chamcong.service;

import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

/**
 * Lịch làm việc: xác định ngày cuối tuần và đếm số ngày làm việc.
 * <p>Ngày công chuẩn = thứ 2 đến thứ 6, không phải ngày lễ. Thứ 7 / chủ nhật vẫn chấm công được
 * và được tính đi làm, nhưng không tính vào công chuẩn.
 */
@Component
public class LichLamViec {

    private final XuLyNgayLe xuLyNgayLe;

    /** @param xuLyNgayLe dịch vụ ngày lễ (để loại ngày lễ khi đếm) */
    public LichLamViec(XuLyNgayLe xuLyNgayLe) {
        this.xuLyNgayLe = xuLyNgayLe;
    }

    /**
     * @param d ngày cần kiểm tra
     * @return true nếu là thứ 7 hoặc chủ nhật
     */
    public boolean isCuoiTuan(LocalDate d) {
        DayOfWeek w = d.getDayOfWeek();
        return w == DayOfWeek.SATURDAY || w == DayOfWeek.SUNDAY;
    }

    /**
     * Đếm số ngày làm việc trong [batDau, ketThuc], bỏ thứ 7, chủ nhật và ngày lễ (dùng tính số ngày của đơn nghỉ).
     *
     * @param batDau  ngày bắt đầu (bao gồm)
     * @param ketThuc ngày kết thúc (bao gồm)
     * @return số ngày làm việc
     */
    public int demNgayLamViec(LocalDate batDau, LocalDate ketThuc) {
        Set<LocalDate> dsNgayLe = xuLyNgayLe.getDsNgayLe(batDau, ketThuc).keySet();
        int count = 0;
        for (LocalDate d = batDau; !d.isAfter(ketThuc); d = d.plusDays(1)) {
            if (!isCuoiTuan(d) && !dsNgayLe.contains(d)) count++;
        }
        return count;
    }
}
