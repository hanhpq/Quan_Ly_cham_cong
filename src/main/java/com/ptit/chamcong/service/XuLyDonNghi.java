package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.SoDuPhep;
import com.ptit.chamcong.dto.BieuMauDonNghi;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.*;
import com.ptit.chamcong.repository.KhoDonNghi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Nghiệp vụ <b>đơn xin nghỉ</b>: tính số dư phép năm, gửi đơn, lấy đơn chờ duyệt và duyệt / từ chối. */
@Service
public class XuLyDonNghi {

    /** Trạng thái đơn còn hiệu lực (chờ duyệt hoặc đã duyệt), dùng tính phép năm. */
    private static final List<TrangThaiDon> DANG_HIEU_LUC = List.of(TrangThaiDon.CHO_DUYET, TrangThaiDon.DA_DUYET);

    private final KhoDonNghi kho;
    private final LichLamViec lichLamViec;
    private final XuLyCauHinh xuLyCauHinh;
    private final QuyTacDuyet quyTac;

    /** Inject kho đơn nghỉ, lịch làm việc, cấu hình và quy tắc duyệt. */
    public XuLyDonNghi(KhoDonNghi kho, LichLamViec lichLamViec,
                        XuLyCauHinh xuLyCauHinh, QuyTacDuyet quyTac) {
        this.kho = kho;
        this.lichLamViec = lichLamViec;
        this.xuLyCauHinh = xuLyCauHinh;
        this.quyTac = quyTac;
    }

    /**
     * Tính quỹ phép năm trong năm: chỉ các đơn có {@code truPhepNam() == true} (đa hình) được tính.
     *
     * @param nguoiDung nhân viên
     * @param nam       năm
     * @return số ngày được hưởng / đã dùng / chờ duyệt
     */
    public SoDuPhep getSoDuPhep(NguoiDung nguoiDung, int nam) {
        int soNgayDuocHuong = xuLyCauHinh.lay().getSoNgayPhepNam();
        int daDung = 0;
        int choDuyet = 0;
        for (DonNghi l : kho.timDonTrungNgay(nguoiDung.getId(), DANG_HIEU_LUC,
                LocalDate.of(nam, 1, 1), LocalDate.of(nam, 12, 31))) {
            if (!l.truPhepNam()) continue;
            if (l.getTrangThai() == TrangThaiDon.DA_DUYET) daDung += l.getSoNgay();
            else choDuyet += l.getSoNgay();
        }
        return new SoDuPhep(soNgayDuocHuong, daDung, choDuyet);
    }

    /**
     * @param nguoiDung nhân viên
     * @return các đơn của nhân viên, mới nhất trước
     */
    public List<DonNghi> findByNguoiDung(NguoiDung nguoiDung) {
        return kho.findByNguoiDungOrderByNgayTaoDesc(nguoiDung);
    }

    /**
     * Gửi đơn xin nghỉ: đếm số ngày làm việc trong khoảng nghỉ, tạo đúng loại đơn bằng
     * {@link NhaMayDonNghi} (Factory) và lưu với trạng thái chờ duyệt.
     *
     * @param nguoiDung nhân viên gửi đơn
     * @param f         dữ liệu form
     * @return đơn vừa lưu
     * @throws LoiNghiepVu nếu không phải nhân viên, ngày kết thúc trước ngày bắt đầu, khoảng nghỉ không có ngày làm việc
     */
    @Transactional
    public DonNghi tao(NguoiDung nguoiDung, BieuMauDonNghi f) {
        if (!nguoiDung.phaiChamCong()) {
            throw new LoiNghiepVu("Tài khoản này không thể gửi đơn xin nghỉ");
        }
        LocalDate batDau = f.getNgayBatDau();
        LocalDate ketThuc = f.getNgayKetThuc();
        if (ketThuc.isBefore(batDau)) {
            throw new LoiNghiepVu("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu");
        }
        int soNgay = lichLamViec.demNgayLamViec(batDau, ketThuc);
        if (soNgay == 0) {
            throw new LoiNghiepVu("Khoảng thời gian đã chọn không có ngày làm việc nào (toàn cuối tuần/ngày lễ)");
        }
        DonNghi don = NhaMayDonNghi.tao(f.getLoaiNghi());
        don.setNguoiDung(nguoiDung);
        don.setNgayBatDau(batDau);
        don.setNgayKetThuc(ketThuc);
        don.setSoNgay(soNgay);
        don.setLyDo(f.getLyDo().trim());
        return kho.save(don);
    }

    /**
     * Các đơn đang chờ mà người này có quyền duyệt (trưởng phòng của người gửi).
     *
     * @param nguoiDuyet trưởng phòng
     * @return danh sách đơn chờ duyệt
     */
    public List<DonNghi> choDuyetCua(NguoiDung nguoiDuyet) {
        return kho.findByTrangThaiOrderByNgayTaoAsc(TrangThaiDon.CHO_DUYET).stream()
                .filter(don -> quyTac.laTruongPhongCua(nguoiDuyet, don.getNguoiDung()))
                .toList();
    }

    /**
     * Duyệt hoặc từ chối đơn nghỉ.
     *
     * @param nguoiDuyet trưởng phòng
     * @param id         id đơn
     * @param dongY      true = duyệt, false = từ chối
     * @param ghiChu     ghi chú; bắt buộc khi từ chối
     * @throws LoiNghiepVu nếu không tìm thấy đơn hoặc vi phạm điều kiện trong {@link QuyTacDuyet#kiemTraDuocDuyet}
     */
    @Transactional
    public void duyet(NguoiDung nguoiDuyet, Long id, boolean dongY, String ghiChu) {
        DonNghi l = kho.findById(id).orElseThrow(() -> new LoiNghiepVu("Không tìm thấy đơn"));
        quyTac.kiemTraDuocDuyet(nguoiDuyet, l.getNguoiDung(), l.getTrangThai(), dongY, ghiChu);
        l.setTrangThai(dongY ? TrangThaiDon.DA_DUYET : TrangThaiDon.TU_CHOI);
        l.setNguoiDuyet(nguoiDuyet);
        l.setGhiChuDuyet(QuyTacDuyet.chuanHoaGhiChu(ghiChu));
        l.setNgayDuyet(LocalDateTime.now());
        kho.save(l);
    }
}
