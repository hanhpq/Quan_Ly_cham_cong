package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.BieuMauCauHinh;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.CauHinhHeThong;
import com.ptit.chamcong.repository.KhoCauHinhHeThong;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/** Nghiệp vụ <b>cấu hình quy định</b>: đọc và cập nhật dòng cấu hình duy nhất (id = 1). */
@Service
public class XuLyCauHinh {

    private final KhoCauHinhHeThong kho;

    /** @param kho kho cấu hình */
    public XuLyCauHinh(KhoCauHinhHeThong kho) {
        this.kho = kho;
    }

    /**
     * Lấy cấu hình hiện tại; CSDL mới chưa có dòng cấu hình thì tạo dòng mặc định (15 phút, hệ số 1,5, 12 ngày phép).
     *
     * @return cấu hình hệ thống
     */
    public CauHinhHeThong lay() {
        // Chưa có dòng cấu hình (CSDL mới) thì tạo dòng mặc định
        return kho.findById(1L).orElseGet(() -> kho.save(new CauHinhHeThong()));
    }

    /** @return form cấu hình điền sẵn giá trị hiện tại */
    public BieuMauCauHinh sangBieuMau() {
        CauHinhHeThong c = lay();
        BieuMauCauHinh f = new BieuMauCauHinh();
        f.setSoPhutTreChoPhep(c.getSoPhutTreChoPhep());
        f.setHeSoTangCa(c.getHeSoTangCa());
        f.setSoNgayPhepNam(c.getSoNgayPhepNam());
        return f;
    }

    /**
     * Cập nhật cấu hình; lỗi miền giá trị từ setter được chuyển thành {@link LoiNghiepVu}.
     *
     * @param f dữ liệu form
     * @throws LoiNghiepVu nếu giá trị ngoài khoảng cho phép
     */
    @Transactional
    public void capNhat(BieuMauCauHinh f) {
        CauHinhHeThong c = lay();
        try {
            c.setSoPhutTreChoPhep(f.getSoPhutTreChoPhep());
            c.setHeSoTangCa(f.getHeSoTangCa());
            c.setSoNgayPhepNam(f.getSoNgayPhepNam());
        } catch (IllegalArgumentException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
        kho.save(c);
    }
}
