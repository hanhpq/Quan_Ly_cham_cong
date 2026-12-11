package com.ptit.chamcong.controller;

import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyDonNghi;
import com.ptit.chamcong.service.XuLyTangCa;
import com.ptit.chamcong.service.XuLyNguoiDung;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.Optional;

/**
 * {@code @ControllerAdvice}: chạy trước mọi controller, đưa người dùng đang đăng nhập ({@code me})
 * và số đơn chờ duyệt ({@code pendingCount}, chỉ với Quản lý) vào model của mọi trang (thanh menu dùng).
 */
@ControllerAdvice
public class DuLieuChung {

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyDonNghi xuLyDonNghi;
    private final XuLyTangCa xuLyTangCa;

    /** Inject dịch vụ người dùng, đơn nghỉ, tăng ca. */
    public DuLieuChung(XuLyNguoiDung xuLyNguoiDung, XuLyDonNghi xuLyDonNghi, XuLyTangCa xuLyTangCa) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyDonNghi = xuLyDonNghi;
        this.xuLyTangCa = xuLyTangCa;
    }

    /**
     * Thêm dữ liệu chung vào model; bỏ qua khi chưa đăng nhập.
     *
     * @param model     model của request hiện tại
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     */
    @ModelAttribute
    public void themDuLieuChung(Model model, Principal principal) {
        if (principal == null) return;
        Optional<NguoiDung> ketQua = xuLyNguoiDung.timTheoTenDangNhap(principal.getName());
        if (ketQua.isEmpty()) return;
        NguoiDung me = ketQua.get();
        model.addAttribute("me", me);
        if (me.isQuanLy()) {
            model.addAttribute("pendingCount",
                    xuLyDonNghi.choDuyetCua(me).size() + xuLyTangCa.choDuyetCua(me).size());
        }
    }
}
