package com.ptit.chamcong.dto;

import com.ptit.chamcong.model.ChamCong;
import com.ptit.chamcong.model.TrangThaiChamCong;
import com.ptit.chamcong.model.LoaiNghi;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * DTO một dòng trong lịch chấm công tháng: có thể là ngày đi làm, vắng, nghỉ phép, cuối tuần, ngày lễ...
 * <p>Do {@code XuLyChamCong.getBanGhiThang} dựng ra, hiển thị ở trang {@code attendance.html}
 * và dùng để tổng hợp công trong {@code XuLyBaoCao}. Đối tượng bất biến.
 */
public class BanGhiNgay {
    /** Ngày. */
    private final LocalDate ngay;
    /** Bản ghi chấm công của ngày (null nếu không chấm). */
    private final ChamCong chamCong;
    /** Trạng thái hiển thị. */
    private final TrangThaiChamCong trangThai;
    /** Ghi chú hiển thị (tên ngày lễ, loại nghỉ, "Làm cuối tuần"...). */
    private final String ghiChu;
    /** true nếu ngày được tính vào số ngày công chuẩn (thứ 2 - thứ 6, không phải lễ). */
    private final boolean ngayLamViec;
    /** Loại nghỉ khi trạng thái là NGHI_PHEP, ngược lại null. */
    private final LoaiNghi loaiNghi;

    /** Tạo một dòng lịch tháng. */
    public BanGhiNgay(LocalDate ngay, ChamCong chamCong, TrangThaiChamCong trangThai,
                     String ghiChu, boolean ngayLamViec, LoaiNghi loaiNghi) {
        this.ngay = ngay;
        this.chamCong = chamCong;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
        this.ngayLamViec = ngayLamViec;
        this.loaiNghi = loaiNghi;
    }

    /** @return tên thứ trong tuần bằng tiếng Việt, vd "Thứ Hai" */
    public String getNhanNgay() {
        return ngay.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("vi-VN"));
    }

    // ----- Getter -----
    public LocalDate getNgay() { return ngay; }
    public ChamCong getChamCong() { return chamCong; }
    public TrangThaiChamCong getTrangThai() { return trangThai; }
    public String getGhiChu() { return ghiChu; }
    public boolean isNgayLamViec() { return ngayLamViec; }
    public LoaiNghi getLoaiNghi() { return loaiNghi; }
}
