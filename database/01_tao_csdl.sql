/* =====================================================================
   HE THONG WEBSITE QUAN LY CHAM CONG NHAN VIEN
   Script 01: Tao co so du lieu ChamCongDB va cac bang (Microsoft SQL Server)

   Cach chay: mo bang SQL Server Management Studio roi bam Execute (F5),
   hoac: sqlcmd -S localhost -E -f 65001 -i 01_tao_csdl.sql
   Chay lai nhieu lan khong mat du lieu: bang da co thi bo qua.
   CSDL tao boi ban truoc 21/11/2026 duoc cap nhat o muc 12.

   Cau truc bang khop dung cac lop entity trong package com.ptit.chamcong.model
   (Hibernate cung tu tao duoc cac bang nay khi chay ung dung voi
   spring.jpa.hibernate.ddl-auto=update).

   Thiet ke ke thua (Single Table):
     - nguoi_dung : mot bang cho NhanVien, QuanLy, QuanTriVien (3 actor);
                    cot loai_nguoi_dung phan biet loai.
     - don_nghi   : mot bang cho NghiPhepNam, NghiOm, NghiKhongLuong;
                    cot loai_nghi phan biet loai don.
   ===================================================================== */

IF DB_ID(N'ChamCongDB') IS NULL
    CREATE DATABASE ChamCongDB;
GO

USE ChamCongDB;
GO

/* ---------------------------------------------------------------------
   1. Cau hinh quy dinh (luon chi co 1 dong, id = 1) — lop CauHinhHeThong
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.cau_hinh_he_thong', N'U') IS NULL
CREATE TABLE dbo.cau_hinh_he_thong (
    id                   BIGINT     NOT NULL,
    so_phut_tre_cho_phep INT        NOT NULL,  -- so phut di tre cho phep
    he_so_tang_ca        FLOAT(53)  NOT NULL,  -- he so tang ca
    so_ngay_phep_nam     INT        NOT NULL,  -- so ngay phep nam
    CONSTRAINT PK_cau_hinh_he_thong PRIMARY KEY (id)
);
GO

/* ---------------------------------------------------------------------
   2. Ca lam viec — lop CaLamViec
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.ca_lam_viec', N'U') IS NULL
CREATE TABLE dbo.ca_lam_viec (
    id                BIGINT IDENTITY(1,1) NOT NULL,
    ten               NVARCHAR(100)        NOT NULL,
    gio_bat_dau       TIME                 NOT NULL,  -- gio vao
    gio_ket_thuc      TIME                 NOT NULL,  -- gio ra
    gio_nghi_trua     TIME                 NULL,      -- bat dau nghi trua (ca khong nghi trua thi NULL)
    gio_het_nghi_trua TIME                 NULL,      -- ket thuc nghi trua
    CONSTRAINT PK_ca_lam_viec PRIMARY KEY (id)
);
GO

/* ---------------------------------------------------------------------
   3. Phong ban — lop PhongBan
      (quan_ly_id tro toi nguoi_dung: khoa ngoai them o muc 10
       vi nguoi_dung va phong_ban tro vong vao nhau)
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.phong_ban', N'U') IS NULL
CREATE TABLE dbo.phong_ban (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    ten        NVARCHAR(100)        NOT NULL,
    mo_ta      NVARCHAR(255)        NULL,
    quan_ly_id BIGINT               NULL,      -- truong phong
    CONSTRAINT PK_phong_ban PRIMARY KEY (id)
);
GO

/* ---------------------------------------------------------------------
   4. Nguoi dung (nhan vien, quan ly, quan tri vien) — lop NguoiDung va cac lop con
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.nguoi_dung', N'U') IS NULL
CREATE TABLE dbo.nguoi_dung (
    id              BIGINT IDENTITY(1,1) NOT NULL,
    loai_nguoi_dung VARCHAR(20)          NOT NULL,  -- loai nguoi dung (cot phan biet lop con)
    ten_dang_nhap   NVARCHAR(50)         NOT NULL,
    mat_khau        NVARCHAR(100)        NOT NULL,  -- ma bam BCrypt, khong luu mat khau goc
    ho_ten          NVARCHAR(100)        NOT NULL,
    email           NVARCHAR(100)        NULL,
    so_dien_thoai   NVARCHAR(20)         NULL,
    hoat_dong       BIT                  NOT NULL,  -- 0 = tai khoan bi khoa
    ngay_vao_lam    DATE                 NULL,
    phong_ban_id    BIGINT               NULL,
    ca_lam_viec_id  BIGINT               NULL,      -- chi nhan vien cham cong; quan ly, quan tri vien NULL
    CONSTRAINT PK_nguoi_dung PRIMARY KEY (id),
    CONSTRAINT CK_nguoi_dung_loai CHECK (loai_nguoi_dung IN ('NHAN_VIEN', 'QUAN_LY', 'QUAN_TRI'))
);
GO

/* ---------------------------------------------------------------------
   5. Ngay le — lop NgayLe
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.ngay_le', N'U') IS NULL
CREATE TABLE dbo.ngay_le (
    id   BIGINT IDENTITY(1,1) NOT NULL,
    ngay DATE                 NOT NULL,
    ten  NVARCHAR(100)        NOT NULL,
    CONSTRAINT PK_ngay_le PRIMARY KEY (id)
);
GO

/* ---------------------------------------------------------------------
   6. Cham cong (moi nguoi toi da 1 dong moi ngay) — lop ChamCong
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.cham_cong', N'U') IS NULL
CREATE TABLE dbo.cham_cong (
    id             BIGINT IDENTITY(1,1) NOT NULL,
    nguoi_dung_id  BIGINT               NOT NULL,
    ngay_lam       DATE                 NOT NULL,
    cham_vao       TIME                 NULL,      -- gio check-in
    cham_ra        TIME                 NULL,      -- gio check-out
    trang_thai     NVARCHAR(20)         NOT NULL,
    so_phut_tre    INT                  NOT NULL,  -- so phut di tre
    so_phut_ve_som INT                  NOT NULL,  -- so phut ve som
    so_phut_lam    INT                  NOT NULL,  -- so phut lam viec trong ca (da tru nghi trua)
    da_dieu_chinh  BIT                  NOT NULL,  -- 1 = do quan ly dieu chinh / bo sung
    ghi_chu        NVARCHAR(255)        NULL,
    CONSTRAINT PK_cham_cong PRIMARY KEY (id),
    CONSTRAINT CK_cham_cong_trang_thai CHECK (trang_thai IN
        ('DUNG_GIO', 'DI_TRE', 'VE_SOM', 'TRE_VA_VE_SOM', 'VANG',
         'NGHI_PHEP', 'CUOI_TUAN', 'NGAY_LE', 'CHUA_CHAM'))
);
GO

/* ---------------------------------------------------------------------
   7. Don xin nghi — lop DonNghi va cac lop con
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.don_nghi', N'U') IS NULL
CREATE TABLE dbo.don_nghi (
    id             BIGINT IDENTITY(1,1) NOT NULL,
    loai_nghi      VARCHAR(20)          NOT NULL,  -- loai don (cot phan biet lop con)
    nguoi_dung_id  BIGINT               NOT NULL,  -- nguoi gui don
    ngay_bat_dau   DATE                 NOT NULL,
    ngay_ket_thuc  DATE                 NOT NULL,
    so_ngay        INT                  NOT NULL,  -- so ngay lam viec trong khoang nghi
    ly_do          NVARCHAR(500)        NOT NULL,
    trang_thai     NVARCHAR(20)         NOT NULL,
    nguoi_duyet_id BIGINT               NULL,      -- nguoi duyet
    ghi_chu_duyet  NVARCHAR(500)        NULL,
    ngay_tao       DATETIME2(6)         NOT NULL,
    ngay_duyet     DATETIME2(6)         NULL,
    CONSTRAINT PK_don_nghi PRIMARY KEY (id),
    CONSTRAINT CK_don_nghi_loai CHECK (loai_nghi IN ('PHEP_NAM', 'NGHI_OM', 'KHONG_LUONG')),
    CONSTRAINT CK_don_nghi_trang_thai CHECK (trang_thai IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI'))
);
GO

/* ---------------------------------------------------------------------
   8. Don dang ky tang ca — lop DonTangCa
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.don_tang_ca', N'U') IS NULL
CREATE TABLE dbo.don_tang_ca (
    id             BIGINT IDENTITY(1,1) NOT NULL,
    nguoi_dung_id  BIGINT               NOT NULL,
    ngay_lam       DATE                 NOT NULL,
    gio_bat_dau    TIME                 NOT NULL,
    gio_ket_thuc   TIME                 NOT NULL,
    so_gio         FLOAT(53)            NOT NULL,  -- so gio tang ca
    he_so          FLOAT(53)            NOT NULL,  -- he so tai thoi diem dang ky
    ly_do          NVARCHAR(500)        NOT NULL,
    trang_thai     NVARCHAR(20)         NOT NULL,
    nguoi_duyet_id BIGINT               NULL,
    ghi_chu_duyet  NVARCHAR(500)        NULL,
    ngay_tao       DATETIME2(6)         NOT NULL,
    ngay_duyet     DATETIME2(6)         NULL,
    CONSTRAINT PK_don_tang_ca PRIMARY KEY (id),
    CONSTRAINT CK_don_tang_ca_trang_thai CHECK (trang_thai IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI'))
);
GO

/* ---------------------------------------------------------------------
   9. Rang buoc duy nhat
      Giu dung ten Hibernate sinh ra (UK...) de khi ung dung chay voi
      ddl-auto=update, Hibernate nhan ra rang buoc da co va khong tao trung.
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.UKc0hmlvgvwkp6fwsmeniac2fgu', N'UQ') IS NULL
    ALTER TABLE dbo.cham_cong ADD CONSTRAINT UKc0hmlvgvwkp6fwsmeniac2fgu UNIQUE (nguoi_dung_id, ngay_lam); -- 1 nguoi 1 dong/ngay
IF OBJECT_ID(N'dbo.UKj88m6rngse1jpewxp24ifdfdy', N'UQ') IS NULL
    ALTER TABLE dbo.phong_ban ADD CONSTRAINT UKj88m6rngse1jpewxp24ifdfdy UNIQUE (ten);
IF OBJECT_ID(N'dbo.UKmh6lindrm0xuv3art79l8snc4', N'UQ') IS NULL
    ALTER TABLE dbo.ngay_le ADD CONSTRAINT UKmh6lindrm0xuv3art79l8snc4 UNIQUE (ngay);
IF OBJECT_ID(N'dbo.UKav3fx2aahi250dvswmmqebbh', N'UQ') IS NULL
    ALTER TABLE dbo.ca_lam_viec ADD CONSTRAINT UKav3fx2aahi250dvswmmqebbh UNIQUE (ten);
IF OBJECT_ID(N'dbo.UKo0s268lrp9is6o1e4ek6m1lc6', N'UQ') IS NULL
    ALTER TABLE dbo.nguoi_dung ADD CONSTRAINT UKo0s268lrp9is6o1e4ek6m1lc6 UNIQUE (ten_dang_nhap);
GO

/* ---------------------------------------------------------------------
   10. Khoa ngoai
   --------------------------------------------------------------------- */
IF OBJECT_ID(N'dbo.FK_nguoi_dung_phong_ban', N'F') IS NULL
    ALTER TABLE dbo.nguoi_dung ADD CONSTRAINT FK_nguoi_dung_phong_ban
        FOREIGN KEY (phong_ban_id) REFERENCES dbo.phong_ban (id);
IF OBJECT_ID(N'dbo.FK_nguoi_dung_ca_lam_viec', N'F') IS NULL
    ALTER TABLE dbo.nguoi_dung ADD CONSTRAINT FK_nguoi_dung_ca_lam_viec
        FOREIGN KEY (ca_lam_viec_id) REFERENCES dbo.ca_lam_viec (id);
IF OBJECT_ID(N'dbo.FK_phong_ban_quan_ly', N'F') IS NULL
    ALTER TABLE dbo.phong_ban ADD CONSTRAINT FK_phong_ban_quan_ly
        FOREIGN KEY (quan_ly_id) REFERENCES dbo.nguoi_dung (id);
IF OBJECT_ID(N'dbo.FK_cham_cong_nguoi_dung', N'F') IS NULL
    ALTER TABLE dbo.cham_cong ADD CONSTRAINT FK_cham_cong_nguoi_dung
        FOREIGN KEY (nguoi_dung_id) REFERENCES dbo.nguoi_dung (id);
IF OBJECT_ID(N'dbo.FK_don_nghi_nguoi_dung', N'F') IS NULL
    ALTER TABLE dbo.don_nghi ADD CONSTRAINT FK_don_nghi_nguoi_dung
        FOREIGN KEY (nguoi_dung_id) REFERENCES dbo.nguoi_dung (id);
IF OBJECT_ID(N'dbo.FK_don_nghi_nguoi_duyet', N'F') IS NULL
    ALTER TABLE dbo.don_nghi ADD CONSTRAINT FK_don_nghi_nguoi_duyet
        FOREIGN KEY (nguoi_duyet_id) REFERENCES dbo.nguoi_dung (id);
IF OBJECT_ID(N'dbo.FK_don_tang_ca_nguoi_dung', N'F') IS NULL
    ALTER TABLE dbo.don_tang_ca ADD CONSTRAINT FK_don_tang_ca_nguoi_dung
        FOREIGN KEY (nguoi_dung_id) REFERENCES dbo.nguoi_dung (id);
IF OBJECT_ID(N'dbo.FK_don_tang_ca_nguoi_duyet', N'F') IS NULL
    ALTER TABLE dbo.don_tang_ca ADD CONSTRAINT FK_don_tang_ca_nguoi_duyet
        FOREIGN KEY (nguoi_duyet_id) REFERENCES dbo.nguoi_dung (id);
GO

/* ---------------------------------------------------------------------
   11. Chi muc cho cac truy van hay dung (lich su cham cong, don theo nguoi)
   --------------------------------------------------------------------- */
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_cham_cong_ngay_lam')
    CREATE INDEX IX_cham_cong_ngay_lam ON dbo.cham_cong (ngay_lam);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_don_nghi_nguoi_dung_ngay')
    CREATE INDEX IX_don_nghi_nguoi_dung_ngay ON dbo.don_nghi (nguoi_dung_id, ngay_bat_dau, ngay_ket_thuc);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_don_nghi_trang_thai')
    CREATE INDEX IX_don_nghi_trang_thai ON dbo.don_nghi (trang_thai);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_don_tang_ca_nguoi_dung_ngay')
    CREATE INDEX IX_don_tang_ca_nguoi_dung_ngay ON dbo.don_tang_ca (nguoi_dung_id, ngay_lam);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_don_tang_ca_trang_thai')
    CREATE INDEX IX_don_tang_ca_trang_thai ON dbo.don_tang_ca (trang_thai);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_nguoi_dung_phong_ban')
    CREATE INDEX IX_nguoi_dung_phong_ban ON dbo.nguoi_dung (phong_ban_id);
GO

/* ---------------------------------------------------------------------
   12. Cap nhat CSDL tao boi ban truoc 21/11/2026 (bo phan lam them so voi
       phieu dang ky de tai). CSDL moi tao bang script nay thi khong doi gi.
   --------------------------------------------------------------------- */
-- 3 he so tang ca (ngay thuong / cuoi tuan / ngay le) -> 1 he so: giu gia tri ngay thuong
IF COL_LENGTH(N'dbo.cau_hinh_he_thong', N'he_so_tang_ca') IS NULL
   AND COL_LENGTH(N'dbo.cau_hinh_he_thong', N'he_so_ngay_thuong') IS NOT NULL
    EXEC sys.sp_rename N'dbo.cau_hinh_he_thong.he_so_ngay_thuong', N'he_so_tang_ca', N'COLUMN';
GO

-- Bo cot khong con dung, kem rang buoc CHECK / DEFAULT tren cot do
DECLARE @cotBo TABLE (bang SYSNAME, cot SYSNAME);
INSERT INTO @cotBo (bang, cot) VALUES
    (N'cau_hinh_he_thong', N'he_so_cuoi_tuan'),
    (N'cau_hinh_he_thong', N'he_so_ngay_le'),
    (N'ca_lam_viec',       N'hoat_dong'),     -- bat/tat ca lam viec
    (N'don_tang_ca',       N'loai_tang_ca');  -- loai ngay tang ca
DECLARE @bang SYSNAME, @cot SYSNAME, @maBang INT, @maCot INT, @sql NVARCHAR(MAX);
DECLARE dsCot CURSOR LOCAL FAST_FORWARD FOR SELECT bang, cot FROM @cotBo;
OPEN dsCot;
FETCH NEXT FROM dsCot INTO @bang, @cot;
WHILE @@FETCH_STATUS = 0
BEGIN
    IF COL_LENGTH(N'dbo.' + @bang, @cot) IS NOT NULL
    BEGIN
        SET @maBang = OBJECT_ID(N'dbo.' + @bang);
        SET @maCot = COLUMNPROPERTY(@maBang, @cot, 'ColumnId');
        SET @sql = N'';
        SELECT @sql += N'ALTER TABLE dbo.' + QUOTENAME(@bang) + N' DROP CONSTRAINT ' + QUOTENAME(k.name) + N'; '
        FROM sys.check_constraints k
        WHERE k.parent_object_id = @maBang
          AND (k.parent_column_id = @maCot OR k.definition LIKE N'%' + QUOTENAME(@cot) + N'%');
        SELECT @sql += N'ALTER TABLE dbo.' + QUOTENAME(@bang) + N' DROP CONSTRAINT ' + QUOTENAME(k.name) + N'; '
        FROM sys.default_constraints k
        WHERE k.parent_object_id = @maBang AND k.parent_column_id = @maCot;
        SET @sql += N'ALTER TABLE dbo.' + QUOTENAME(@bang) + N' DROP COLUMN ' + QUOTENAME(@cot) + N';';
        EXEC sys.sp_executesql @sql;
    END;
    FETCH NEXT FROM dsCot INTO @bang, @cot;
END;
CLOSE dsCot;
DEALLOCATE dsCot;
GO

-- 3 loai nhan vien (toan thoi gian / ban thoi gian / thuc tap) -> mot loai NHAN_VIEN
IF OBJECT_ID(N'dbo.CK_nguoi_dung_loai', N'C') IS NOT NULL
   AND OBJECT_DEFINITION(OBJECT_ID(N'dbo.CK_nguoi_dung_loai')) LIKE N'%TOAN_THOI_GIAN%'
    ALTER TABLE dbo.nguoi_dung DROP CONSTRAINT CK_nguoi_dung_loai;
UPDATE dbo.nguoi_dung SET loai_nguoi_dung = 'NHAN_VIEN'
WHERE loai_nguoi_dung IN ('TOAN_THOI_GIAN', 'BAN_THOI_GIAN', 'THUC_TAP');
-- Quan ly khong cham cong: bo ca lam viec va phong ban (truong phong gan o bang phong_ban)
UPDATE dbo.nguoi_dung SET ca_lam_viec_id = NULL, phong_ban_id = NULL
WHERE loai_nguoi_dung = 'QUAN_LY' AND (ca_lam_viec_id IS NOT NULL OR phong_ban_id IS NOT NULL);
IF OBJECT_ID(N'dbo.CK_nguoi_dung_loai', N'C') IS NULL
    ALTER TABLE dbo.nguoi_dung ADD CONSTRAINT CK_nguoi_dung_loai
        CHECK (loai_nguoi_dung IN ('NHAN_VIEN', 'QUAN_LY', 'QUAN_TRI'));
GO

PRINT N'Đã tạo xong cơ sở dữ liệu ChamCongDB.';
GO
