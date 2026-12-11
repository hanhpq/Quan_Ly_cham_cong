package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.BieuMauTangCa;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.*;
import com.ptit.chamcong.repository.KhoDonTangCa;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Nghiệp vụ <b>đăng ký tăng ca</b>: gửi đơn, lấy đơn chờ duyệt, duyệt / từ chối. */
@Service
public class XuLyTangCa {

    private final KhoDonTangCa kho;
    private final XuLyCauHinh xuLyCauHinh;
    private final QuyTacDuyet quyTac;

    /** Inject kho đơn tăng ca, cấu hình (hệ số) và quy tắc duyệt. */
    public XuLyTangCa(KhoDonTangCa kho, XuLyCauHinh xuLyCauHinh, QuyTacDuyet quyTac) {
        this.kho = kho;
        this.xuLyCauHinh = xuLyCauHinh;
        this.quyTac = quyTac;
    }

    /**
     * @param nguoiDung nhân viên
     * @return các đơn tăng ca của nhân viên, mới nhất trước
     */
    public List<DonTangCa> findByNguoiDung(NguoiDung nguoiDung) {
        return kho.findByNguoiDungOrderByNgayTaoDesc(nguoiDung);
    }

    /**
     * Gửi đơn tăng ca: tính số giờ (làm tròn 2 chữ số) và chụp hệ số tăng ca hiện hành từ cấu hình.
     *
     * @param nguoiDung nhân viên
     * @param f         dữ liệu form
     * @return đơn đã lưu (chờ duyệt)
     * @throws LoiNghiepVu nếu không phải nhân viên hoặc giờ kết thúc không sau giờ bắt đầu
     */
    @Transactional
    public DonTangCa tao(NguoiDung nguoiDung, BieuMauTangCa f) {
        if (!nguoiDung.phaiChamCong()) {
            throw new LoiNghiepVu("Tài khoản này không đăng ký tăng ca");
        }
        if (!f.getGioKetThuc().isAfter(f.getGioBatDau())) {
            throw new LoiNghiepVu("Giờ kết thúc phải sau giờ bắt đầu");
        }
        double soGio = Math.round(Duration.between(f.getGioBatDau(), f.getGioKetThuc()).toMinutes() / 60.0 * 100.0) / 100.0;
        DonTangCa don = new DonTangCa();
        don.setNguoiDung(nguoiDung);
        don.setNgayLam(f.getNgayLam());
        don.setGioBatDau(f.getGioBatDau());
        don.setGioKetThuc(f.getGioKetThuc());
        don.setSoGio(soGio);
        don.setHeSo(xuLyCauHinh.lay().getHeSoTangCa());
        don.setLyDo(f.getLyDo().trim());
        return kho.save(don);
    }

    /**
     * @param nguoiDuyet trưởng phòng
     * @return đơn tăng ca chờ duyệt thuộc phạm vi của trưởng phòng
     */
    public List<DonTangCa> choDuyetCua(NguoiDung nguoiDuyet) {
        return kho.findByTrangThaiOrderByNgayTaoAsc(TrangThaiDon.CHO_DUYET).stream()
                .filter(don -> quyTac.laTruongPhongCua(nguoiDuyet, don.getNguoiDung()))
                .toList();
    }

    /**
     * Duyệt hoặc từ chối đơn tăng ca.
     *
     * @param nguoiDuyet trưởng phòng
     * @param id         id đơn
     * @param dongY      true = duyệt, false = từ chối
     * @param ghiChu     ghi chú; bắt buộc khi từ chối
     * @throws LoiNghiepVu nếu không tìm thấy đơn hoặc vi phạm điều kiện duyệt
     */
    @Transactional
    public void duyet(NguoiDung nguoiDuyet, Long id, boolean dongY, String ghiChu) {
        DonTangCa o = kho.findById(id).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy đơn"));
        quyTac.kiemTraDuocDuyet(nguoiDuyet, o.getNguoiDung(), o.getTrangThai(), dongY, ghiChu);
        o.setTrangThai(dongY ? TrangThaiDon.DA_DUYET : TrangThaiDon.TU_CHOI);
        o.setNguoiDuyet(nguoiDuyet);
        o.setGhiChuDuyet(QuyTacDuyet.chuanHoaGhiChu(ghiChu));
        o.setNgayDuyet(LocalDateTime.now());
        kho.save(o);
    }
}
