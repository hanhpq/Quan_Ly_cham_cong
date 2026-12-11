package com.ptit.chamcong.controller;

import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.ChamCong;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyChamCong;
import com.ptit.chamcong.service.XuLyNguoiDung;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

/** Controller <b>trang chủ</b> và thao tác <b>check-in / check-out</b>. */
@Controller
public class DieuKhienTrangChu {

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyChamCong xuLyChamCong;

    /** Inject dịch vụ người dùng và chấm công. */
    public DieuKhienTrangChu(XuLyNguoiDung xuLyNguoiDung, XuLyChamCong xuLyChamCong) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyChamCong = xuLyChamCong;
    }

    /**
     * {@code GET /}: trang chủ; với nhân viên hiển thị ca làm việc, giờ check-in / check-out và nút chấm công.
     *
     * @param model dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code home.html}
     */
    @GetMapping("/")
    public String trangChu(Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        model.addAttribute("today", LocalDate.now());
        if (me.phaiChamCong()) {
            model.addAttribute("todayInfo", xuLyChamCong.getThongTinHomNay(me));
        }
        return "home";
    }

    /**
     * {@code POST /checkin}: check-in. Kết quả (thành công / lỗi nghiệp vụ) hiển thị qua thông báo flash.
     *
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @param ra thông báo flash
     * @return chuyển hướng về trang chủ
     */
    @PostMapping("/checkin")
    public String chamVao(Principal principal, RedirectAttributes ra) {
        try {
            ChamCong a = xuLyChamCong.chamVao(xuLyNguoiDung.layTheoTenDangNhap(principal.getName()));
            ra.addFlashAttribute("success", "Check-in thành công lúc " + a.getChamVao()
                    + " (" + a.getTrangThai().getNhan() + ")");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    /**
     * {@code POST /checkout}: check-out, thông báo thời gian làm việc.
     *
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @param ra thông báo flash
     * @return chuyển hướng về trang chủ
     */
    @PostMapping("/checkout")
    public String chamRa(Principal principal, RedirectAttributes ra) {
        try {
            ChamCong a = xuLyChamCong.chamRa(xuLyNguoiDung.layTheoTenDangNhap(principal.getName()));
            ra.addFlashAttribute("success", "Check-out thành công lúc " + a.getChamRa()
                    + ". Thời gian làm việc: " + a.getThoiGianLam());
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }
}
