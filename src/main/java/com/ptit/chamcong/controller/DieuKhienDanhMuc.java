package com.ptit.chamcong.controller;

import com.ptit.chamcong.dto.BieuMauPhongBan;
import com.ptit.chamcong.dto.BieuMauNgayLe;
import com.ptit.chamcong.dto.BieuMauCaLamViec;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.service.XuLyPhongBan;
import com.ptit.chamcong.service.XuLyNgayLe;
import com.ptit.chamcong.service.XuLyCaLamViec;
import com.ptit.chamcong.service.XuLyNguoiDung;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Controller <b>quản lý danh mục</b> của Quản trị viên: phòng ban ({@code /admin/departments}),
 * ca làm việc ({@code /admin/shifts}), ngày lễ ({@code /admin/holidays}).
 * Mỗi danh mục có trang danh sách + form, thao tác lưu và xoá (POST).
 */
@Controller
@RequestMapping("/admin")
public class DieuKhienDanhMuc {

    private final XuLyPhongBan xuLyPhongBan;
    private final XuLyCaLamViec xuLyCaLamViec;
    private final XuLyNgayLe xuLyNgayLe;
    private final XuLyNguoiDung xuLyNguoiDung;

    /** Inject các dịch vụ danh mục. */
    public DieuKhienDanhMuc(XuLyPhongBan xuLyPhongBan, XuLyCaLamViec xuLyCaLamViec,
                                  XuLyNgayLe xuLyNgayLe, XuLyNguoiDung xuLyNguoiDung) {
        this.xuLyPhongBan = xuLyPhongBan;
        this.xuLyCaLamViec = xuLyCaLamViec;
        this.xuLyNgayLe = xuLyNgayLe;
        this.xuLyNguoiDung = xuLyNguoiDung;
    }

    // ---------------- Phòng ban ----------------

    /**
     * {@code GET /admin/departments[?edit=id]}: danh sách phòng ban và form thêm / sửa.
     *
     * @param maSua id phòng ban cần sửa (null = thêm mới)
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-departments.html}
     */
    @GetMapping("/departments")
    public String dsPhongBan(@RequestParam(name = "edit", required = false) Long maSua, Model model) {
        model.addAttribute("form", maSua == null ? new BieuMauPhongBan()
                : xuLyPhongBan.sangBieuMau(xuLyPhongBan.lay(maSua)));
        napPhongBan(model);
        return "admin-departments";
    }

    /**
     * {@code POST /admin/departments}: lưu phòng ban (kiểm tra @Valid rồi gọi service).
     *
     * @return chuyển hướng khi thành công, hoặc hiển thị lại form kèm lỗi
     */
    @PostMapping("/departments")
    public String luuPhongBan(@Valid @ModelAttribute("form") BieuMauPhongBan bieuMau, BindingResult ketQua,
                                 Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                xuLyPhongBan.luu(bieuMau);
                ra.addFlashAttribute("success", "Đã lưu phòng ban");
                return "redirect:/admin/departments";
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        napPhongBan(model);
        return "admin-departments";
    }

    /**
     * {@code POST /admin/departments/{id}/delete}: xoá phòng ban.
     *
     * @param id id phòng ban
     * @param ra thông báo flash
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/departments/{id}/delete")
    public String xoaPhongBan(@PathVariable Long id, RedirectAttributes ra) {
        try {
            xuLyPhongBan.xoa(id);
            ra.addFlashAttribute("success", "Đã xóa phòng ban");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/departments";
    }

    /** Nạp danh sách phòng ban và danh sách Quản lý (chọn trưởng phòng) vào model. */
    private void napPhongBan(Model model) {
        model.addAttribute("departments", xuLyPhongBan.layTatCa());
        model.addAttribute("managers", xuLyNguoiDung.timQuanLy());
    }

    // ---------------- Ca làm việc ----------------

    /**
     * {@code GET /admin/shifts[?edit=id]}: danh sách ca và form thêm / sửa.
     *
     * @param maSua id ca cần sửa (null = thêm mới)
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-shifts.html}
     */
    @GetMapping("/shifts")
    public String dsCaLamViec(@RequestParam(name = "edit", required = false) Long maSua, Model model) {
        model.addAttribute("form", maSua == null ? new BieuMauCaLamViec() : xuLyCaLamViec.sangBieuMau(xuLyCaLamViec.lay(maSua)));
        model.addAttribute("shifts", xuLyCaLamViec.layTatCa());
        return "admin-shifts";
    }

    /**
     * {@code POST /admin/shifts}: lưu ca làm việc.
     *
     * @return chuyển hướng khi thành công, hoặc hiển thị lại form kèm lỗi
     */
    @PostMapping("/shifts")
    public String luuCaLamViec(@Valid @ModelAttribute("form") BieuMauCaLamViec bieuMau, BindingResult ketQua,
                            Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                xuLyCaLamViec.luu(bieuMau);
                ra.addFlashAttribute("success", "Đã lưu ca làm việc");
                return "redirect:/admin/shifts";
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("shifts", xuLyCaLamViec.layTatCa());
        return "admin-shifts";
    }

    /**
     * {@code POST /admin/shifts/{id}/delete}: xoá ca làm việc.
     *
     * @param id id ca
     * @param ra thông báo flash
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/shifts/{id}/delete")
    public String xoaCaLamViec(@PathVariable Long id, RedirectAttributes ra) {
        try {
            xuLyCaLamViec.xoa(id);
            ra.addFlashAttribute("success", "Đã xóa ca làm việc");
        } catch (LoiNghiepVu e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/shifts";
    }

    // ---------------- Ngày lễ ----------------

    /**
     * {@code GET /admin/holidays[?year=yyyy]}: ngày lễ theo năm và form thêm.
     *
     * @param nam   năm xem (null = năm hiện tại)
     * @param model dữ liệu gửi sang view
     * @return view {@code admin-holidays.html}
     */
    @GetMapping("/holidays")
    public String dsNgayLe(@RequestParam(name = "year", required = false) Integer nam, Model model) {
        model.addAttribute("form", new BieuMauNgayLe());
        napNgayLe(model, nam == null ? LocalDate.now().getYear() : nam);
        return "admin-holidays";
    }

    /**
     * {@code POST /admin/holidays}: thêm ngày lễ.
     *
     * @return chuyển hướng về năm của ngày lễ vừa thêm, hoặc hiển thị lại form kèm lỗi
     */
    @PostMapping("/holidays")
    public String themNgayLe(@Valid @ModelAttribute("form") BieuMauNgayLe bieuMau, BindingResult ketQua,
                             Model model, RedirectAttributes ra) {
        if (!ketQua.hasErrors()) {
            try {
                xuLyNgayLe.them(bieuMau);
                ra.addFlashAttribute("success", "Đã thêm ngày lễ");
                return "redirect:/admin/holidays?year=" + bieuMau.getNgay().getYear();
            } catch (LoiNghiepVu e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        napNgayLe(model, bieuMau.getNgay() == null ? LocalDate.now().getYear() : bieuMau.getNgay().getYear());
        return "admin-holidays";
    }

    /**
     * {@code POST /admin/holidays/{id}/delete}: xoá ngày lễ.
     *
     * @param id  id ngày lễ
     * @param nam năm đang xem (để quay lại đúng trang)
     * @param ra  thông báo flash
     * @return chuyển hướng về danh sách
     */
    @PostMapping("/holidays/{id}/delete")
    public String xoaNgayLe(@PathVariable Long id, @RequestParam(name = "year", required = false) Integer nam, RedirectAttributes ra) {
        xuLyNgayLe.xoa(id);
        ra.addFlashAttribute("success", "Đã xóa ngày lễ");
        return "redirect:/admin/holidays" + (nam == null ? "" : "?year=" + nam);
    }

    /** Nạp năm đang xem và danh sách ngày lễ của năm vào model. */
    private void napNgayLe(Model model, int nam) {
        model.addAttribute("year", nam);
        model.addAttribute("holidays", xuLyNgayLe.timTheoNam(nam));
    }
}
