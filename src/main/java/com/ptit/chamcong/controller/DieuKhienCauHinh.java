package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.BieuMauCauHinh;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.service.XuLyCauHinh;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Controller <b>cấu hình quy định</b> của Quản trị viên: {@code GET/POST /admin/config}. */
@Controller
@RequestMapping("/admin/config")
public class DieuKhienCauHinh {

    private final XuLyCauHinh xuLyCauHinh;

    /** @param xuLyCauHinh dịch vụ cấu hình */
    public DieuKhienCauHinh(XuLyCauHinh xuLyCauHinh) {
        this.xuLyCauHinh = xuLyCauHinh;
    }

    /**
     * {@code GET /admin/config}: hiển thị form cấu hình với giá trị hiện tại.
     *
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-config.html}
     */
    @GetMapping
    public String bieuMau(Model model) {
        model.addAttribute("form", xuLyCauHinh.sangBieuMau());
        return "admin-config";
    }

    /**
     * {@code POST /admin/config}: lưu cấu hình. Thành công thì chuyển hướng (mẫu Post/Redirect/Get) kèm thông báo.
     *
     * @param bieuMau dữ liệu form
     * @param ketQua  kết quả binding (lỗi định dạng số)
     * @param model   dữ liệu gửi lại view khi lỗi
     * @param ra      thông báo flash sau chuyển hướng
     * @return chuyển hướng hoặc view {@code admin-config.html} khi lỗi
     */
    @PostMapping
    public String luu(@ModelAttribute("form") BieuMauCauHinh bieuMau, BindingResult ketQua,
                       Model model, RedirectAttributes ra) {
        if (ketQua.hasErrors()) {
            model.addAttribute("error", "Dữ liệu nhập không hợp lệ, hãy kiểm tra lại các con số");
            return "admin-config";
        }
        try {
            xuLyCauHinh.capNhat(bieuMau);
            ra.addFlashAttribute("success", "Đã lưu cấu hình quy định");
            return "redirect:/admin/config";
        } catch (LoiNghiepVu e) {
            model.addAttribute("error", e.getMessage());
            return "admin-config";
        }
    }
}
