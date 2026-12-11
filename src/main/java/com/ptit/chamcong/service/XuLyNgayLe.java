package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.BieuMauNgayLe;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.NgayLe;
import com.ptit.chamcong.repository.KhoNgayLe;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Nghiệp vụ <b>quản lý ngày lễ</b>: tra cứu ngày lễ cho các nghiệp vụ khác và thêm / xoá ngày lễ. */
@Service
public class XuLyNgayLe {

    private final KhoNgayLe kho;

    /** @param kho kho ngày lễ */
    public XuLyNgayLe(KhoNgayLe kho) {
        this.kho = kho;
    }

    /**
     * Bản đồ ngày lễ trong khoảng (một truy vấn), tra cứu O(log n) theo ngày.
     *
     * @param tuNgay  từ ngày
     * @param denNgay đến ngày
     * @return map ngày lễ -> tên ngày lễ, sắp xếp theo ngày
     */
    public Map<LocalDate, String> getDsNgayLe(LocalDate tuNgay, LocalDate denNgay) {
        Map<LocalDate, String> map = new TreeMap<>();
        for (NgayLe ngayLe : kho.findByNgayBetween(tuNgay, denNgay)) {
            map.put(ngayLe.getNgay(), ngayLe.getTen());
        }
        return map;
    }

    /**
     * @param ngay ngày
     * @return true nếu là ngày lễ
     */
    public boolean isNgayLe(LocalDate ngay) {
        return kho.existsByNgay(ngay);
    }

    /**
     * @param nam năm
     * @return ngày lễ trong năm, sắp xếp theo ngày
     */
    public List<NgayLe> timTheoNam(int nam) {
        return kho.findByNgayBetweenOrderByNgayAsc(LocalDate.of(nam, 1, 1), LocalDate.of(nam, 12, 31));
    }

    /**
     * Thêm ngày lễ.
     *
     * @param f dữ liệu form
     * @throws LoiNghiepVu nếu ngày đã được khai báo
     */
    @Transactional
    public void them(BieuMauNgayLe f) {
        if (kho.existsByNgay(f.getNgay())) {
            throw new LoiNghiepVu("Ngày này đã được khai báo là ngày lễ");
        }
        kho.save(new NgayLe(f.getNgay(), f.getTen().trim()));
    }

    /** @param id id ngày lễ cần xoá */
    @Transactional
    public void xoa(Long id) {
        kho.deleteById(id);
    }
}
