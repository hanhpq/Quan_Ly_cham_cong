package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.PhongBan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Kho dữ liệu của bảng {@code phong_ban}. */
public interface KhoPhongBan extends JpaRepository<PhongBan, Long> {
    /**
     * Tìm phòng ban theo tên (kiểm tra trùng tên).
     *
     * @param ten tên phòng ban
     * @return phòng ban hoặc Optional rỗng
     */
    Optional<PhongBan> findByTen(String ten);
}
