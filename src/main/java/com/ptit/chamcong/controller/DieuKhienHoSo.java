package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.BieuMauMatKhau;
import com.ptit.chamcong.dto.BieuMauHoSo;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyNguoiDung;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Controller <b>hồ sơ cá nhân</b>: xem / cập nhật thông tin và đổi mật khẩu (mọi vai trò). */
@Controller
public class DieuKhienHoSo {

    private final XuLyNguoiDung xuLyNguoiDung;

    /** @param xuLyNguoiDung dịch vụ người dùng */
    public DieuKhienHoSo(XuLyNguoiDung xuLyNguoiDung) {
        this.xuLyNguoiDung = xuLyNguoiDung;
    }

    /**
     * {@code GET /profile}: form thông tin cá nhân và form đổi mật khẩu.
     *
     * @param model dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code profile.html}
     */
    @GetMapping("/profile")
    public String hoSo(Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        BieuMauHoSo f = new BieuMauHoSo();
        f.setHoTen(me.getHoTen());
        f.setEmail(me.getEmail());
        f.setSoDienThoai(me.getSoDienThoai());
        model.addAttribute("profileForm", f);
        model.addAttribute("passwordForm", new BieuMauMatKhau());
        return "profile";
    }

    /**
     * {@code POST /profile}: cập nhật họ tên, email, số điện thoại.
     *
     * @return chuyển hướng khi thành công, hoặc form kèm lỗi
     */
    @PostMapping("/profile")
    public String capNhatHoSo(@Valid @ModelAttribute("profileForm") BieuMauHoSo bieuMau, BindingResult ketQua,
                                Model model, Principal principal, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                xuLyNguoiDung.capNhatHoSo(xuLyNguoiDung.layTheoTenDangNhap(principal.getName()), bieuMau);
                ra.addFlashAttribute("success", "Đã cập nhật thông tin cá nhân");
                return "redirect:/profile";
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("passwordForm", new BieuMauMatKhau());
        return "profile";
    }

    /**
     * {@code POST /profile/password}: đổi mật khẩu.
     *
     * @return chuyển hướng về {@code /profile} kèm thông báo thành công / lỗi
     */
    @PostMapping("/profile/password")
    public String doiMatKhau(@ModelAttribute("passwordForm") BieuMauMatKhau bieuMau,
                                 Principal principal, RedirectAttributes ra) {
        try {
            xuLyNguoiDung.doiMatKhau(xuLyNguoiDung.layTheoTenDangNhap(principal.getName()), bieuMau);
            ra.addFlashAttribute("success", "Đã đổi mật khẩu");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
