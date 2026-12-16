-- Tao database neu chua ton tai
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'quan_ly_tap_hoa')
BEGIN
    CREATE DATABASE quan_ly_tap_hoa;
END
GO

USE quan_ly_tap_hoa;
GO

-- Xoa bang cu theo thu tu tu bang con den bang cha (tranh loi khoa ngoai)
IF OBJECT_ID('dbo.chi_tiet_hoa_don', 'U') IS NOT NULL DROP TABLE dbo.chi_tiet_hoa_don;
IF OBJECT_ID('dbo.hoa_don', 'U') IS NOT NULL DROP TABLE dbo.hoa_don;
IF OBJECT_ID('dbo.san_pham', 'U') IS NOT NULL DROP TABLE dbo.san_pham;
IF OBJECT_ID('dbo.nhan_vien', 'U') IS NOT NULL DROP TABLE dbo.nhan_vien;
GO

-- 1. Bang san_pham (Gop chung 3 loai: THUC_PHAM, DO_GIA_DUNG, NUOC_GIAI_KHAT)
CREATE TABLE san_pham (
    ma_sp VARCHAR(20) PRIMARY KEY,
    ten_sp NVARCHAR(150) NOT NULL,
    gia DECIMAL(18, 2) NOT NULL CHECK (gia >= 0),
    so_luong_ton INT NOT NULL CHECK (so_luong_ton >= 0),
    don_vi_tinh NVARCHAR(30) NOT NULL,
    loai VARCHAR(20) NOT NULL CHECK (loai IN ('THUC_PHAM', 'DO_GIA_DUNG', 'NUOC_GIAI_KHAT')),
    han_su_dung DATE NULL,
    bao_hanh_thang INT NULL CHECK (bao_hanh_thang IS NULL OR bao_hanh_thang >= 0),
    dung_tich_ml INT NULL CHECK (dung_tich_ml IS NULL OR dung_tich_ml > 0)
);
GO

-- 2. Bang nhan_vien
CREATE TABLE nhan_vien (
    ma_nv VARCHAR(20) PRIMARY KEY,
    ho_ten NVARCHAR(100) NOT NULL,
    so_dien_thoai VARCHAR(10) NOT NULL CHECK (LEN(so_dien_thoai) = 10 AND so_dien_thoai NOT LIKE '%[^0-9]%'),
    chuc_vu NVARCHAR(50) NOT NULL,
    luong DECIMAL(18, 2) NOT NULL CHECK (luong >= 0)
);
GO

-- 3. Bang hoa_don (Khong co khach hang)
CREATE TABLE hoa_don (
    ma_hd VARCHAR(20) PRIMARY KEY,
    ngay_lap DATETIME2 NOT NULL DEFAULT GETDATE(),
    ma_nv VARCHAR(20) NOT NULL,
    CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (ma_nv) REFERENCES nhan_vien(ma_nv)
);
GO

-- 4. Bang chi_tiet_hoa_don
CREATE TABLE chi_tiet_hoa_don (
    id INT IDENTITY(1,1) PRIMARY KEY,
    ma_hd VARCHAR(20) NOT NULL,
    ma_sp VARCHAR(20) NOT NULL,
    so_luong INT NOT NULL CHECK (so_luong > 0),
    don_gia DECIMAL(18, 2) NOT NULL CHECK (don_gia >= 0),
    CONSTRAINT FK_CTHD_HoaDon FOREIGN KEY (ma_hd) REFERENCES hoa_don(ma_hd) ON DELETE CASCADE,
    CONSTRAINT FK_CTHD_SanPham FOREIGN KEY (ma_sp) REFERENCES san_pham(ma_sp)
);
GO