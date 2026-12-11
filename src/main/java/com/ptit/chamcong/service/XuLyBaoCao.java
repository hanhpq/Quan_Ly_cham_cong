package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.*;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.*;
import com.ptit.chamcong.repository.KhoDonTangCa;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Nghiệp vụ <b>báo cáo và thống kê</b>: tổng hợp công tháng, thống kê theo phòng ban,
 * xuất file Excel bằng thư viện ngoài <b>Apache POI</b> (XSSFWorkbook).
 */
@Service
public class XuLyBaoCao {

    private final XuLyChamCong xuLyChamCong;
    private final KhoDonTangCa khoDonTangCa;

    /**
     * @param xuLyChamCong dịch vụ chấm công (lấy lịch tháng)
     * @param khoDonTangCa kho đơn tăng ca (cộng giờ tăng ca đã duyệt)
     */
    public XuLyBaoCao(XuLyChamCong xuLyChamCong, KhoDonTangCa khoDonTangCa) {
        this.xuLyChamCong = xuLyChamCong;
        this.khoDonTangCa = khoDonTangCa;
    }

    /**
     * Tổng hợp công tháng của một người: duyệt lịch tháng một lượt và đếm theo trạng thái,
     * sau đó cộng giờ tăng ca đã duyệt trong tháng.
     * <p>Tổng công = ngày đi làm + phép năm + nghỉ ốm (nghỉ không lương không được tính).
     *
     * @param nguoiDung nhân viên
     * @param ym        tháng cần tổng hợp
     * @return bảng tổng hợp tháng
     */
    public TongHopThang tongHop(NguoiDung nguoiDung, YearMonth ym) {
        int congChuan = 0, diLam = 0, lanTre = 0, lanVeSom = 0, phutTre = 0, vang = 0;
        int phepNam = 0, nghiOm = 0, khongLuong = 0;
        for (BanGhiNgay r : xuLyChamCong.getBanGhiThang(nguoiDung, ym)) {
            if (r.isNgayLamViec()) congChuan++;
            switch (r.getTrangThai()) {
                case DUNG_GIO -> diLam++;
                case DI_TRE -> {
                    diLam++;
                    lanTre++;
                    phutTre += r.getChamCong().getSoPhutTre();
                }
                case VE_SOM -> {
                    diLam++;
                    lanVeSom++;
                }
                case TRE_VA_VE_SOM -> {
                    diLam++;
                    lanTre++;
                    lanVeSom++;
                    phutTre += r.getChamCong().getSoPhutTre();
                }
                case VANG -> vang++;
                case NGHI_PHEP -> {
                    if (r.getLoaiNghi() == LoaiNghi.PHEP_NAM) phepNam++;
                    else if (r.getLoaiNghi() == LoaiNghi.NGHI_OM) nghiOm++;
                    else if (r.getLoaiNghi() == LoaiNghi.KHONG_LUONG) khongLuong++;
                }
                default -> { } // Cuối tuần, ngày lễ, chưa chấm: không cộng vào bảng tổng hợp
            }
        }

        TongHopThang s = new TongHopThang();
        s.setNguoiDung(nguoiDung);
        s.setThang(ym);
        s.setSoNgayCongChuan(congChuan);
        s.setSoNgayDiLam(diLam);
        s.setSoLanTre(lanTre);
        s.setSoLanVeSom(lanVeSom);
        s.setSoPhutTre(phutTre);
        s.setSoNgayVang(vang);
        s.setSoNgayPhepNam(phepNam);
        s.setSoNgayNghiOm(nghiOm);
        s.setSoNgayNghiKhongLuong(khongLuong);
        s.setTongCong(diLam + phepNam + nghiOm);

        double tangCa = 0;
        double tangCaQuyDoi = 0;
        for (DonTangCa o : khoDonTangCa.findByNguoiDungAndTrangThaiAndNgayLamBetween(
                nguoiDung, TrangThaiDon.DA_DUYET, ym.atDay(1), ym.atEndOfMonth())) {
            tangCa += o.getSoGio();
            tangCaQuyDoi += o.getGioQuyDoi();
        }
        s.setSoGioTangCa(lamTron2(tangCa));
        s.setSoGioTangCaQuyDoi(lamTron2(tangCaQuyDoi));
        return s;
    }

    /**
     * Tổng hợp công tháng cho nhiều người; bỏ qua tài khoản không phải chấm công (Quản lý, Quản trị).
     *
     * @param dsNguoiDung danh sách người dùng
     * @param ym          tháng
     * @return danh sách bảng tổng hợp
     */
    public List<TongHopThang> tongHop(List<NguoiDung> dsNguoiDung, YearMonth ym) {
        List<TongHopThang> danhSach = new ArrayList<>();
        for (NguoiDung u : dsNguoiDung) {
            if (u.phaiChamCong()) danhSach.add(tongHop(u, ym));
        }
        return danhSach;
    }

    /**
     * Thống kê toàn công ty theo phòng ban (số nhân viên, ngày đi làm, lần trễ, ngày vắng, ngày nghỉ, giờ tăng ca).
     * Nhân viên chưa có phòng được gom vào nhóm "Chưa phân phòng".
     *
     * @param dsNguoiDung toàn bộ người dùng
     * @param ym          tháng
     * @return thống kê công ty kèm danh sách thống kê từng phòng
     */
    public ThongKeCongTy thongKe(List<NguoiDung> dsNguoiDung, YearMonth ym) {
        ThongKeCongTy thongKe = new ThongKeCongTy();
        thongKe.setThang(ym);
        Map<String, ThongKePhongBan> theoPhongBan = new LinkedHashMap<>();
        for (TongHopThang s : tongHop(dsNguoiDung, ym)) {
            String tenPhongBan = s.getNguoiDung().getPhongBan() == null ? "Chưa phân phòng" : s.getNguoiDung().getPhongBan().getTen();
            // Lấy dòng thống kê của phòng ban; chưa có thì tạo mới
            ThongKePhongBan d = theoPhongBan.computeIfAbsent(tenPhongBan, ten -> {
                ThongKePhongBan moi = new ThongKePhongBan();
                moi.setTen(ten);
                return moi;
            });
            d.setDsNhanVien(d.getDsNhanVien() + 1);
            d.setSoNgayDiLam(d.getSoNgayDiLam() + s.getSoNgayDiLam());
            d.setSoLanTre(d.getSoLanTre() + s.getSoLanTre());
            d.setSoNgayVang(d.getSoNgayVang() + s.getSoNgayVang());
            d.setSoNgayNghi(d.getSoNgayNghi() + s.getSoNgayNghi());
            d.setSoGioTangCa(lamTron2(d.getSoGioTangCa() + s.getSoGioTangCa()));
        }
        for (ThongKePhongBan d : theoPhongBan.values()) {
            thongKe.setDsNhanVien(thongKe.getDsNhanVien() + d.getDsNhanVien());
            thongKe.setSoNgayDiLam(thongKe.getSoNgayDiLam() + d.getSoNgayDiLam());
            thongKe.setSoLanTre(thongKe.getSoLanTre() + d.getSoLanTre());
            thongKe.setSoNgayVang(thongKe.getSoNgayVang() + d.getSoNgayVang());
            thongKe.setSoNgayNghi(thongKe.getSoNgayNghi() + d.getSoNgayNghi());
            thongKe.setSoGioTangCa(lamTron2(thongKe.getSoGioTangCa() + d.getSoGioTangCa()));
        }
        thongKe.setDsPhongBan(new ArrayList<>(theoPhongBan.values()));
        return thongKe;
    }

    /**
     * Xuất bảng tổng hợp công ra file Excel (.xlsx) bằng <b>Apache POI</b>.
     * <p>Cấu trúc: dòng 1 tiêu đề, dòng 3 tiêu đề cột (in đậm, nền xám), từ dòng 4 là dữ liệu từng nhân viên.
     *
     * @param danhSach bảng tổng hợp của các nhân viên
     * @param ym       tháng báo cáo
     * @return nội dung file .xlsx dạng mảng byte (controller trả về cho trình duyệt tải xuống)
     * @throws LoiNghiepVu nếu lỗi ghi file
     */
    public byte[] xuatExcel(List<TongHopThang> danhSach, YearMonth ym) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet trangTinh = wb.createSheet("Tong hop cong " + ym.getMonthValue() + "-" + ym.getYear());

            Font chuDam = wb.createFont();
            chuDam.setBold(true);
            CellStyle tieuDe = wb.createCellStyle();
            tieuDe.setFont(chuDam);
            CellStyle tieuDeCot = wb.createCellStyle();
            tieuDeCot.setFont(chuDam);
            tieuDeCot.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            tieuDeCot.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            tieuDeCot.setAlignment(HorizontalAlignment.CENTER);
            tieuDeCot.setWrapText(true);

            Row t = trangTinh.createRow(0);
            Cell tc = t.createCell(0);
            tc.setCellValue("BẢNG TỔNG HỢP CÔNG THÁNG " + ym.getMonthValue() + "/" + ym.getYear());
            tc.setCellStyle(tieuDe);

            String[] dsCot = {"STT", "Tài khoản", "Họ tên", "Phòng ban", "Ngày công chuẩn",
                    "Số ngày đi làm", "Đi trễ (lần)", "Về sớm (lần)", "Vắng (ngày)", "Phép năm", "Nghỉ ốm",
                    "Nghỉ không lương", "Tổng công", "Giờ tăng ca", "Giờ tăng ca quy đổi"};
            Row h = trangTinh.createRow(2);
            for (int i = 0; i < dsCot.length; i++) {
                Cell c = h.createCell(i);
                c.setCellValue(dsCot[i]);
                c.setCellStyle(tieuDeCot);
            }
            int chiSoDong = 3;
            int stt = 1;
            for (TongHopThang s : danhSach) {
                Row r = trangTinh.createRow(chiSoDong++);
                NguoiDung u = s.getNguoiDung();
                r.createCell(0).setCellValue(stt++);
                r.createCell(1).setCellValue(u.getTenDangNhap());
                r.createCell(2).setCellValue(u.getHoTen());
                r.createCell(3).setCellValue(u.getPhongBan() == null ? "" : u.getPhongBan().getTen());
                r.createCell(4).setCellValue(s.getSoNgayCongChuan());
                r.createCell(5).setCellValue(s.getSoNgayDiLam());
                r.createCell(6).setCellValue(s.getSoLanTre());
                r.createCell(7).setCellValue(s.getSoLanVeSom());
                r.createCell(8).setCellValue(s.getSoNgayVang());
                r.createCell(9).setCellValue(s.getSoNgayPhepNam());
                r.createCell(10).setCellValue(s.getSoNgayNghiOm());
                r.createCell(11).setCellValue(s.getSoNgayNghiKhongLuong());
                r.createCell(12).setCellValue(s.getTongCong());
                r.createCell(13).setCellValue(s.getSoGioTangCa());
                r.createCell(14).setCellValue(s.getSoGioTangCaQuyDoi());
            }
            for (int i = 0; i < dsCot.length; i++) trangTinh.autoSizeColumn(i);
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new LoiNghiepVu("Không thể xuất file Excel: " + e.getMessage());
        }
    }

    /** Làm tròn 2 chữ số thập phân. */
    private static double lamTron2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
