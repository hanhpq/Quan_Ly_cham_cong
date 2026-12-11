package com.ptit.chamcong.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Controller trang <b>đăng nhập</b>. Việc kiểm tra mật khẩu do Spring Security xử lý ({@code POST /login}). */
@Controller
public class DieuKhienDangNhap {

    /**
     * {@code GET /login}: hiển thị form đăng nhập.
     *
     * @return view {@code login.html}
     */
    @GetMapping("/login")
    public String dangNhap() {
        return "login";
    }
}
