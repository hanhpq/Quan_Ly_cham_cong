package com.ptit.chamcong.service;

import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.repository.KhoNguoiDung;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


/**
 * Cầu nối giữa CSDL và <b>Spring Security</b>: cài đặt {@link UserDetailsService} để nạp tài khoản khi đăng nhập.
 * Tài khoản bị khoá ({@code hoatDong = false}) được đánh dấu disabled nên không đăng nhập được.
 */
@Service
public class XuLyDangNhap implements UserDetailsService {

    private final KhoNguoiDung khoNguoiDung;

    /** @param khoNguoiDung kho người dùng */
    public XuLyDangNhap(KhoNguoiDung khoNguoiDung) {
        this.khoNguoiDung = khoNguoiDung;
    }

    /**
     * Spring Security gọi hàm này khi người dùng gửi form đăng nhập; sau đó tự so khớp
     * mật khẩu nhập vào với mã băm BCrypt trả về.
     *
     * @param tenDangNhap tên đăng nhập người dùng nhập
     * @return thông tin xác thực: tên, mật khẩu đã băm, role, trạng thái khoá
     * @throws UsernameNotFoundException nếu không có tài khoản
     */
    @Override
    public UserDetails loadUserByUsername(String tenDangNhap) throws UsernameNotFoundException {
        NguoiDung nguoiDung = khoNguoiDung.findByTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));

        // Lấy các thông tin Spring Security cần
        String matKhauDaBam = nguoiDung.getMatKhau();
        String vaiTro = nguoiDung.getVaiTro().name();
        boolean biKhoa = !nguoiDung.isHoatDong();

        // Spring Security tự so mật khẩu người dùng nhập với matKhauDaBam bằng BCrypt
        return User.withUsername(nguoiDung.getTenDangNhap())
                .password(matKhauDaBam)
                .roles(vaiTro)
                .disabled(biKhoa)
                .build();
    }
}
