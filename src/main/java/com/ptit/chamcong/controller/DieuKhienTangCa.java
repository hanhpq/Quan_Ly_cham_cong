package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.BieuMauTangCa;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyTangCa;
import com.ptit.chamcong.service.XuLyNguoiDung;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Controller <b>đăng ký tăng ca</b> của nhân viên: {@code GET /overtime}, {@code GET /overtime/new}, {@code POST /overtime}.
 */
@Controller
@RequestMapping("/overtime")
public class DieuKhienTangCa {

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyTangCa xuLyTangCa;

    /** Inject dịch vụ người dùng và tăng ca. */
    public DieuKhienTangCa(XuLyNguoiDung xuLyNguoiDung, XuLyTangCa xuLyTangCa) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyTangCa = xuLyTangCa;
    }

    /**
     * {@code GET /overtime}: danh sách đơn tăng ca của tôi.
     *
     * @return view {@code overtime-list.html}
     */
    @GetMapping
    public String danhSach(Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!me.phaiChamCong()) return "redirect:/";
        model.addAttribute("requests", xuLyTangCa.findByNguoiDung(me));
        return "overtime-list";
    }

    /**
     * {@code GET /overtime/new}: form đăng ký tăng ca.
     *
     * @return view {@code overtime-form.html}
     */
    @GetMapping("/new")
    public String formMoi(Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!me.phaiChamCong()) return "redirect:/";
        model.addAttribute("overtimeForm", new BieuMauTangCa());
        return "overtime-form";
    }

    /**
     * {@code POST /overtime}: gửi đơn tăng ca.
     *
     * @return chuyển hướng về {@code /overtime} khi thành công, hoặc form kèm lỗi
     */
    @PostMapping
    public String tao(@Valid @ModelAttribute("overtimeForm") BieuMauTangCa bieuMau, BindingResult ketQua,
                         Model model, Principal principal, RedirectAttributes ra) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!ketQua.hasErrors()) {
            try {
                xuLyTangCa.tao(me, bieuMau);
                ra.addFlashAttribute("success", "Đã gửi đơn đăng ký tăng ca, vui lòng chờ duyệt");
                return "redirect:/overtime";
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "overtime-form";
    }
}
