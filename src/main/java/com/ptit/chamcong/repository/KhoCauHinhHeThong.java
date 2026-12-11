package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.CauHinhHeThong;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Kho dữ liệu của bảng {@code cau_hinh_he_thong} (chỉ một dòng id = 1).
 * Chỉ dùng các hàm có sẵn của {@link JpaRepository}: findById(1L), save.
 */
public interface KhoCauHinhHeThong extends JpaRepository<CauHinhHeThong, Long> {
}
