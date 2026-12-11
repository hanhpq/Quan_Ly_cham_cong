package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.NgayLe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/** Kho dữ liệu của bảng {@code ngay_le}. */
public interface KhoNgayLe extends JpaRepository<NgayLe, Long> {
    /**
     * Ngày lễ trong khoảng [tuNgay, denNgay].
     *
     * @param tuNgay  từ ngày
     * @param denNgay đến ngày
     * @return danh sách ngày lễ
     */
    List<NgayLe> findByNgayBetween(LocalDate tuNgay, LocalDate denNgay);
    /**
     * Ngày lễ trong khoảng, sắp xếp tăng dần theo ngày (trang quản lý ngày lễ).
     *
     * @param tuNgay  từ ngày
     * @param denNgay đến ngày
     * @return danh sách ngày lễ đã sắp xếp
     */
    List<NgayLe> findByNgayBetweenOrderByNgayAsc(LocalDate tuNgay, LocalDate denNgay);
    /**
     * Ngày đã được khai báo là ngày lễ chưa.
     *
     * @param ngay ngày
     * @return true nếu là ngày lễ
     */
    boolean existsByNgay(LocalDate ngay);
}
