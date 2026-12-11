package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.BieuMauDonNghi;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.LoaiNghi;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyDonNghi;
import com.ptit.chamcong.service.XuLyNguoiDung;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

/**
 * Controller <b>đơn xin nghỉ</b> của nhân viên: {@code GET /leave}, {@code GET /leave/new}, {@code POST /leave}.
 */
@Controller
@RequestMapping("/leave")
public class DieuKhienDonNghi {

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyDonNghi xuLyDonNghi;

    /** Inject dịch vụ người dùng và đơn nghỉ. */
    public DieuKhienDonNghi(XuLyNguoiDung xuLyNguoiDung, XuLyDonNghi xuLyDonNghi) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyDonNghi = xuLyDonNghi;
    }

    /**
     * {@code GET /leave}: danh sách đơn của tôi và số dư phép năm.
     *
     * @param model dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code leave-list.html}
     */
    @GetMapping
    public String danhSach(Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!me.phaiChamCong()) return "redirect:/";
        model.addAttribute("requests", xuLyDonNghi.findByNguoiDung(me));
        model.addAttribute("balance", xuLyDonNghi.getSoDuPhep(me, LocalDate.now().getYear()));
        return "leave-list";
    }

    /**
     * {@code GET /leave/new}: form gửi đơn mới.
     *
     * @param model dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code leave-form.html}
     */
    @GetMapping("/new")
    public String formMoi(Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!me.phaiChamCong()) return "redirect:/";
        model.addAttribute("leaveForm", new BieuMauDonNghi());
        napDanhSach(model, me);
        return "leave-form";
    }

    /**
     * {@code POST /leave}: gửi đơn xin nghỉ.
     *
     * @param bieuMau dữ liệu form (đã kiểm tra @Valid)
     * @param ketQua  kết quả kiểm tra
     * @param model   dữ liệu gửi lại view khi lỗi
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @param ra      thông báo flash
     * @return chuyển hướng về {@code /leave} khi thành công, hoặc form kèm lỗi
     */
    @PostMapping
    public String tao(@Valid @ModelAttribute("leaveForm") BieuMauDonNghi bieuMau, BindingResult ketQua,
                         Model model, Principal principal, RedirectAttributes ra) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!ketQua.hasErrors()) {
            try {
                xuLyDonNghi.tao(me, bieuMau);
                ra.addFlashAttribute("success", "Đã gửi đơn xin nghỉ, vui lòng chờ duyệt");
                return "redirect:/leave";
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        napDanhSach(model, me);
        return "leave-form";
    }

    /** Nạp danh sách loại nghỉ và số dư phép năm vào model. */
    private void napDanhSach(Model model, NguoiDung me) {
        model.addAttribute("leaveTypes", LoaiNghi.values());
        model.addAttribute("balance", xuLyDonNghi.getSoDuPhep(me, LocalDate.now().getYear()));
    }
}
