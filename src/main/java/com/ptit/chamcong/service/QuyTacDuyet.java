package com.ptit.chamcong.service;

import com.ptit.chamcong.model.VaiTro;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.model.TrangThaiDon;
import org.springframework.stereotype.Component;

/**
 * Quy tắc phân quyền nghiệp vụ dùng chung cho duyệt đơn nghỉ, duyệt tăng ca và điều chỉnh công:
 * Trưởng phòng chỉ xử lý cho nhân viên thuộc phòng ban mình phụ trách.
 */
@Component
public class QuyTacDuyet {

    /**
     * Kiểm tra {@code quanLy} có phải trưởng phòng của {@code nhanVien} không.
     *
     * @param quanLy   người thao tác (phải là tài khoản Quản lý)
     * @param nhanVien người được xử lý (phải là Nhân viên thuộc phòng có trưởng phòng là quanLy)
     * @return true nếu có quyền
     */
    public boolean laTruongPhongCua(NguoiDung quanLy, NguoiDung nhanVien) {
        return quanLy.getVaiTro() == VaiTro.QUAN_LY
                && nhanVien.getVaiTro() == VaiTro.NHAN_VIEN
                && nhanVien.getPhongBan() != null
                && nhanVien.getPhongBan().getQuanLy() != null
                && nhanVien.getPhongBan().getQuanLy().getId().equals(quanLy.getId());
    }

    /**
     * Kiểm tra điều kiện chung trước khi duyệt / từ chối một đơn (đơn nghỉ hoặc đơn tăng ca), theo thứ tự:
     * đơn còn chờ duyệt, người duyệt là trưởng phòng của người gửi, từ chối phải có lý do.
     *
     * @param nguoiDuyet       người duyệt
     * @param nguoiGui         người gửi đơn
     * @param trangThaiHienTai trạng thái hiện tại của đơn
     * @param dongY            true = duyệt, false = từ chối
     * @param ghiChu           ghi chú / lý do từ chối
     * @throws LoiNghiepVu nếu vi phạm một điều kiện
     */
    public void kiemTraDuocDuyet(NguoiDung nguoiDuyet, NguoiDung nguoiGui, TrangThaiDon trangThaiHienTai,
                                 boolean dongY, String ghiChu) {
        if (trangThaiHienTai != TrangThaiDon.CHO_DUYET) {
            throw new LoiNghiepVu("Đơn này đã được xử lý");
        }
        if (!laTruongPhongCua(nguoiDuyet, nguoiGui)) {
            throw new LoiNghiepVu("Bạn không có quyền duyệt đơn này");
        }
        if (!dongY && (ghiChu == null || ghiChu.isBlank())) {
            throw new LoiNghiepVu("Hãy nhập lý do từ chối");
        }
    }

    /**
     * Chuẩn hoá ghi chú duyệt: chuỗi rỗng thành null, cắt khoảng trắng hai đầu.
     *
     * @param ghiChu ghi chú người duyệt nhập
     * @return ghi chú đã chuẩn hoá hoặc null
     */
    public static String chuanHoaGhiChu(String ghiChu) {
        return ghiChu == null || ghiChu.isBlank() ? null : ghiChu.trim();
    }
}
