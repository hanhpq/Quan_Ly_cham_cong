package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.ChamCong;
import com.ptit.chamcong.model.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Kho dữ liệu của bảng {@code cham_cong}. */
public interface KhoChamCong extends JpaRepository<ChamCong, Long> {
    /**
     * Bản ghi chấm công của một người trong một ngày (tối đa một dòng).
     *
     * @param nguoiDung nhân viên
     * @param ngayLam   ngày
     * @return bản ghi hoặc Optional rỗng
     */
    Optional<ChamCong> findByNguoiDungAndNgayLam(NguoiDung nguoiDung, LocalDate ngayLam);
    /**
     * Các bản ghi chấm công của một người trong khoảng ngày [tuNgay, denNgay] (dùng cho lịch tháng).
     *
     * @param nguoiDung nhân viên
     * @param tuNgay    từ ngày (bao gồm)
     * @param denNgay   đến ngày (bao gồm)
     * @return danh sách bản ghi
     */
    List<ChamCong> findByNguoiDungAndNgayLamBetween(NguoiDung nguoiDung, LocalDate tuNgay, LocalDate denNgay);
}
