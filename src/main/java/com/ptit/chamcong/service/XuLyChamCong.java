package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.BieuMauDieuChinh;
import com.ptit.chamcong.dto.BanGhiNgay;
import com.ptit.chamcong.dto.ThongTinHomNay;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.*;
import com.ptit.chamcong.repository.KhoChamCong;
import com.ptit.chamcong.repository.KhoDonNghi;
import com.ptit.chamcong.repository.KhoNguoiDung;
import com.ptit.chamcong.util.TinhCong;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;

/**
 * Nghiệp vụ <b>chấm công</b>: check-in / check-out, Quản lý điều chỉnh công, dựng lịch chấm công theo tháng.
 * <p>Quy tắc chính:
 * <ul>
 *   <li>Không chấm công vào ngày lễ hoặc ngày đang nghỉ phép đã duyệt; mỗi ngày một bản ghi.</li>
 *   <li>Thứ 7, chủ nhật vẫn chấm công được, ghi chú "Làm cuối tuần", không tính vào công chuẩn.</li>
 *   <li>Ngày vắng = ngày làm việc đã qua (từ ngày vào làm), không có chấm công và không có đơn nghỉ được duyệt.</li>
 * </ul>
 */
@Service
public class XuLyChamCong {

    /** Danh sách trạng thái dùng khi tìm đơn nghỉ đã duyệt. */
    private static final List<TrangThaiDon> CHI_DA_DUYET = List.of(TrangThaiDon.DA_DUYET);

    private final KhoChamCong khoChamCong;
    private final KhoNguoiDung khoNguoiDung;
    private final KhoDonNghi khoDonNghi;
    private final XuLyNgayLe xuLyNgayLe;
    private final LichLamViec lichLamViec;
    private final XuLyCauHinh xuLyCauHinh;
    private final QuyTacDuyet quyTac;

    /** Inject các kho dữ liệu và dịch vụ phụ thuộc qua constructor (Spring tự cung cấp). */
    public XuLyChamCong(KhoChamCong khoChamCong, KhoNguoiDung khoNguoiDung,
                             KhoDonNghi khoDonNghi, XuLyNgayLe xuLyNgayLe,
                             LichLamViec lichLamViec, XuLyCauHinh xuLyCauHinh, QuyTacDuyet quyTac) {
        this.khoChamCong = khoChamCong;
        this.khoNguoiDung = khoNguoiDung;
        this.khoDonNghi = khoDonNghi;
        this.xuLyNgayLe = xuLyNgayLe;
        this.lichLamViec = lichLamViec;
        this.xuLyCauHinh = xuLyCauHinh;
        this.quyTac = quyTac;
    }

    // ---------------- Trạng thái hôm nay ----------------

    /**
     * Trạng thái chấm công hôm nay của người dùng để trang chủ quyết định hiện nút Check-in, Check-out hay thông báo.
     *
     * @param nguoiDung người dùng đang đăng nhập
     * @return thông tin hôm nay
     */
    public ThongTinHomNay getThongTinHomNay(NguoiDung nguoiDung) {
        LocalDate homNay = LocalDate.now();
        ThongTinHomNay thongTin = new ThongTinHomNay();
        ChamCong a = khoChamCong.findByNguoiDungAndNgayLam(nguoiDung, homNay).orElse(null);
        thongTin.setChamCong(a);

        String lyDoChan = lyDoKhongLamViec(nguoiDung, homNay, a != null);
        if (lyDoChan != null) {
            thongTin.setThongBao(lyDoChan);
        } else if (nguoiDung.getCaLamViec() == null) {
            thongTin.setThongBao("Bạn chưa được gán ca làm việc, hãy liên hệ Quản trị viên.");
        } else {
            thongTin.setCoTheChamVao(a == null);
            thongTin.setCoTheChamRa(a != null && a.getChamRa() == null);
        }
        return thongTin;
    }

    /**
     * Lý do không thể / không cần chấm công trong ngày.
     *
     * @param nguoiDung  người dùng
     * @param ngay       ngày xét
     * @param daCoBanGhi đã có bản ghi chấm công ngày đó chưa (đã chấm thì không chặn vì đơn nghỉ)
     * @return thông điệp lý do, hoặc null nếu là ngày làm việc bình thường
     */
    private String lyDoKhongLamViec(NguoiDung nguoiDung, LocalDate ngay, boolean daCoBanGhi) {
        Map<LocalDate, String> dsNgayLe = xuLyNgayLe.getDsNgayLe(ngay, ngay);
        if (dsNgayLe.containsKey(ngay)) return "Hôm nay là ngày lễ: " + dsNgayLe.get(ngay) + ". Không cần chấm công.";
        if (!daCoBanGhi && isDangNghiDaDuyet(nguoiDung, ngay)) return "Hôm nay bạn đang nghỉ phép đã được duyệt.";
        return null;
    }

    /** @return true nếu người dùng có đơn nghỉ đã duyệt bao phủ ngày đó */
    private boolean isDangNghiDaDuyet(NguoiDung nguoiDung, LocalDate ngay) {
        return !khoDonNghi.timDonTrungNgay(nguoiDung.getId(), CHI_DA_DUYET, ngay, ngay).isEmpty();
    }

    // ---------------- Check-in / Check-out ----------------

    /**
     * <b>Check-in</b>: ghi giờ vào (làm tròn phút) và tính trạng thái đúng giờ / đi trễ theo ca.
     *
     * @param nguoiDung nhân viên đang đăng nhập
     * @return bản ghi chấm công vừa lưu
     * @throws LoiNghiepVu nếu không phải nhân viên, ngày lễ, đang nghỉ phép, đã check-in hoặc chưa gán ca
     */
    @Transactional
    public ChamCong chamVao(NguoiDung nguoiDung) {
        batBuocChamCong(nguoiDung);
        LocalDate homNay = LocalDate.now();
        LocalTime bayGio = LocalTime.now().withSecond(0).withNano(0);

        String lyDoChan = lyDoKhongLamViec(nguoiDung, homNay, false);
        if (lyDoChan != null) throw new LoiNghiepVu(lyDoChan);
        if (khoChamCong.findByNguoiDungAndNgayLam(nguoiDung, homNay).isPresent()) {
            throw new LoiNghiepVu("Hôm nay bạn đã check-in rồi");
        }

        CaLamViec caLamViec = layCaBatBuoc(nguoiDung);
        ChamCong a = new ChamCong(nguoiDung, homNay);
        a.setChamVao(bayGio);
        a.apDungKetQua(TinhCong.tinh(caLamViec, bayGio, null, soPhutChoPhep()));
        return khoChamCong.save(a);
    }

    /**
     * <b>Check-out</b>: ghi giờ ra, tính lại về sớm và số phút làm việc (trừ nghỉ trưa).
     *
     * @param nguoiDung nhân viên đang đăng nhập
     * @return bản ghi chấm công đã cập nhật
     * @throws LoiNghiepVu nếu chưa check-in hoặc đã check-out
     */
    @Transactional
    public ChamCong chamRa(NguoiDung nguoiDung) {
        batBuocChamCong(nguoiDung);
        LocalDate homNay = LocalDate.now();
        ChamCong a = khoChamCong.findByNguoiDungAndNgayLam(nguoiDung, homNay)
                .orElseThrow(() -> new LoiNghiepVu("Bạn chưa check-in hôm nay"));
        if (a.getChamRa() != null) {
            throw new LoiNghiepVu("Hôm nay bạn đã check-out rồi");
        }

        LocalTime bayGio = LocalTime.now().withSecond(0).withNano(0);
        if (bayGio.isBefore(a.getChamVao())) bayGio = a.getChamVao();
        a.setChamRa(bayGio);
        a.apDungKetQua(TinhCong.tinh(layCaBatBuoc(nguoiDung), a.getChamVao(), bayGio, soPhutChoPhep()));
        return khoChamCong.save(a);
    }

    // ---------------- Quản lý điều chỉnh / bổ sung công ----------------

    /**
     * Quản lý <b>điều chỉnh / bổ sung công</b> cho nhân viên phòng mình (khi nhân viên quên chấm).
     * <p>Ngày đã có bản ghi thì sửa, chưa có thì tạo mới; bản ghi được đánh dấu đã điều chỉnh, ghi chú tên người điều chỉnh và lý do.
     *
     * @param nguoiThucHien trưởng phòng
     * @param f             dữ liệu form điều chỉnh
     * @return bản ghi đã lưu
     * @throws LoiNghiepVu nếu không có quyền, ngày tương lai, ngày lễ, giờ ra không sau giờ vào
     */
    @Transactional
    public ChamCong dieuChinh(NguoiDung nguoiThucHien, BieuMauDieuChinh f) {
        NguoiDung nguoiDuocChon = khoNguoiDung.findById(f.getMaNguoiDung())
                .orElseThrow(() -> new LoiNghiepVu("Không tìm thấy nhân viên"));
        if (!quyTac.laTruongPhongCua(nguoiThucHien, nguoiDuocChon)) {
            throw new LoiNghiepVu("Bạn không có quyền điều chỉnh công của nhân viên này");
        }
        LocalDate ngay = f.getNgayLam();
        if (ngay.isAfter(LocalDate.now())) {
            throw new LoiNghiepVu("Không thể điều chỉnh công cho ngày trong tương lai");
        }
        if (xuLyNgayLe.isNgayLe(ngay)) {
            throw new LoiNghiepVu("Ngày được chọn là ngày lễ");
        }
        if (f.getChamRa() != null && !f.getChamRa().isAfter(f.getChamVao())) {
            throw new LoiNghiepVu("Giờ ra phải sau giờ vào");
        }
        CaLamViec caLamViec = layCaBatBuoc(nguoiDuocChon);
        // Đã có dòng chấm công ngày đó thì sửa, chưa có thì tạo mới
        ChamCong a = khoChamCong.findByNguoiDungAndNgayLam(nguoiDuocChon, ngay)
                .orElseGet(() -> new ChamCong(nguoiDuocChon, ngay));
        a.setChamVao(f.getChamVao());
        a.setChamRa(f.getChamRa());
        a.setDaDieuChinh(true);
        String ghiChu = "Điều chỉnh bởi " + nguoiThucHien.getHoTen() + ": " + f.getGhiChu().trim();
        a.setGhiChu(ghiChu.length() > 255 ? ghiChu.substring(0, 255) : ghiChu);
        a.apDungKetQua(TinhCong.tinh(caLamViec, f.getChamVao(), f.getChamRa(), soPhutChoPhep()));
        return khoChamCong.save(a);
    }

    // ---------------- Lịch chấm công theo tháng / theo ngày ----------------

    /**
     * Lịch chấm công cả tháng của một người, mỗi ngày một {@link BanGhiNgay}.
     *
     * @param nguoiDung nhân viên
     * @param ym        tháng
     * @return danh sách theo ngày; rỗng nếu tài khoản không phải chấm công
     */
    public List<BanGhiNgay> getBanGhiThang(NguoiDung nguoiDung, YearMonth ym) {
        return getBanGhiKhoang(nguoiDung, ym.atDay(1), ym.atEndOfMonth());
    }

    /**
     * Dựng lịch chấm công cho khoảng ngày [ngayDau, ngayCuoi] (dùng chung cho xem theo tháng và theo một ngày).
     * <p>Tối ưu: chỉ truy vấn CSDL 3 lần cho cả khoảng (ngày lễ, bản ghi chấm công, đơn nghỉ đã duyệt)
     * rồi xử lý trong bộ nhớ. Thứ tự ưu tiên trạng thái mỗi ngày: ngày lễ, có chấm công, cuối tuần,
     * nghỉ phép đã duyệt, vắng (ngày đã qua), chưa chấm.
     *
     * @param nguoiDung nhân viên
     * @param ngayDau   ngày đầu
     * @param ngayCuoi  ngày cuối
     * @return danh sách theo ngày
     */
    private List<BanGhiNgay> getBanGhiKhoang(NguoiDung nguoiDung, LocalDate ngayDau, LocalDate ngayCuoi) {
        if (!nguoiDung.phaiChamCong()) return List.of();
        LocalDate homNay = LocalDate.now();
        Map<LocalDate, String> dsNgayLe = xuLyNgayLe.getDsNgayLe(ngayDau, ngayCuoi);
        Map<LocalDate, ChamCong> dsBanGhi = new HashMap<>();
        for (ChamCong banGhi : khoChamCong.findByNguoiDungAndNgayLamBetween(nguoiDung, ngayDau, ngayCuoi)) {
            dsBanGhi.put(banGhi.getNgayLam(), banGhi);
        }
        List<DonNghi> dsDonNghi = khoDonNghi.timDonTrungNgay(nguoiDung.getId(), CHI_DA_DUYET, ngayDau, ngayCuoi);

        List<BanGhiNgay> ketQua = new ArrayList<>();
        for (LocalDate d = ngayDau; !d.isAfter(ngayCuoi); d = d.plusDays(1)) {
            ChamCong a = dsBanGhi.get(d);
            if (dsNgayLe.containsKey(d)) {
                ketQua.add(new BanGhiNgay(d, a, TrangThaiChamCong.NGAY_LE, dsNgayLe.get(d), false, null));
            } else if (a != null) {
                // Có chấm công thì tính công, kể cả thứ 7 / chủ nhật.
                // Ngày cuối tuần không cộng vào số ngày công chuẩn (ngayLamViec = false).
                boolean cuoiTuan = lichLamViec.isCuoiTuan(d);
                ketQua.add(new BanGhiNgay(d, a, a.getTrangThai(), ghiChuChamCong(a, cuoiTuan), !cuoiTuan, null));
            } else if (lichLamViec.isCuoiTuan(d)) {
                ketQua.add(new BanGhiNgay(d, null, TrangThaiChamCong.CUOI_TUAN, "", false, null));
            } else {
                DonNghi donNghi = timDonPhuNgay(dsDonNghi, d);
                if (donNghi != null) {
                    ketQua.add(new BanGhiNgay(d, null, TrangThaiChamCong.NGHI_PHEP,
                            donNghi.getLoaiNghi().getNhan(), true, donNghi.getLoaiNghi()));
                } else if (d.isBefore(homNay) && !isTruocNgayVaoLam(nguoiDung, d)) {
                    ketQua.add(new BanGhiNgay(d, null, TrangThaiChamCong.VANG, "", true, null));
                } else {
                    ketQua.add(new BanGhiNgay(d, null, TrangThaiChamCong.CHUA_CHAM,
                            d.equals(homNay) ? "Chưa chấm công" : "", true, null));
                }
            }
        }
        return ketQua;
    }

    /**
     * Ghi chú cho ngày có chấm công: "Làm cuối tuần" và/hoặc "đã điều chỉnh".
     *
     * @param a        bản ghi chấm công
     * @param cuoiTuan ngày đó có phải cuối tuần
     * @return ghi chú (có thể rỗng)
     */
    private String ghiChuChamCong(ChamCong a, boolean cuoiTuan) {
        if (!a.isDaDieuChinh()) return cuoiTuan ? "Làm cuối tuần" : "";
        return cuoiTuan ? "Làm cuối tuần, đã điều chỉnh" : "Đã điều chỉnh";
    }

    /**
     * Trạng thái chấm công của một người trong một ngày (trang chấm công phòng ban của Quản lý).
     * <p>Tối ưu: chỉ dựng lịch cho đúng một ngày thay vì cả tháng như trước, kết quả không đổi.
     *
     * @param nguoiDung nhân viên
     * @param ngay      ngày
     * @return bản ghi ngày, hoặc null nếu tài khoản không phải chấm công
     */
    public BanGhiNgay getBanGhiNgay(NguoiDung nguoiDung, LocalDate ngay) {
        List<BanGhiNgay> ketQua = getBanGhiKhoang(nguoiDung, ngay, ngay);
        return ketQua.isEmpty() ? null : ketQua.get(0);
    }

    /**
     * Tìm bản ghi chấm công gốc của một người trong một ngày (điền sẵn form điều chỉnh).
     *
     * @param nguoiDung nhân viên
     * @param ngay      ngày
     * @return bản ghi hoặc Optional rỗng
     */
    public Optional<ChamCong> tim(NguoiDung nguoiDung, LocalDate ngay) {
        return khoChamCong.findByNguoiDungAndNgayLam(nguoiDung, ngay);
    }

    // ---------------- Hàm hỗ trợ ----------------

    /** @return đơn nghỉ đầu tiên bao phủ ngày d, hoặc null */
    private DonNghi timDonPhuNgay(List<DonNghi> dsDonNghi, LocalDate d) {
        for (DonNghi l : dsDonNghi) {
            if (l.baoGom(d)) return l;
        }
        return null;
    }

    /** @return true nếu ngày d trước ngày vào làm (không tính vắng) */
    private boolean isTruocNgayVaoLam(NguoiDung nguoiDung, LocalDate d) {
        return nguoiDung.getNgayVaoLam() != null && d.isBefore(nguoiDung.getNgayVaoLam());
    }

    /** @throws LoiNghiepVu nếu tài khoản không phải chấm công */
    private void batBuocChamCong(NguoiDung nguoiDung) {
        if (!nguoiDung.phaiChamCong()) {
            throw new LoiNghiepVu("Tài khoản này không phải chấm công");
        }
    }

    /**
     * @return ca làm việc của nhân viên
     * @throws LoiNghiepVu nếu chưa được gán ca
     */
    private CaLamViec layCaBatBuoc(NguoiDung nguoiDung) {
        if (nguoiDung.getCaLamViec() == null) {
            throw new LoiNghiepVu("Nhân viên chưa được gán ca làm việc");
        }
        return nguoiDung.getCaLamViec();
    }

    /** @return số phút đi trễ cho phép theo cấu hình hiện tại */
    private int soPhutChoPhep() {
        return xuLyCauHinh.lay().getSoPhutTreChoPhep();
    }
}
