package com.ptit.chamcong.repository;

import com.ptit.chamcong.model.DonNghi;
import com.ptit.chamcong.model.TrangThaiDon;
import com.ptit.chamcong.model.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/** Kho dữ liệu của bảng {@code don_nghi} (cả ba loại đơn nghỉ). */
public interface KhoDonNghi extends JpaRepository<DonNghi, Long> {

    /**
     * Danh sách đơn của một người, mới nhất trước.
     *
     * @param nguoiDung người gửi
     * @return danh sách đơn
     */
    List<DonNghi> findByNguoiDungOrderByNgayTaoDesc(NguoiDung nguoiDung);

    /**
     * Đơn theo trạng thái, cũ nhất trước (dùng lấy đơn chờ duyệt).
     *
     * @param trangThai trạng thái
     * @return danh sách đơn
     */
    List<DonNghi> findByTrangThaiOrderByNgayTaoAsc(TrangThaiDon trangThai);

    /**
     * Các đơn của một người, thuộc các trạng thái cho trước, có khoảng nghỉ giao với [batDau, ketThuc].
     * <p>Truy vấn JPQL viết tay. Dùng để: kiểm tra ngày đang nghỉ (chấm công), dựng lịch tháng,
     * tính số dư phép năm trong năm.
     *
     * @param maNguoiDung id người gửi
     * @param dsTrangThai các trạng thái cần lấy
     * @param batDau      đầu khoảng
     * @param ketThuc     cuối khoảng
     * @return danh sách đơn giao khoảng
     */
    @Query("select l from DonNghi l where l.nguoiDung.id = :userId and l.trangThai in :statuses "
            + "and l.ngayBatDau <= :end and l.ngayKetThuc >= :start")
    List<DonNghi> timDonTrungNgay(@Param("userId") Long maNguoiDung,
                                       @Param("statuses") Collection<TrangThaiDon> dsTrangThai,
                                       @Param("start") LocalDate batDau,
                                       @Param("end") LocalDate ketThuc);
}
