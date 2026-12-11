package com.ptit.chamcong.controller;

import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.service.XuLyChamCong;
import com.ptit.chamcong.service.XuLyBaoCao;
import com.ptit.chamcong.service.XuLyNguoiDung;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.YearMonth;

/** Controller <b>lịch sử chấm công</b> của nhân viên: {@code GET /attendance?month=yyyy-MM}. */
@Controller
public class DieuKhienChamCong {

    private final XuLyNguoiDung xuLyNguoiDung;
    private final XuLyChamCong xuLyChamCong;
    private final XuLyBaoCao xuLyBaoCao;

    /** Inject dịch vụ người dùng, chấm công và báo cáo. */
    public DieuKhienChamCong(XuLyNguoiDung xuLyNguoiDung, XuLyChamCong xuLyChamCong,
                                XuLyBaoCao xuLyBaoCao) {
        this.xuLyNguoiDung = xuLyNguoiDung;
        this.xuLyChamCong = xuLyChamCong;
        this.xuLyBaoCao = xuLyBaoCao;
    }

    /**
     * Lịch chấm công theo tháng (đi trễ, về sớm, vắng, nghỉ phép, cuối tuần, ngày lễ) kèm bảng tổng hợp công cá nhân.
     * Tài khoản không phải chấm công được chuyển về trang chủ.
     *
     * @param thang tháng xem (có thể null)
     * @param model dữ liệu gửi sang view
     * @param principal người dùng đang đăng nhập (Spring Security cung cấp)
     * @return view {@code attendance.html}
     */
    @GetMapping("/attendance")
    public String lichSu(@RequestParam(name = "month", required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth thang,
                          Model model, Principal principal) {
        NguoiDung me = xuLyNguoiDung.layTheoTenDangNhap(principal.getName());
        if (!me.phaiChamCong()) return "redirect:/";
        YearMonth ym = thang == null ? YearMonth.now() : thang;
        model.addAttribute("month", ym);
        model.addAttribute("prevMonth", ym.minusMonths(1));
        model.addAttribute("nextMonth", ym.plusMonths(1));
        model.addAttribute("records", xuLyChamCong.getBanGhiThang(me, ym));
        model.addAttribute("summary", xuLyBaoCao.tongHop(me, ym));
        return "attendance";
    }
}
