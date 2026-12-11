package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.BieuMauDieuChinh;
import com.ptit.chamcong.dto.DongNhanVienPhong;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.ChamCong;
import com.ptit.chamcong.model.TrangThaiChamCong;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyChamCong;
import com.ptit.chamcong.service.XuLyDonNghi;
import com.ptit.chamcong.service.XuLyTangCa;
import com.ptit.chamcong.service.XuLyNguoiDung;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller chức năng của <b>Quản lý (Trưởng phòng)</b> với nhân viên phòng mình (URL {@code /manager/**},
 * chỉ ROLE_QUAN_LY): xem chấm công theo ngày, duyệt đơn, điều chỉnh công.
 */
@Controller
@RequestMapping("/manager")
public class DieuKhienQuanLy {

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyChamCong xuLyChamCong;
    private final XuLyDonNghi xuLyDonNghi;
    private final XuLyTangCa xuLyTangCa;

    /** Inject các dịch vụ người dùng, chấm công, đơn nghỉ, tăng ca. */
    public DieuKhienQuanLy(XuLyNguoiDung xuLyNguoiDung, XuLyChamCong xuLyChamCong,
                             XuLyDonNghi xuLyDonNghi, XuLyTangCa xuLyTangCa) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyChamCong = xuLyChamCong;
        this.xuLyDonNghi = xuLyDonNghi;
        this.xuLyTangCa = xuLyTangCa;
    }

    // ---------- Chấm công của phòng ban theo ngày ----------

    /**
     * {@code GET /manager/team?date=yyyy-MM-dd}: bảng chấm công của nhân viên trong phòng theo ngày,
     * kèm số người đi làm, đi trễ, vắng, nghỉ phép.
     *
     * @param ngay  ngày xem (null = hôm nay)
     * @param model dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code manager-team.html}
     */
    @GetMapping("/team")
    public String nhanVienPhong(@RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                       Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        LocalDate d = ngay == null ? LocalDate.now() : ngay;
        List<DongNhanVienPhong> dsDong = new ArrayList<>();
        int diLam = 0, tre = 0, vang = 0, nghiPhep = 0;
        for (NguoiDung u : xuLyNguoiDung.timTrongPhamVi(me)) {
            DongNhanVienPhong dong = new DongNhanVienPhong(u, xuLyChamCong.getBanGhiNgay(u, d));
            dsDong.add(dong);
            TrangThaiChamCong s = dong.getBanGhi().getTrangThai();
            if (s == TrangThaiChamCong.DUNG_GIO || s == TrangThaiChamCong.VE_SOM) {
                diLam++;
            } else if (s == TrangThaiChamCong.DI_TRE || s == TrangThaiChamCong.TRE_VA_VE_SOM) {
                diLam++;
                tre++;
            } else if (s == TrangThaiChamCong.VANG) {
                vang++;
            } else if (s == TrangThaiChamCong.NGHI_PHEP) {
                nghiPhep++;
            }
        }
        model.addAttribute("date", d);
        model.addAttribute("prevDate", d.minusDays(1));
        model.addAttribute("nextDate", d.plusDays(1));
        model.addAttribute("rows", dsDong);
        model.addAttribute("presentCount", diLam);
        model.addAttribute("lateCount", tre);
        model.addAttribute("absentCount", vang);
        model.addAttribute("leaveCount", nghiPhep);
        return "manager-team";
    }

    // ---------- Duyệt đơn ----------

    /**
     * {@code GET /manager/approvals}: đơn nghỉ và đơn tăng ca đang chờ trưởng phòng duyệt.
     *
     * @return view {@code manager-approvals.html}
     */
    @GetMapping("/approvals")
    public String danhSachDuyet(Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        model.addAttribute("leaves", xuLyDonNghi.choDuyetCua(me));
        model.addAttribute("overtimes", xuLyTangCa.choDuyetCua(me));
        return "manager-approvals";
    }

    /**
     * {@code POST /manager/leave/{id}/review}: duyệt (decision=approve) hoặc từ chối đơn nghỉ.
     *
     * @param id        id đơn
     * @param quyetDinh "approve" hoặc "reject"
     * @param ghiChu    ghi chú / lý do từ chối
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @param ra        thông báo flash
     * @return chuyển hướng về trang duyệt đơn
     */
    @PostMapping("/leave/{id}/review")
    public String duyetDonNghi(@PathVariable Long id, @RequestParam("decision") String quyetDinh,
                              @RequestParam(name = "note", required = false) String ghiChu,
                              Principal principal, RedirectAttributes ra) {
        try {
            boolean dongY = "approve".equals(quyetDinh);
            xuLyDonNghi.duyet(xuLyNguoiDung.layTheoTenDangNhap(principal.getName()), id, dongY, ghiChu);
            ra.addFlashAttribute("success", dongY ? "Đã duyệt đơn nghỉ" : "Đã từ chối đơn nghỉ");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/manager/approvals";
    }

    /**
     * {@code POST /manager/overtime/{id}/review}: duyệt hoặc từ chối đơn tăng ca.
     *
     * @param id        id đơn
     * @param quyetDinh "approve" hoặc "reject"
     * @param ghiChu    ghi chú / lý do từ chối
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @param ra        thông báo flash
     * @return chuyển hướng về trang duyệt đơn
     */
    @PostMapping("/overtime/{id}/review")
    public String duyetDonTangCa(@PathVariable Long id, @RequestParam("decision") String quyetDinh,
                                 @RequestParam(name = "note", required = false) String ghiChu,
                                 Principal principal, RedirectAttributes ra) {
        try {
            boolean dongY = "approve".equals(quyetDinh);
            xuLyTangCa.duyet(xuLyNguoiDung.layTheoTenDangNhap(principal.getName()), id, dongY, ghiChu);
            ra.addFlashAttribute("success", dongY ? "Đã duyệt đơn tăng ca" : "Đã từ chối đơn tăng ca");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/manager/approvals";
    }

    // ---------- Điều chỉnh / bổ sung công ----------

    /**
     * {@code GET /manager/adjust?userId=&date=}: form điều chỉnh công; nếu ngày đó đã có chấm công thì điền sẵn giờ cũ.
     *
     * @param maNguoiDung id nhân viên (có thể null)
     * @param ngay        ngày cần điều chỉnh (null = hôm nay)
     * @param model       dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code manager-adjust.html}
     */
    @GetMapping("/adjust")
    public String formDieuChinh(@RequestParam(name = "userId", required = false) Long maNguoiDung,
                             @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                             Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        BieuMauDieuChinh bieuMau = new BieuMauDieuChinh();
        bieuMau.setMaNguoiDung(maNguoiDung);
        bieuMau.setNgayLam(ngay == null ? LocalDate.now() : ngay);
        if (maNguoiDung != null) {
            // Ngày đó đã có chấm công thì điền sẵn giờ vào / giờ ra cũ vào form
            Optional<ChamCong> banGhiCu = xuLyChamCong.tim(xuLyNguoiDung.layTheoMa(maNguoiDung), bieuMau.getNgayLam());
            if (banGhiCu.isPresent()) {
                bieuMau.setChamVao(banGhiCu.get().getChamVao());
                bieuMau.setChamRa(banGhiCu.get().getChamRa());
            }
        }
        model.addAttribute("form", bieuMau);
        model.addAttribute("employees", xuLyNguoiDung.timTrongPhamVi(me));
        return "manager-adjust";
    }

    /**
     * {@code POST /manager/adjust}: lưu điều chỉnh / bổ sung công.
     *
     * @return chuyển hướng về bảng chấm công ngày đó, hoặc form kèm lỗi
     */
    @PostMapping("/adjust")
    public String dieuChinh(@Valid @ModelAttribute("form") BieuMauDieuChinh bieuMau, BindingResult ketQua,
                         Model model, Principal principal, RedirectAttributes ra) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!ketQua.hasErrors()) {
            try {
                ChamCong a = xuLyChamCong.dieuChinh(me, bieuMau);
                ra.addFlashAttribute("success", "Đã cập nhật công ngày " + a.getNgayLam() + " cho "
                        + a.getNguoiDung().getHoTen());
                return "redirect:/manager/team?date=" + bieuMau.getNgayLam();
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("employees", xuLyNguoiDung.timTrongPhamVi(me));
        return "manager-adjust";
    }
}
