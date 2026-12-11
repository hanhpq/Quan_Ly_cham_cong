/* =====================================================================
   HE THONG WEBSITE QUAN LY CHAM CONG NHAN VIEN
   Script 02: Du lieu mau de chay demo (chay SAU 01_tao_csdl.sql)

   - Chi nap khi bang nguoi_dung con trong, nen chay lai khong bi nhan doi du lieu.
   - Khi da nap bang script nay, lop TaoDuLieuMau cua ung dung tu bo qua
     (no cung chi chay khi nguoi_dung trong).
   - Lich su cham cong duoc tao cho 25 ngay gan nhat tinh tu ngay chay script,
     nen bao cao thang hien tai luon co so lieu.

   Tai khoan demo (mat khau luu dang ma bam BCrypt):
     admin     / admin123  Quan tri vien (Nhan su)
     quanly1   / 123456    Quan ly, truong phong Cong nghe thong tin
     nhanvien1 / 123456    Nhan vien, phong CNTT
     nhanvien2 / 123456    Nhan vien, phong CNTT
     nhanvien3 / 123456    Nhan vien, phong Kinh doanh (chua co truong phong)
   ===================================================================== */

USE ChamCongDB;
GO

SET NOCOUNT ON;

IF EXISTS (SELECT 1 FROM dbo.nguoi_dung)
BEGIN
    PRINT N'Bảng nguoi_dung đã có dữ liệu, bỏ qua nạp dữ liệu mẫu.';
    RETURN;
END;

BEGIN TRY
BEGIN TRANSACTION;

/* ---------------------------------------------------------------------
   1. Cau hinh quy dinh mac dinh
   --------------------------------------------------------------------- */
IF NOT EXISTS (SELECT 1 FROM dbo.cau_hinh_he_thong WHERE id = 1)
    INSERT INTO dbo.cau_hinh_he_thong
        (id, so_phut_tre_cho_phep, he_so_tang_ca, so_ngay_phep_nam)
    VALUES (1, 15, 1.5, 12);

DECLARE @phutChoPhep INT = (SELECT so_phut_tre_cho_phep FROM dbo.cau_hinh_he_thong WHERE id = 1);
DECLARE @heSoTangCa FLOAT = (SELECT he_so_tang_ca FROM dbo.cau_hinh_he_thong WHERE id = 1);

/* ---------------------------------------------------------------------
   2. Ngay le
   --------------------------------------------------------------------- */
INSERT INTO dbo.ngay_le (ngay, ten)
SELECT v.d, v.n
FROM (VALUES
    (CAST('2026-01-01' AS DATE), N'Tết Dương lịch'),
    (CAST('2026-04-30' AS DATE), N'Ngày Giải phóng miền Nam'),
    (CAST('2026-05-01' AS DATE), N'Ngày Quốc tế Lao động'),
    (CAST('2026-09-02' AS DATE), N'Quốc khánh'),
    (CAST('2027-01-01' AS DATE), N'Tết Dương lịch')
) AS v(d, n)
WHERE NOT EXISTS (SELECT 1 FROM dbo.ngay_le h WHERE h.ngay = v.d);

/* ---------------------------------------------------------------------
   3. Ca lam viec
   --------------------------------------------------------------------- */
INSERT INTO dbo.ca_lam_viec (ten, gio_bat_dau, gio_ket_thuc, gio_nghi_trua, gio_het_nghi_trua)
VALUES (N'Hành chính', '08:00', '17:00', '12:00', '13:00'),
       (N'Ca sáng',    '08:00', '12:00', NULL,    NULL);

DECLARE @caHanhChinh BIGINT = (SELECT id FROM dbo.ca_lam_viec WHERE ten = N'Hành chính');
DECLARE @caSang      BIGINT = (SELECT id FROM dbo.ca_lam_viec WHERE ten = N'Ca sáng');

/* ---------------------------------------------------------------------
   4. Phong ban (gan truong phong sau khi co nguoi dung)
   --------------------------------------------------------------------- */
INSERT INTO dbo.phong_ban (ten, mo_ta)
VALUES (N'Công nghệ thông tin', N'Phát triển và vận hành hệ thống'),
       (N'Kinh doanh',          N'Bán hàng và chăm sóc khách hàng');

DECLARE @phongCntt BIGINT = (SELECT id FROM dbo.phong_ban WHERE ten = N'Công nghệ thông tin');
DECLARE @phongKd   BIGINT = (SELECT id FROM dbo.phong_ban WHERE ten = N'Kinh doanh');

/* ---------------------------------------------------------------------
   5. Nguoi dung
   --------------------------------------------------------------------- */
DECLARE @ngayVaoLam DATE = DATEADD(MONTH, -6, CAST(GETDATE() AS DATE));
DECLARE @bamAdmin  NVARCHAR(100) = N'$2a$10$bl3LcRLi9qa5T1FrVwz5Y./0PdH1eUeIE0PUv6dUY5U0KEcfVMsbW'; -- admin123
DECLARE @bam123456 NVARCHAR(100) = N'$2a$10$o9zIuyOh4EdzVgGG0SQC.OD05bDqYiwf89uKc2M/4cdlAMYrYeMUe'; -- 123456

INSERT INTO dbo.nguoi_dung (loai_nguoi_dung, ten_dang_nhap, mat_khau, ho_ten, email, so_dien_thoai,
                            hoat_dong, ngay_vao_lam, phong_ban_id, ca_lam_viec_id)
VALUES
    ('QUAN_TRI',  N'admin',     @bamAdmin,  N'Nguyễn Thị Hương', N'hr@congty.vn',      N'0901000001', 1, @ngayVaoLam, NULL,       NULL),
    ('QUAN_LY',   N'quanly1',   @bam123456, N'Trần Văn Minh',    N'quanly1@congty.vn', N'0901000002', 1, @ngayVaoLam, NULL,       NULL),
    ('NHAN_VIEN', N'nhanvien1', @bam123456, N'Lê Thị Lan',       N'nv1@congty.vn',     N'0901000003', 1, @ngayVaoLam, @phongCntt, @caHanhChinh),
    ('NHAN_VIEN', N'nhanvien2', @bam123456, N'Phạm Đức Anh',     N'nv2@congty.vn',     N'0901000004', 1, @ngayVaoLam, @phongCntt, @caSang),
    ('NHAN_VIEN', N'nhanvien3', @bam123456, N'Hoàng Mai Chi',    N'nv3@congty.vn',     N'0901000005', 1, @ngayVaoLam, @phongKd,   @caSang);

DECLARE @quanLy1   BIGINT = (SELECT id FROM dbo.nguoi_dung WHERE ten_dang_nhap = N'quanly1');
DECLARE @nhanVien1 BIGINT = (SELECT id FROM dbo.nguoi_dung WHERE ten_dang_nhap = N'nhanvien1');
DECLARE @nhanVien2 BIGINT = (SELECT id FROM dbo.nguoi_dung WHERE ten_dang_nhap = N'nhanvien2');
DECLARE @nhanVien3 BIGINT = (SELECT id FROM dbo.nguoi_dung WHERE ten_dang_nhap = N'nhanvien3');

-- Truong phong CNTT la quanly1; phong Kinh doanh chua co truong phong
UPDATE dbo.phong_ban SET quan_ly_id = @quanLy1 WHERE id = @phongCntt;

/* ---------------------------------------------------------------------
   6. Lich su cham cong 25 ngay gan nhat
      Quy tac tinh giong lop TinhCong:
        - Di tre: vao muon hon gio vao + @phutChoPhep phut; so phut tre tinh tu gio vao.
        - Ve som: ra truoc gio ra cua ca.
        - Phut lam viec: trong khoang ca, tru phan trung gio nghi trua.
      Ngay lam viec = thu 2 den thu 6, khong phai ngay le.
      Moi ngay chon ngau nhien nhung co dinh theo (nguoi, ngay):
        4% vang khong phep, 14% di tre, 6% ve som, con lai dung gio.
      nhanvien2 co 1 ngay nghi om da duyet thay cho cham cong.
   --------------------------------------------------------------------- */
DECLARE @homNay DATE = CAST(GETDATE() AS DATE);
DECLARE @nguoi TABLE (stt INT IDENTITY(1,1), nguoi_dung_id BIGINT);
INSERT INTO @nguoi (nguoi_dung_id) VALUES (@nhanVien1), (@nhanVien2), (@nhanVien3);

DECLARE @stt INT = 1, @soNguoi INT = (SELECT COUNT(*) FROM @nguoi);
DECLARE @maNguoi BIGINT, @i INT, @d DATE, @roll INT, @daTaoNghiOm BIT = 0;
DECLARE @caVao TIME, @caRa TIME, @trua1 TIME, @trua2 TIME;
DECLARE @vao TIME, @ra TIME, @tu TIME, @den TIME, @tru1 TIME, @tru2 TIME;
DECLARE @tre INT, @som INT, @lam INT, @trangThai NVARCHAR(20);

WHILE @stt <= @soNguoi
BEGIN
    SELECT @maNguoi = n.nguoi_dung_id, @caVao = c.gio_bat_dau, @caRa = c.gio_ket_thuc,
           @trua1 = c.gio_nghi_trua, @trua2 = c.gio_het_nghi_trua
    FROM @nguoi n
    JOIN dbo.nguoi_dung u  ON u.id = n.nguoi_dung_id
    JOIN dbo.ca_lam_viec c ON c.id = u.ca_lam_viec_id
    WHERE n.stt = @stt;

    SET @i = 25;
    WHILE @i >= 1
    BEGIN
        SET @d = DATEADD(DAY, -@i, @homNay);

        -- DATEDIFF tinh tu 1900-01-01 (thu 2): 5 = thu 7, 6 = chu nhat; khong phu thuoc SET DATEFIRST
        IF DATEDIFF(DAY, '19000101', @d) % 7 < 5
           AND NOT EXISTS (SELECT 1 FROM dbo.ngay_le WHERE ngay = @d)
        BEGIN
            IF @maNguoi = @nhanVien2 AND @daTaoNghiOm = 0 AND @i <= 12
            BEGIN
                INSERT INTO dbo.don_nghi
                    (loai_nghi, nguoi_dung_id, ngay_bat_dau, ngay_ket_thuc, so_ngay, ly_do, trang_thai,
                     nguoi_duyet_id, ghi_chu_duyet, ngay_tao, ngay_duyet)
                VALUES ('NGHI_OM', @maNguoi, @d, @d, 1, N'Sốt, đi khám bệnh', N'DA_DUYET',
                        @quanLy1, NULL, DATEADD(DAY, -1, CAST(@d AS DATETIME2(6))), CAST(@d AS DATETIME2(6)));
                SET @daTaoNghiOm = 1;
            END
            ELSE
            BEGIN
                -- 2 byte dau cua ma bam (0..65535) chia lay du 100: phan bo deu, lan chay nao cung ra cung ket qua
                SET @roll = CAST(CAST(HASHBYTES('SHA2_256',
                                CONCAT(@maNguoi, '|', CONVERT(CHAR(8), @d, 112))) AS BINARY(2)) AS INT) % 100;
                IF @roll >= 4  -- duoi 4: vang khong phep, khong co dong cham cong
                BEGIN
                    SET @vao = DATEADD(MINUTE, -(@roll % 10), @caVao);
                    SET @ra  = DATEADD(MINUTE, @roll % 20, @caRa);
                    IF @roll < 18      SET @vao = DATEADD(MINUTE, 20 + @roll % 40, @caVao);  -- di tre
                    ELSE IF @roll < 24 SET @ra  = DATEADD(MINUTE, -(20 + @roll % 60), @caRa); -- ve som

                    SET @tre = CASE WHEN @vao > DATEADD(MINUTE, @phutChoPhep, @caVao)
                                    THEN DATEDIFF(MINUTE, @caVao, @vao) ELSE 0 END;
                    SET @som = CASE WHEN @ra < @caRa THEN DATEDIFF(MINUTE, @ra, @caRa) ELSE 0 END;

                    SET @tu  = CASE WHEN @vao < @caVao THEN @caVao ELSE @vao END;
                    SET @den = CASE WHEN @ra > @caRa THEN @caRa ELSE @ra END;
                    SET @lam = CASE WHEN @den > @tu THEN DATEDIFF(MINUTE, @tu, @den) ELSE 0 END;
                    IF @lam > 0 AND @trua1 IS NOT NULL AND @trua2 IS NOT NULL
                    BEGIN
                        SET @tru1 = CASE WHEN @tu > @trua1 THEN @tu ELSE @trua1 END;
                        SET @tru2 = CASE WHEN @den < @trua2 THEN @den ELSE @trua2 END;
                        IF @tru2 > @tru1 SET @lam = @lam - DATEDIFF(MINUTE, @tru1, @tru2);
                    END;

                    SET @trangThai = CASE
                        WHEN @tre > 0 AND @som > 0 THEN N'TRE_VA_VE_SOM'
                        WHEN @tre > 0 THEN N'DI_TRE'
                        WHEN @som > 0 THEN N'VE_SOM'
                        ELSE N'DUNG_GIO' END;

                    INSERT INTO dbo.cham_cong
                        (nguoi_dung_id, ngay_lam, cham_vao, cham_ra, trang_thai,
                         so_phut_tre, so_phut_ve_som, so_phut_lam, da_dieu_chinh, ghi_chu)
                    VALUES (@maNguoi, @d, @vao, @ra, @trangThai, @tre, @som,
                            CASE WHEN @lam < 0 THEN 0 ELSE @lam END, 0, NULL);
                END;
            END;
        END;
        SET @i = @i - 1;
    END;
    SET @stt = @stt + 1;
END;

/* ---------------------------------------------------------------------
   7. Don cho duyet va don tang ca de demo man Duyet don
   --------------------------------------------------------------------- */
DECLARE @ngayMai DATE = DATEADD(DAY, 1, @homNay);
WHILE DATEDIFF(DAY, '19000101', @ngayMai) % 7 >= 5
      OR EXISTS (SELECT 1 FROM dbo.ngay_le WHERE ngay = @ngayMai)
    SET @ngayMai = DATEADD(DAY, 1, @ngayMai);

DECLARE @tuanSau DATE = DATEADD(DAY, 7, @homNay);
WHILE DATEDIFF(DAY, '19000101', @tuanSau) % 7 >= 5
      OR EXISTS (SELECT 1 FROM dbo.ngay_le WHERE ngay = @tuanSau)
    SET @tuanSau = DATEADD(DAY, 1, @tuanSau);

DECLARE @namNgayTruoc DATE = DATEADD(DAY, -5, @homNay);
WHILE DATEDIFF(DAY, '19000101', @namNgayTruoc) % 7 >= 5
      OR EXISTS (SELECT 1 FROM dbo.ngay_le WHERE ngay = @namNgayTruoc)
    SET @namNgayTruoc = DATEADD(DAY, -1, @namNgayTruoc);

DECLARE @bayGio DATETIME2(6) = SYSDATETIME();

-- Don nghi phep nam cua nhanvien1, cho truong phong CNTT duyet
INSERT INTO dbo.don_nghi
    (loai_nghi, nguoi_dung_id, ngay_bat_dau, ngay_ket_thuc, so_ngay, ly_do, trang_thai, ngay_tao)
VALUES ('PHEP_NAM', @nhanVien1, @tuanSau, @tuanSau, 1, N'Việc gia đình', N'CHO_DUYET', @bayGio);

-- Don nghi om cua nhanvien2, cho truong phong CNTT duyet
INSERT INTO dbo.don_nghi
    (loai_nghi, nguoi_dung_id, ngay_bat_dau, ngay_ket_thuc, so_ngay, ly_do, trang_thai, ngay_tao)
VALUES ('NGHI_OM', @nhanVien2, @ngayMai, @ngayMai, 1, N'Đi khám răng', N'CHO_DUYET', @bayGio);

-- Don tang ca cho duyet va don tang ca da duyet cua nhanvien1
INSERT INTO dbo.don_tang_ca
    (nguoi_dung_id, ngay_lam, gio_bat_dau, gio_ket_thuc, so_gio, he_so, ly_do, trang_thai,
     nguoi_duyet_id, ghi_chu_duyet, ngay_tao, ngay_duyet)
VALUES
    (@nhanVien1, @ngayMai,      '17:30', '19:30', 2.0, @heSoTangCa,
     N'Hoàn thiện báo cáo cuối tháng', N'CHO_DUYET', NULL,     NULL, @bayGio, NULL),
    (@nhanVien1, @namNgayTruoc, '18:00', '20:00', 2.0, @heSoTangCa,
     N'Hỗ trợ triển khai hệ thống',    N'DA_DUYET',  @quanLy1, NULL, @bayGio, @bayGio);

COMMIT TRANSACTION;

PRINT N'Đã nạp dữ liệu mẫu:';
SELECT N'nguoi_dung' AS bang, COUNT(*) AS so_dong FROM dbo.nguoi_dung
UNION ALL SELECT N'phong_ban', COUNT(*) FROM dbo.phong_ban
UNION ALL SELECT N'ca_lam_viec', COUNT(*) FROM dbo.ca_lam_viec
UNION ALL SELECT N'ngay_le', COUNT(*) FROM dbo.ngay_le
UNION ALL SELECT N'cham_cong', COUNT(*) FROM dbo.cham_cong
UNION ALL SELECT N'don_nghi', COUNT(*) FROM dbo.don_nghi
UNION ALL SELECT N'don_tang_ca', COUNT(*) FROM dbo.don_tang_ca;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
