# Hệ thống website quản lý chấm công nhân viên

Môn Kỹ thuật lập trình hướng đối tượng - PTIT.
Công nghệ: Java 17, Spring Boot 3.3 (MVC, Data JPA, Security), Thymeleaf, Bootstrap 5, Microsoft SQL Server.

## 1. Chạy dự án

1. Cài **JDK 17**, **Maven** (hoặc mở bằng IntelliJ IDEA / VS Code), **SQL Server** + **SSMS**.
2. Bật TCP/IP port 1433 cho SQL Server (SQL Server Configuration Manager) và bật chế độ đăng nhập Mixed Mode nếu dùng tài khoản `sa`.
3. Tạo cơ sở dữ liệu bằng script trong thư mục `database/` (mở bằng SSMS rồi Execute theo thứ tự):
   - `01_tao_csdl.sql`: tạo database `ChamCongDB`, 8 bảng, khoá chính, khoá ngoại, ràng buộc và chỉ mục.
   - `02_du_lieu_mau.sql` (tuỳ chọn, để demo): nạp tài khoản demo, phòng ban, ca làm, ngày lễ, lịch sử chấm công 25 ngày gần nhất và vài đơn chờ duyệt. Script chỉ nạp khi bảng `nguoi_dung` còn trống, nên phải chạy **trước** lần khởi động ứng dụng đầu tiên.

   Chạy lại hai script nhiều lần không mất dữ liệu. Nếu chỉ chạy `CREATE DATABASE ChamCongDB;` thì Hibernate vẫn tự tạo bảng khi ứng dụng khởi động.
4. Sửa `src/main/resources/application.properties`: `spring.datasource.username` và `spring.datasource.password` cho đúng máy của bạn.
5. Chạy:
   ```bash
   mvn spring-boot:run
   ```
   Mở http://localhost:8080 (cần internet để tải Bootstrap/Chart.js từ CDN).

Lần chạy đầu tiên (CSDL chưa có tài khoản nào), lớp `TaoDuLieuMau` chỉ tạo **một tài khoản Quản trị viên**: `admin` / `admin123`. Phòng ban, ca làm việc, ngày lễ, nhân viên do Quản trị viên tự tạo trên giao diện. Tắt bằng `app.seed-demo-data=false`.

## 2. Tài khoản

| Tài khoản | Mật khẩu | Vai trò | Có khi nào |
|---|---|---|---|
| `admin` | `admin123` | Quản trị viên (Nhân sự) | Luôn có (tạo khi khởi động lần đầu) |
| `quanly1` | `123456` | Quản lý, trưởng phòng Công nghệ thông tin | Chỉ khi chạy `02_du_lieu_mau.sql` |
| `nhanvien1` | `123456` | Nhân viên (phòng CNTT) | Chỉ khi chạy `02_du_lieu_mau.sql` |
| `nhanvien2` | `123456` | Nhân viên (phòng CNTT) | Chỉ khi chạy `02_du_lieu_mau.sql` |
| `nhanvien3` | `123456` | Nhân viên (phòng Kinh doanh, chưa có trưởng phòng) | Chỉ khi chạy `02_du_lieu_mau.sql` |

Bắt đầu chỉ với `admin`, thứ tự tạo dữ liệu: ca làm việc → tài khoản Quản lý → phòng ban (chọn trưởng phòng) → tài khoản Nhân viên (chọn phòng ban, ca).

## 3. Chức năng theo Actor

Đúng 3 actor và chức năng theo phiếu đăng ký đề tài.

**Nhân viên:** đăng nhập, đổi mật khẩu, cập nhật thông tin cá nhân; check-in / check-out; xem lịch sử chấm công theo tháng (đi trễ, về sớm, vắng); gửi đơn xin nghỉ phép (phép năm, nghỉ ốm, nghỉ không lương); đăng ký tăng ca.

**Quản lý (Trưởng phòng):** đăng nhập, cập nhật thông tin cá nhân; xem chấm công của nhân viên trong phòng ban; duyệt hoặc từ chối đơn nghỉ phép, đăng ký tăng ca; điều chỉnh / bổ sung công khi nhân viên quên chấm; xem báo cáo công của phòng ban theo tháng.

**Quản trị viên (Nhân sự):** quản lý nhân viên (thêm, sửa, khóa tài khoản) và phân quyền; quản lý phòng ban; quản lý ca làm việc (giờ vào, giờ ra, giờ nghỉ trưa); quản lý ngày lễ; cấu hình quy định (số phút đi trễ cho phép, hệ số tăng ca, số ngày phép năm); xem và xuất báo cáo tổng hợp công toàn công ty ra file Excel; thống kê (tỉ lệ đi trễ, số ngày nghỉ, giờ tăng ca).

## 4. Thiết kế hướng đối tượng

| Tính chất | Áp dụng |
|---|---|
| Đóng gói | Thuộc tính `private`, setter có kiểm tra hợp lệ (`NguoiDung.setHoTen`, `NguoiDung.setEmail`, `CauHinhHeThong.setXxx`) |
| Kế thừa | `NguoiDung` → `NhanVien`, `QuanLy`, `QuanTriVien`; `DonNghi` → `NghiPhepNam`, `NghiOm`, `NghiKhongLuong` |
| Đa hình | `getVaiTro()`, `phaiChamCong()` mỗi actor một kiểu; `isCoLuong()`, `truPhepNam()` mỗi loại đơn nghỉ một kiểu |
| Trừu tượng | `abstract class NguoiDung`, `DonNghi` |

Design pattern: **Factory** (`NhaMayNguoiDung`, `NhaMayDonNghi`), **Repository** (Spring Data JPA, các lớp `Kho...`), **MVC** (Điều khiển - Xử lý - Kho dữ liệu).

Tên thư mục (package) theo tên tiếng Anh quen thuộc của Spring (`controller`, `service`, `repository`…). Tên lớp, hàm, biến viết bằng tiếng Việt không dấu. Các tiền tố `get` / `set` / `is` và các từ khoá `findBy`, `And`, `Between`, `OrderBy` trong tên hàm của lớp `Kho...` giữ tiếng Anh vì Spring bắt buộc (Thymeleaf đọc thuộc tính qua `getX`, Spring Data dịch tên hàm `findBy...` thành câu truy vấn).

Cơ sở dữ liệu (`database/01_tao_csdl.sql`): `nguoi_dung` (kế thừa một bảng, cột `loai_nguoi_dung` phân biệt Nhân viên / Quản lý / Quản trị), `phong_ban`, `ca_lam_viec`, `ngay_le`, `cham_cong` (mỗi người một dòng mỗi ngày), `don_nghi` (kế thừa một bảng, cột `loai_nghi`), `don_tang_ca`, `cau_hinh_he_thong` (một dòng cấu hình).

Cây thư mục chính (`src/main/java/com/ptit/chamcong/`):

| Thư mục | Chứa gì |
|---|---|
| `model/` | Thực thể (bảng CSDL) + enum: `NguoiDung`, `ChamCong`, `DonNghi`… |
| `repository/` | Đọc / ghi CSDL: `KhoNguoiDung`, `KhoChamCong`… |
| `service/` | Nghiệp vụ: `XuLyChamCong`, `XuLyDonNghi`, `QuyTacDuyet`… |
| `controller/` | Nhận request, trả trang: `DieuKhienTrangChu`, `DieuKhienQuanLy`… |
| `dto/` | Dữ liệu form và bảng tổng hợp: `BieuMauDonNghi`, `TongHopThang`… |
| `util/` | `TinhCong` (tính đi trễ / về sớm / giờ làm) |
| `config/` | `CauHinhBaoMat` (đăng nhập, phân quyền), `TaoDuLieuMau` (tạo tài khoản admin đầu tiên) |
| `exception/` | `LoiNghiepVu` |

Giao diện: `src/main/resources/templates/` (đường dẫn URL và tên file giao diện giữ nguyên tiếng Anh, vd `/leave`, `leave-list.html`).

## 5. Quy tắc nghiệp vụ chính

- Đi trễ: check-in muộn hơn giờ vào + số phút cho phép (mặc định 15). Về sớm: check-out trước giờ ra của ca.
- Không chấm công vào ngày lễ hoặc ngày đang nghỉ phép được duyệt.
- Thứ 7, chủ nhật vẫn chấm công được (Quản lý cũng điều chỉnh được). Ngày đó được tính đi làm, ghi chú "Làm cuối tuần", nhưng không cộng vào số ngày công chuẩn (công chuẩn = thứ 2 đến thứ 6, trừ ngày lễ). Cuối tuần không chấm công thì không tính vắng.
- Ngày vắng = ngày làm việc (thứ 2 đến thứ 6, không phải ngày lễ) đã qua, không có chấm công và không có đơn nghỉ được duyệt.
- Số ngày nghỉ chỉ tính ngày làm việc (bỏ thứ 7, chủ nhật, ngày lễ). Mỗi nhân viên có số ngày phép năm theo cấu hình.
- Giờ tăng ca quy đổi = số giờ tăng ca x hệ số tăng ca (mặc định 1.5).
- Trưởng phòng duyệt đơn và điều chỉnh công của nhân viên thuộc phòng mình. Phòng chưa có trưởng phòng thì đơn chờ tới khi Quản trị viên gán trưởng phòng.
- Tổng công = ngày đi làm + phép năm + nghỉ ốm.

## 6. Kiểm thử

`mvn test` chạy 2 lớp kiểm thử (9 ca):

- `KiemThuLogicOop`: tính đi trễ / về sớm, đa hình, đóng gói, giờ tăng ca quy đổi, quy tắc duyệt đơn.
- `KiemThuXuLyChamCong`: kiểm thử tầng service bằng Mockito (không cần SQL Server): lịch tháng, lịch một ngày, bảng tổng hợp công, thống kê.

## 7. Ghi chú bản tối ưu (12/2026)

Hành vi chức năng giữ nguyên (cùng bộ kiểm thử chạy đạt trên cả bản cũ và bản mới). Các thay đổi:

- `XuLyChamCong.getBanGhiNgay`: chỉ dựng lịch cho đúng 1 ngày thay vì cả tháng rồi lọc (trang Chấm công phòng ban của Quản lý nhẹ hơn khoảng 30 lần phần xử lý mỗi nhân viên). Lịch tháng và lịch ngày dùng chung hàm `getBanGhiKhoang`.
- `QuyTacDuyet.kiemTraDuocDuyet`, `chuanHoaGhiChu`: gom phần kiểm tra trùng lặp giữa duyệt đơn nghỉ và duyệt tăng ca.
- `XuLyBaoCao.tongHop`: đếm bằng `switch` trên enum và biến cục bộ, gán vào DTO một lần.
- Dùng `Optional.orElseThrow / orElseGet`, `stream().filter()` thay cho các khối if / vòng lặp dài; xoá import không dùng.
- Comment Javadoc tiếng Việt cho toàn bộ lớp, hàm, thuộc tính, API (URL) và thư viện ngoài; mỗi file giao diện có comment ghi URL và controller tương ứng.
- `application.properties`: có comment; tài khoản SQL Server đọc được từ biến môi trường `DB_USERNAME`, `DB_PASSWORD` (mặc định giữ nguyên `sa` / `123456Qq`).
- Bỏ thư mục build `target/` và file `database.zip` trùng lặp khỏi gói nộp; thêm `.gitignore`.
