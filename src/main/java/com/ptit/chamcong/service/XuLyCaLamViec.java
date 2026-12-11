package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.BieuMauCaLamViec;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.CaLamViec;
import com.ptit.chamcong.repository.KhoCaLamViec;
import com.ptit.chamcong.repository.KhoNguoiDung;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Nghiệp vụ <b>quản lý ca làm việc</b> (Quản trị viên): xem, thêm, sửa, xoá ca. */
@Service
public class XuLyCaLamViec {

    private final KhoCaLamViec kho;
    private final KhoNguoiDung khoNguoiDung;

    /**
     * @param kho         kho ca làm việc
     * @param khoNguoiDung kho người dùng (kiểm tra ca đang được gán trước khi xoá)
     */
    public XuLyCaLamViec(KhoCaLamViec kho, KhoNguoiDung khoNguoiDung) {
        this.kho = kho;
        this.khoNguoiDung = khoNguoiDung;
    }

    /** @return tất cả ca, sắp xếp theo giờ vào */
    public List<CaLamViec> layTatCa() {
        return kho.findAll(Sort.by("gioBatDau"));
    }

    /**
     * @param id id ca
     * @return ca làm việc
     * @throws LoiNghiepVu nếu không tồn tại
     */
    public CaLamViec lay(Long id) {
        return kho.findById(id)
                .orElseThrow(() -> new LoiNghiepVu("Ca làm việc không tồn tại"));
    }

    /**
     * Chuyển thực thể sang DTO form để hiển thị khi sửa.
     *
     * @param s ca làm việc
     * @return form đã điền sẵn
     */
    public BieuMauCaLamViec sangBieuMau(CaLamViec s) {
        BieuMauCaLamViec f = new BieuMauCaLamViec();
        f.setId(s.getId());
        f.setTen(s.getTen());
        f.setGioBatDau(s.getGioBatDau());
        f.setGioKetThuc(s.getGioKetThuc());
        f.setGioNghiTrua(s.getGioNghiTrua());
        f.setGioHetNghiTrua(s.getGioHetNghiTrua());
        return f;
    }

    /**
     * Thêm mới (id null) hoặc cập nhật ca làm việc.
     * <p>Kiểm tra: giờ ra sau giờ vào; nghỉ trưa nhập đủ cả hai mốc hoặc bỏ trống cả hai và nằm trong ca; tên không trùng ca khác.
     *
     * @param f dữ liệu form
     * @throws LoiNghiepVu nếu dữ liệu không hợp lệ
     */
    @Transactional
    public void luu(BieuMauCaLamViec f) {
        if (!f.getGioKetThuc().isAfter(f.getGioBatDau())) {
            throw new LoiNghiepVu("Giờ ra phải sau giờ vào");
        }
        boolean coGioBatDau = f.getGioNghiTrua() != null;
        boolean coGioKetThuc = f.getGioHetNghiTrua() != null;
        if (coGioBatDau != coGioKetThuc) {
            throw new LoiNghiepVu("Hãy nhập đủ cả giờ bắt đầu và giờ kết thúc nghỉ trưa (hoặc để trống cả hai)");
        }
        if (coGioBatDau && (!f.getGioHetNghiTrua().isAfter(f.getGioNghiTrua())
                || f.getGioNghiTrua().isBefore(f.getGioBatDau()) || f.getGioHetNghiTrua().isAfter(f.getGioKetThuc()))) {
            throw new LoiNghiepVu("Giờ nghỉ trưa phải nằm trong ca làm việc");
        }
        String ten = f.getTen().trim();
        // Trùng tên với một ca khác (không phải chính ca đang sửa) thì báo lỗi
        Optional<CaLamViec> trungTen = kho.findByTen(ten);
        if (trungTen.isPresent() && !trungTen.get().getId().equals(f.getId())) {
            throw new LoiNghiepVu("Tên ca làm việc đã tồn tại");
        }
        CaLamViec s = f.getId() == null ? new CaLamViec() : lay(f.getId());
        s.setTen(ten);
        s.setGioBatDau(f.getGioBatDau());
        s.setGioKetThuc(f.getGioKetThuc());
        s.setGioNghiTrua(f.getGioNghiTrua());
        s.setGioHetNghiTrua(f.getGioHetNghiTrua());
        kho.save(s);
    }

    /**
     * Xoá ca làm việc nếu chưa được gán cho người dùng nào.
     *
     * @param id id ca
     * @throws LoiNghiepVu nếu ca đang được sử dụng
     */
    @Transactional
    public void xoa(Long id) {
        CaLamViec s = lay(id);
        if (khoNguoiDung.existsByCaLamViec(s)) {
            throw new LoiNghiepVu("Ca làm việc đang được gán cho nhân viên, không thể xóa");
        }
        kho.delete(s);
    }
}
