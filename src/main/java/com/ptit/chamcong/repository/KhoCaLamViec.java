package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.CaLamViec;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Kho dữ liệu (mẫu <b>Repository</b>) của bảng {@code ca_lam_viec}.
 * <p>Kế thừa {@link JpaRepository} nên có sẵn findAll, findById, save, delete...
 * Spring Data JPA tự sinh câu truy vấn từ tên hàm {@code findBy...}.
 */
public interface KhoCaLamViec extends JpaRepository<CaLamViec, Long> {
    /**
     * Tìm ca theo tên (kiểm tra trùng tên khi thêm / sửa).
     * <p>SQL tương ứng: {@code SELECT * FROM ca_lam_viec WHERE ten = ?}
     *
     * @param ten tên ca
     * @return ca tìm được hoặc Optional rỗng
     */
    Optional<CaLamViec> findByTen(String ten);
}
