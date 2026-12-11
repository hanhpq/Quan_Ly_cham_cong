package com.ptit.chamcong.service;

import com.ptit.chamcong.dto.BieuMauMatKhau;
import com.ptit.chamcong.dto.BieuMauHoSo;
import com.ptit.chamcong.dto.BieuMauTaiKhoan;
import com.ptit.chamcong.exception.LoiNghiepVu;
import com.ptit.chamcong.model.NguoiDung;
import com.ptit.chamcong.model.NhaMayNguoiDung;
import com.ptit.chamcong.repository.KhoPhongBan;
import com.ptit.chamcong.repository.KhoCaLamViec;
import com.ptit.chamcong.repository.KhoNguoiDung;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Nghiệp vụ <b>tài khoản người dùng</b>: tra cứu, tạo / sửa / khoá tài khoản (Quản trị viên),
 * cập nhật hồ sơ và đổi mật khẩu (mọi người dùng). Mật khẩu luôn được băm BCrypt trước khi lưu.
 */
@Service
public class XuLyNguoiDung {

    private final KhoNguoiDung khoNguoiDung;
    private final KhoPhongBan khoPhongBan;
    private final KhoCaLamViec khoCaLamViec;
    private final PasswordEncoder maHoa;
    private final QuyTacDuyet quyTac;

    /** Inject các kho dữ liệu, bộ mã hoá mật khẩu và quy tắc duyệt. */
    public XuLyNguoiDung(KhoNguoiDung khoNguoiDung, KhoPhongBan khoPhongBan, KhoCaLamViec khoCaLamViec,
                       PasswordEncoder maHoa, QuyTacDuyet quyTac) {
        this.khoNguoiDung = khoNguoiDung;
        this.khoPhongBan = khoPhongBan;
        this.khoCaLamViec = khoCaLamViec;
        this.maHoa = maHoa;
        this.quyTac = quyTac;
    }

    /**
     * @param tenDangNhap tên đăng nhập
     * @return tài khoản hoặc Optional rỗng
     */
    public Optional<NguoiDung> timTheoTenDangNhap(String tenDangNhap) {
        return khoNguoiDung.findByTenDangNhap(tenDangNhap);
    }

    /**
     * Lấy tài khoản theo tên đăng nhập (controller dùng với {@code principal.getName()} để lấy người đang đăng nhập).
     *
     * @param tenDangNhap tên đăng nhập
     * @return tài khoản
     * @throws LoiNghiepVu nếu không tìm thấy
     */
    public NguoiDung layTheoTenDangNhap(String tenDangNhap) {
        return khoNguoiDung.findByTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new LoiNghiepVu("Không tìm thấy tài khoản: " + tenDangNhap));
    }

    /**
     * @param id id tài khoản
     * @return tài khoản
     * @throws LoiNghiepVu nếu không tìm thấy
     */
    public NguoiDung layTheoMa(Long id) {
        return khoNguoiDung.findById(id)
                .orElseThrow(() -> new LoiNghiepVu("Không tìm thấy người dùng"));
    }

    /** @return toàn bộ tài khoản, sắp xếp theo họ tên */
    public List<NguoiDung> layTatCa() {
        return khoNguoiDung.findAllByOrderByHoTenAsc();
    }

    /** @return các tài khoản Quản lý (để chọn trưởng phòng) */
    public List<NguoiDung> timQuanLy() {
        return layTatCa().stream().filter(NguoiDung::isQuanLy).toList();
    }

    /**
     * Nhân viên thuộc phòng ban do trưởng phòng phụ trách (xem công, điều chỉnh công, báo cáo phòng).
     *
     * @param truongPhong tài khoản Quản lý
     * @return danh sách nhân viên trong phòng
     */
    public List<NguoiDung> timTrongPhamVi(NguoiDung truongPhong) {
        return layTatCa().stream().filter(u -> quyTac.laTruongPhongCua(truongPhong, u)).toList();
    }

    /**
     * Chuyển thực thể sang DTO form khi sửa (không đưa mật khẩu ra form).
     *
     * @param u tài khoản
     * @return form đã điền sẵn
     */
    public BieuMauTaiKhoan sangBieuMau(NguoiDung u) {
        BieuMauTaiKhoan f = new BieuMauTaiKhoan();
        f.setId(u.getId());
        f.setTenDangNhap(u.getTenDangNhap());
        f.setHoTen(u.getHoTen());
        f.setEmail(u.getEmail());
        f.setSoDienThoai(u.getSoDienThoai());
        f.setVaiTro(u.getVaiTro());
        f.setMaPhongBan(u.getPhongBan() == null ? null : u.getPhongBan().getId());
        f.setMaCa(u.getCaLamViec() == null ? null : u.getCaLamViec().getId());
        f.setNgayVaoLam(u.getNgayVaoLam());
        f.setHoatDong(u.isHoatDong());
        return f;
    }

    /**
     * Tạo tài khoản mới: tạo đúng lớp con bằng {@link NhaMayNguoiDung} (Factory), băm mật khẩu BCrypt.
     *
     * @param f dữ liệu form
     * @return tài khoản đã lưu
     * @throws LoiNghiepVu nếu trùng tên đăng nhập, mật khẩu dưới 6 ký tự hoặc dữ liệu không hợp lệ
     */
    @Transactional
    public NguoiDung tao(BieuMauTaiKhoan f) {
        String tenDangNhap = f.getTenDangNhap().trim();
        if (khoNguoiDung.existsByTenDangNhap(tenDangNhap)) {
            throw new LoiNghiepVu("Tên đăng nhập đã tồn tại");
        }
        if (f.getMatKhau() == null || f.getMatKhau().length() < 6) {
            throw new LoiNghiepVu("Mật khẩu phải có ít nhất 6 ký tự");
        }
        NguoiDung u = NhaMayNguoiDung.tao(f.getVaiTro());
        try {
            u.setTenDangNhap(tenDangNhap);
            u.setMatKhau(maHoa.encode(f.getMatKhau()));
            apDung(u, f);
        } catch (IllegalArgumentException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
        return khoNguoiDung.save(u);
    }

    /**
     * Cập nhật tài khoản; ô mật khẩu để trống thì giữ mật khẩu cũ.
     *
     * @param f dữ liệu form
     * @return tài khoản đã lưu
     * @throws LoiNghiepVu nếu dữ liệu không hợp lệ
     */
    @Transactional
    public NguoiDung capNhat(BieuMauTaiKhoan f) {
        NguoiDung u = layTheoMa(f.getId());
        try {
            apDung(u, f);
            if (f.getMatKhau() != null && !f.getMatKhau().isBlank()) {
                if (f.getMatKhau().length() < 6) {
                    throw new LoiNghiepVu("Mật khẩu mới phải có ít nhất 6 ký tự");
                }
                u.setMatKhau(maHoa.encode(f.getMatKhau()));
            }
        } catch (IllegalArgumentException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
        return khoNguoiDung.save(u);
    }

    /**
     * Sao chép dữ liệu form vào thực thể. Nhân viên bắt buộc có ca, phòng ban tuỳ chọn;
     * Quản lý / Quản trị viên bị xoá ca (phòng ban của Quản lý được gán khi chọn làm trưởng phòng).
     */
    private void apDung(NguoiDung u, BieuMauTaiKhoan f) {
        u.setHoTen(f.getHoTen());
        u.setEmail(f.getEmail());
        u.setSoDienThoai(f.getSoDienThoai());
        u.setNgayVaoLam(f.getNgayVaoLam());
        u.setHoatDong(f.isHoatDong());
        if (u.phaiChamCong()) {
            if (f.getMaCa() == null) {
                throw new LoiNghiepVu("Hãy chọn ca làm việc cho tài khoản này");
            }
            u.setCaLamViec(khoCaLamViec.findById(f.getMaCa())
                    .orElseThrow(() -> new LoiNghiepVu("Ca làm việc không tồn tại")));
            u.setPhongBan(f.getMaPhongBan() == null ? null
                    : khoPhongBan.findById(f.getMaPhongBan())
                            .orElseThrow(() -> new LoiNghiepVu("Phòng ban không tồn tại")));
        } else {
            u.setCaLamViec(null);
            u.setPhongBan(null);
        }
    }

    /**
     * Khoá / mở khoá tài khoản (đảo trạng thái hoạt động).
     *
     * @param id            id tài khoản
     * @param nguoiThucHien Quản trị viên đang đăng nhập
     * @throws LoiNghiepVu nếu tự khoá chính mình
     */
    @Transactional
    public void doiKhoa(Long id, NguoiDung nguoiThucHien) {
        if (nguoiThucHien.getId().equals(id)) {
            throw new LoiNghiepVu("Không thể khóa chính tài khoản đang đăng nhập");
        }
        NguoiDung u = layTheoMa(id);
        u.setHoatDong(!u.isHoatDong());
        khoNguoiDung.save(u);
    }

    /**
     * Người dùng tự cập nhật họ tên, email, số điện thoại.
     *
     * @param nguoiDung người dùng đang đăng nhập
     * @param f         dữ liệu form
     * @throws LoiNghiepVu nếu dữ liệu không hợp lệ
     */
    @Transactional
    public void capNhatHoSo(NguoiDung nguoiDung, BieuMauHoSo f) {
        NguoiDung u = layTheoMa(nguoiDung.getId());
        try {
            u.setHoTen(f.getHoTen());
            u.setEmail(f.getEmail());
            u.setSoDienThoai(f.getSoDienThoai());
        } catch (IllegalArgumentException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
        khoNguoiDung.save(u);
    }

    /**
     * Đổi mật khẩu: kiểm tra mật khẩu hiện tại bằng BCrypt, mật khẩu mới tối thiểu 6 ký tự và khớp xác nhận.
     *
     * @param nguoiDung người dùng đang đăng nhập
     * @param f         dữ liệu form
     * @throws LoiNghiepVu nếu sai mật khẩu cũ hoặc mật khẩu mới không hợp lệ
     */
    @Transactional
    public void doiMatKhau(NguoiDung nguoiDung, BieuMauMatKhau f) {
        NguoiDung u = layTheoMa(nguoiDung.getId());
        if (f.getMatKhauHienTai() == null || !maHoa.matches(f.getMatKhauHienTai(), u.getMatKhau())) {
            throw new LoiNghiepVu("Mật khẩu hiện tại không đúng");
        }
        if (f.getMatKhauMoi() == null || f.getMatKhauMoi().length() < 6) {
            throw new LoiNghiepVu("Mật khẩu mới phải có ít nhất 6 ký tự");
        }
        if (!f.getMatKhauMoi().equals(f.getXacNhanMatKhau())) {
            throw new LoiNghiepVu("Mật khẩu xác nhận không khớp");
        }
        u.setMatKhau(maHoa.encode(f.getMatKhauMoi()));
        khoNguoiDung.save(u);
    }
}
