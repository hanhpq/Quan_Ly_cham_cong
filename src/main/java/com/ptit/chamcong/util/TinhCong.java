package com.ptit.chamcong.util;

import com.ptit.chamcong.model.TrangThaiChamCong;
import com.ptit.chamcong.model.CaLamViec;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Lớp tiện ích thuần Java (không phụ thuộc CSDL) tính đi trễ / về sớm / số phút làm việc.
 * <p>Quy tắc:
 * <ul>
 *   <li>Đi trễ: check-in muộn hơn giờ vào + số phút cho phép; số phút trễ tính từ giờ vào của ca.</li>
 *   <li>Về sớm: check-out sớm hơn giờ ra của ca.</li>
 *   <li>Số phút làm việc: chỉ tính trong khung giờ của ca và trừ phần giao với nghỉ trưa.</li>
 * </ul>
 * Được kiểm thử đơn vị độc lập trong {@code KiemThuLogicOop}.
 */
public final class TinhCong {

    /** Lớp tiện ích, không cho tạo đối tượng. */
    private TinhCong() { }

    /**
     * Tính kết quả chấm công.
     *
     * @param caLamViec     ca làm việc của nhân viên
     * @param chamVao       giờ check-in (bắt buộc)
     * @param chamRa        giờ check-out (null nếu chưa check-out: khi đó chỉ xét đi trễ)
     * @param soPhutChoPhep số phút đi trễ được bỏ qua
     * @return trạng thái và số phút trễ / về sớm / làm việc
     * @throws IllegalArgumentException nếu thiếu ca hoặc giờ check-in
     */
    public static KetQuaTinhCong tinh(CaLamViec caLamViec, LocalTime chamVao, LocalTime chamRa, int soPhutChoPhep) {
        if (caLamViec == null || chamVao == null) {
            throw new IllegalArgumentException("Thiếu ca làm việc hoặc giờ check-in");
        }
        int tre = 0;
        if (chamVao.isAfter(caLamViec.getGioBatDau().plusMinutes(soPhutChoPhep))) {
            tre = soPhut(caLamViec.getGioBatDau(), chamVao);
        }
        int veSom = 0;
        int daLam = 0;
        if (chamRa != null) {
            if (chamRa.isBefore(caLamViec.getGioKetThuc())) {
                veSom = soPhut(chamRa, caLamViec.getGioKetThuc());
            }
            daLam = soPhutLam(caLamViec, chamVao, chamRa);
        }
        TrangThaiChamCong trangThai;
        if (tre > 0 && veSom > 0) trangThai = TrangThaiChamCong.TRE_VA_VE_SOM;
        else if (tre > 0) trangThai = TrangThaiChamCong.DI_TRE;
        else if (veSom > 0) trangThai = TrangThaiChamCong.VE_SOM;
        else trangThai = TrangThaiChamCong.DUNG_GIO;
        return new KetQuaTinhCong(trangThai, tre, veSom, daLam);
    }

    /**
     * Số phút làm việc thực tế: giao của [chamVao, chamRa] với khung ca, trừ phần giao với nghỉ trưa.
     *
     * @return số phút (không âm)
     */
    static int soPhutLam(CaLamViec caLamViec, LocalTime chamVao, LocalTime chamRa) {
        LocalTime tuNgay = chamVao.isBefore(caLamViec.getGioBatDau()) ? caLamViec.getGioBatDau() : chamVao;
        LocalTime denNgay = chamRa.isAfter(caLamViec.getGioKetThuc()) ? caLamViec.getGioKetThuc() : chamRa;
        if (!denNgay.isAfter(tuNgay)) return 0;
        int tong = soPhut(tuNgay, denNgay);
        if (caLamViec.getGioNghiTrua() != null && caLamViec.getGioHetNghiTrua() != null) {
            LocalTime batDauTrung = tuNgay.isAfter(caLamViec.getGioNghiTrua()) ? tuNgay : caLamViec.getGioNghiTrua();
            LocalTime ketThucTrung = denNgay.isBefore(caLamViec.getGioHetNghiTrua()) ? denNgay : caLamViec.getGioHetNghiTrua();
            if (ketThucTrung.isAfter(batDauTrung)) tong -= soPhut(batDauTrung, ketThucTrung);
        }
        return Math.max(tong, 0);
    }

    /** Số phút giữa hai thời điểm (b - a). */
    private static int soPhut(LocalTime a, LocalTime b) {
        return (int) Duration.between(a, b).toMinutes();
    }
}
