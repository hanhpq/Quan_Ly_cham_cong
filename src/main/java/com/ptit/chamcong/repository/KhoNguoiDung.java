package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.PhongBan;
import com.ptit.chamcong.model.CaLamViec;
import com.ptit.chamcong.model.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Kho dữ liệu của bảng {@code nguoi_dung} (cả ba loại tài khoản). */
public interface KhoNguoiDung extends JpaRepository<NguoiDung, Long> {
    /**
     * Tìm tài khoản theo tên đăng nhập (dùng khi đăng nhập và lấy người dùng hiện tại).
     *
     * @param tenDangNhap tên đăng nhập
     * @return tài khoản hoặc Optional rỗng
     */
    Optional<NguoiDung> findByTenDangNhap(String tenDangNhap);
    /**
     * @param tenDangNhap tên đăng nhập
     * @return true nếu tên đăng nhập đã tồn tại
     */
    boolean existsByTenDangNhap(String tenDangNhap);
    /**
     * @param phongBan phòng ban
     * @return true nếu còn người dùng thuộc phòng ban (chặn xoá phòng ban)
     */
    boolean existsByPhongBan(PhongBan phongBan);
    /**
     * @param caLamViec ca làm việc
     * @return true nếu ca đang được gán cho người dùng (chặn xoá ca)
     */
    boolean existsByCaLamViec(CaLamViec caLamViec);
    /** @return toàn bộ tài khoản, sắp xếp theo họ tên */
    List<NguoiDung> findAllByOrderByHoTenAsc();
}
