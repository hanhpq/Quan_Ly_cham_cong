package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.DonTangCa;
import com.ptit.chamcong.model.TrangThaiDon;
import com.ptit.chamcong.model.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/** Kho dữ liệu của bảng {@code don_tang_ca}. */
public interface KhoDonTangCa extends JpaRepository<DonTangCa, Long> {
    /**
     * Đơn tăng ca của một người, mới nhất trước.
     *
     * @param nguoiDung người đăng ký
     * @return danh sách đơn
     */
    List<DonTangCa> findByNguoiDungOrderByNgayTaoDesc(NguoiDung nguoiDung);
    /**
     * Đơn tăng ca theo trạng thái, cũ nhất trước.
     *
     * @param trangThai trạng thái
     * @return danh sách đơn
     */
    List<DonTangCa> findByTrangThaiOrderByNgayTaoAsc(TrangThaiDon trangThai);
    /**
     * Đơn tăng ca của một người theo trạng thái trong khoảng ngày (dùng cộng giờ tăng ca tháng).
     *
     * @param nguoiDung người đăng ký
     * @param trangThai trạng thái (thường là DA_DUYET)
     * @param tuNgay    từ ngày
     * @param denNgay   đến ngày
     * @return danh sách đơn
     */
    List<DonTangCa> findByNguoiDungAndTrangThaiAndNgayLamBetween(NguoiDung nguoiDung, TrangThaiDon trangThai, LocalDate tuNgay, LocalDate denNgay);
}
