package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.BieuMauTaiKhoan;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.model.VaiTro;
import com.ptit.chamcong.service.XuLyPhongBan;
import com.ptit.chamcong.service.XuLyCaLamViec;
import com.ptit.chamcong.service.XuLyNguoiDung;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Controller <b>quản lý tài khoản và phân quyền</b> của Quản trị viên ({@code /admin/users/**}). */
@Controller
@RequestMapping("/admin/users")
public class DieuKhienTaiKhoan {

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyPhongBan xuLyPhongBan;
    private final XuLyCaLamViec xuLyCaLamViec;

    /** Inject dịch vụ người dùng, phòng ban, ca làm việc. */
    public DieuKhienTaiKhoan(XuLyNguoiDung xuLyNguoiDung, XuLyPhongBan xuLyPhongBan, XuLyCaLamViec xuLyCaLamViec) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyPhongBan = xuLyPhongBan;
        this.xuLyCaLamViec = xuLyCaLamViec;
    }

    /**
     * {@code GET /admin/users}: danh sách tài khoản.
     *
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-users.html}
     */
    @GetMapping
    public String danhSach(Model model) {
        model.addAttribute("users", xuLyNguoiDung.layTatCa());
        return "admin-users";
    }

    /**
     * {@code GET /admin/users/new}: form tạo tài khoản.
     *
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-user-form.html}
     */
    @GetMapping("/new")
    public String formMoi(Model model) {
        model.addAttribute("form", new BieuMauTaiKhoan());
        napDanhSach(model);
        return "admin-user-form";
    }

    /**
     * {@code GET /admin/users/{id}/edit}: form sửa tài khoản.
     *
     * @param id    id tài khoản
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-user-form.html}
     */
    @GetMapping("/{id}/edit")
    public String maSua(@PathVariable Long id, Model model) {
        model.addAttribute("form", xuLyNguoiDung.sangBieuMau(xuLyNguoiDung.layTheoMa(id)));
        napDanhSach(model);
        return "admin-user-form";
    }

    /**
     * {@code POST /admin/users}: tạo mới (id null) hoặc cập nhật tài khoản.
     *
     * @return chuyển hướng về danh sách khi thành công, hoặc form kèm lỗi
     */
    @PostMapping
    public String luu(@Valid @ModelAttribute("form") BieuMauTaiKhoan bieuMau, BindingResult ketQua,
                       Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                if (bieuMau.getId() == null) {
                    xuLyNguoiDung.tao(bieuMau);
                    ra.addFlashAttribute("success", "Đã tạo tài khoản " + bieuMau.getTenDangNhap());
                } else {
                    xuLyNguoiDung.capNhat(bieuMau);
                    ra.addFlashAttribute("success", "Đã cập nhật tài khoản " + bieuMau.getTenDangNhap());
                }
                return "redirect:/admin/users";
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        napDanhSach(model);
        return "admin-user-form";
    }

    /**
     * {@code POST /admin/users/{id}/toggle}: khoá / mở khoá tài khoản.
     *
     * @param id id tài khoản
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @param ra thông báo flash
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/{id}/toggle")
    public String doiTrangThai(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            NguoiDung nguoiThucHien = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
            xuLyNguoiDung.doiKhoa(id, nguoiThucHien);
            ra.addFlashAttribute("success", "Đã thay đổi trạng thái tài khoản");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    /** Nạp danh sách phòng ban, ca làm việc và vai trò cho các ô chọn của form. */
    private void napDanhSach(Model model) {
        model.addAttribute("departments", xuLyPhongBan.layTatCa());
        model.addAttribute("shifts", xuLyCaLamViec.layTatCa());
        model.addAttribute("userTypes", VaiTro.values());
    }
}
