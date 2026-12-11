package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.BieuMauPhongBan;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.PhongBan;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.repository.KhoPhongBan;
import com.ptit.chamcong.repository.KhoNguoiDung;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Nghiệp vụ <b>quản lý phòng ban</b> (Quản trị viên): xem, thêm, sửa, xoá phòng ban và chỉ định trưởng phòng. */
@Service
public class XuLyPhongBan {

    private final KhoPhongBan kho;
    private final KhoNguoiDung khoNguoiDung;

    /**
     * @param kho          kho phòng ban
     * @param khoNguoiDung kho người dùng
     */
    public XuLyPhongBan(KhoPhongBan kho, KhoNguoiDung khoNguoiDung) {
        this.kho = kho;
        this.khoNguoiDung = khoNguoiDung;
    }

    /** @return tất cả phòng ban, sắp xếp theo tên */
    public List<PhongBan> layTatCa() {
        return kho.findAll(Sort.by("ten"));
    }

    /**
     * @param id id phòng ban
     * @return phòng ban
     * @throws LoiNghiepVu nếu không tồn tại
     */
    public PhongBan lay(Long id) {
        return kho.findById(id)
                .orElseThrow(() -> new LoiNghiepVu("Phòng ban không tồn tại"));
    }

    /**
     * @param d phòng ban
     * @return form đã điền sẵn
     */
    public BieuMauPhongBan sangBieuMau(PhongBan d) {
        BieuMauPhongBan f = new BieuMauPhongBan();
        f.setId(d.getId());
        f.setTen(d.getTen());
        f.setMoTa(d.getMoTa());
        f.setMaQuanLy(d.getQuanLy() == null ? null : d.getQuanLy().getId());
        return f;
    }

    /**
     * Thêm / sửa phòng ban. Nếu chọn trưởng phòng: người đó phải là tài khoản Quản lý
     * và được gán luôn vào phòng ban này.
     *
     * @param f dữ liệu form
     * @throws LoiNghiepVu nếu trùng tên hoặc trưởng phòng không hợp lệ
     */
    @Transactional
    public void luu(BieuMauPhongBan f) {
        String ten = f.getTen().trim();
        // Trùng tên với một phòng ban khác (không phải chính phòng đang sửa) thì báo lỗi
        Optional<PhongBan> trungTen = kho.findByTen(ten);
        if (trungTen.isPresent() && !trungTen.get().getId().equals(f.getId())) {
            throw new LoiNghiepVu("Tên phòng ban đã tồn tại");
        }
        PhongBan d = f.getId() == null ? new PhongBan() : lay(f.getId());
        d.setTen(ten);
        d.setMoTa(f.getMoTa());
        NguoiDung quanLy = null;
        if (f.getMaQuanLy() != null) {
            Optional<NguoiDung> timQuanLy = khoNguoiDung.findById(f.getMaQuanLy());
            if (timQuanLy.isEmpty()) {
                throw new LoiNghiepVu("Trưởng phòng không tồn tại");
            }
            quanLy = timQuanLy.get();
            if (!quanLy.isQuanLy()) {
                throw new LoiNghiepVu("Người được chọn không phải tài khoản Quản lý");
            }
        }
        d.setQuanLy(quanLy);
        d = kho.save(d);
        if (quanLy != null) {
            quanLy.setPhongBan(d);
            khoNguoiDung.save(quanLy);
        }
    }

    /**
     * Xoá phòng ban khi không còn người dùng nào thuộc phòng.
     *
     * @param id id phòng ban
     * @throws LoiNghiepVu nếu phòng còn nhân viên
     */
    @Transactional
    public void xoa(Long id) {
        PhongBan d = lay(id);
        if (khoNguoiDung.existsByPhongBan(d)) {
            throw new LoiNghiepVu("Phòng ban còn nhân viên, hãy chuyển nhân viên sang phòng khác trước khi xóa");
        }
        kho.delete(d);
    }
}
