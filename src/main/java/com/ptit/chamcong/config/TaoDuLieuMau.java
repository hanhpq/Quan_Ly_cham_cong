package com.ptit.chamcong.config;

import com.ptit.chamcong.model.QuanTriVien;
import com.ptit.chamcong.repository.KhoNguoiDung;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Khởi tạo dữ liệu lần chạy đầu tiên (bảng {@code nguoi_dung} còn trống): chỉ tạo một tài khoản
 * Quản trị viên {@code admin / admin123}. Phòng ban, ca làm việc, ngày lễ, nhân viên do Quản trị viên
 * tự tạo trên giao diện. Tắt bằng {@code app.seed-demo-data=false}.
 */
@Component
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class TaoDuLieuMau implements CommandLineRunner {

    private final KhoNguoiDung khoNguoiDung;
    private final PasswordEncoder maHoa;

    /**
     * @param khoNguoiDung kho người dùng
     * @param maHoa        bộ mã hoá BCrypt
     */
    public TaoDuLieuMau(KhoNguoiDung khoNguoiDung, PasswordEncoder maHoa) {
        this.khoNguoiDung = khoNguoiDung;
        this.maHoa = maHoa;
    }

    /**
     * Chạy một lần sau khi ứng dụng khởi động (CommandLineRunner).
     *
     * @param args tham số dòng lệnh (không dùng)
     */
    @Override
    @Transactional
    public void run(String... args) {
        if (khoNguoiDung.count() > 0) {
            return;
        }

        QuanTriVien admin = new QuanTriVien();
        admin.setTenDangNhap("admin");
        admin.setMatKhau(maHoa.encode("admin123"));
        admin.setHoTen("Quản trị viên");
        khoNguoiDung.save(admin);

        System.out.println("=== DA TAO TAI KHOAN QUAN TRI: admin / admin123 ===");
    }
}
