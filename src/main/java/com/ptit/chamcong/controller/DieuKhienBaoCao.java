package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.TongHopThang;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyBaoCao;
import com.ptit.chamcong.service.XuLyNguoiDung;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.YearMonth;
import java.util.List;

/**
 * Controller <b>báo cáo và thống kê</b>.
 * <ul>
 *   <li>{@code GET /manager/report}: Quản lý xem báo cáo công phòng mình.</li>
 *   <li>{@code GET /admin/report}, {@code GET /admin/report/export}: Quản trị viên xem / xuất Excel toàn công ty.</li>
 *   <li>{@code GET /admin/statistics}: thống kê theo phòng ban (biểu đồ Chart.js).</li>
 * </ul>
 * Tham số {@code month} dạng yyyy-MM, bỏ trống = tháng hiện tại.
 */
@Controller
public class DieuKhienBaoCao {

    /** MIME type của file Excel .xlsx. */
    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyBaoCao xuLyBaoCao;

    /** Inject dịch vụ người dùng và báo cáo. */
    public DieuKhienBaoCao(XuLyNguoiDung xuLyNguoiDung, XuLyBaoCao xuLyBaoCao) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyBaoCao = xuLyBaoCao;
    }

    // ----- Quản lý: báo cáo phòng ban -----

    /**
     * {@code GET /manager/report}: báo cáo công tháng của nhân viên trong phòng do Quản lý phụ trách.
     *
     * @param thang tháng xem (có thể null)
     * @param model dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code report.html}
     */
    @GetMapping("/manager/report")
    public String baoCaoPhong(@RequestParam(name = "month", required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth thang,
                                Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        return napBaoCao(model, "Báo cáo công phòng ban", "/manager/report", thang, xuLyNguoiDung.timTrongPhamVi(me));
    }

    // ----- Quản trị: toàn công ty (xem và xuất Excel) -----

    /**
     * {@code GET /admin/report}: báo cáo công tháng toàn công ty, có nút xuất Excel.
     *
     * @param thang tháng xem (có thể null)
     * @param model dữ liệu gửi sang view
     * @return view {@code report.html}
     */
    @GetMapping("/admin/report")
    public String baoCaoCongTy(@RequestParam(name = "month", required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth thang,
                              Model model) {
        model.addAttribute("exportPath", "/admin/report/export");
        return napBaoCao(model, "Báo cáo tổng hợp công toàn công ty", "/admin/report", thang, xuLyNguoiDung.layTatCa());
    }

    /**
     * {@code GET /admin/report/export}: tải file Excel báo cáo công toàn công ty.
     * <p>Header Content-Disposition: attachment, tên file mã hoá UTF-8.
     *
     * @param thang tháng báo cáo (có thể null)
     * @return nội dung file .xlsx
     */
    @GetMapping("/admin/report/export")
    public ResponseEntity<byte[]> xuatBaoCaoCongTy(@RequestParam(name = "month", required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth thang) {
        YearMonth ym = thangHoacHienTai(thang);
        byte[] duLieu = xuLyBaoCao.xuatExcel(xuLyBaoCao.tongHop(xuLyNguoiDung.layTatCa(), ym), ym);
        String tenFile = "cham-cong-toan-cong-ty-" + ym + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(tenFile, StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(XLSX))
                .body(duLieu);
    }

    /**
     * {@code GET /admin/statistics}: thống kê tỉ lệ đi trễ, ngày nghỉ, giờ tăng ca theo phòng ban.
     *
     * @param thang tháng (có thể null)
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-statistics.html}
     */
    @GetMapping("/admin/statistics")
    public String thongKe(@RequestParam(name = "month", required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth thang,
                             Model model) {
        YearMonth ym = thangHoacHienTai(thang);
        model.addAttribute("month", ym);
        model.addAttribute("prevMonth", ym.minusMonths(1));
        model.addAttribute("nextMonth", ym.plusMonths(1));
        model.addAttribute("stats", xuLyBaoCao.thongKe(xuLyNguoiDung.layTatCa(), ym));
        return "admin-statistics";
    }

    // ----- Hàm hỗ trợ -----

    /**
     * Nạp dữ liệu chung cho trang báo cáo (tiêu đề, tháng trước / sau, bảng tổng hợp).
     *
     * @return tên view {@code report}
     */
    private String napBaoCao(Model model, String tieuDe, String duongDanGoc, YearMonth thang, List<NguoiDung> dsNguoiDung) {
        YearMonth ym = thangHoacHienTai(thang);
        List<TongHopThang> dsTongHop = xuLyBaoCao.tongHop(dsNguoiDung, ym);
        model.addAttribute("title", tieuDe);
        model.addAttribute("basePath", duongDanGoc);
        model.addAttribute("month", ym);
        model.addAttribute("prevMonth", ym.minusMonths(1));
        model.addAttribute("nextMonth", ym.plusMonths(1));
        model.addAttribute("summaries", dsTongHop);
        return "report";
    }

    /** @return tháng truyền vào, hoặc tháng hiện tại nếu null */
    private static YearMonth thangHoacHienTai(YearMonth thang) {
        return thang == null ? YearMonth.now() : thang;
    }
}
