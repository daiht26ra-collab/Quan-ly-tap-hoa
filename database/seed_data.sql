USE quan_ly_tap_hoa;
GO

-- Dọn sạch dữ liệu cũ (nếu có) theo đúng thứ tự khóa ngoại
DELETE FROM chi_tiet_hoa_don;
DELETE FROM hoa_don;
DELETE FROM san_pham;
DELETE FROM nhan_vien;
GO

-- 1. Thêm Nhân viên mẫu
INSERT INTO nhan_vien (ma_nv, ho_ten, so_dien_thoai, chuc_vu, luong) VALUES
('NV01', N'Nguyễn Minh Tuấn', '0905111222', N'Quản lý cửa hàng', 12000000),
('NV02', N'Lê Thị Thu Hà',    '0914333444', N'Thu ngân',          7500000),
('NV03', N'Trần Quốc Bảo',    '0935555666', N'Nhân viên kho',     8000000);
GO

-- 2. Thêm Sản phẩm mẫu (Đủ 3 nhóm: THUC_PHAM, DO_GIA_DUNG, NUOC_GIAI_KHAT)
INSERT INTO san_pham (ma_sp, ten_sp, gia, so_luong_ton, don_vi_tinh, loai, han_su_dung, bao_hanh_thang, dung_tich_ml) VALUES
('TP01', N'Sữa tươi Vinamilk 100% 1L', 34000,  40, N'Hộp',  'THUC_PHAM',      '2027-06-15', NULL, NULL),
('TP02', N'Mì Hảo Hảo tôm chua cay',   4500, 120, N'Gói',  'THUC_PHAM',      '2027-08-20', NULL, NULL),
('TP03', N'Gạo ST25 túi 5kg',        165000,  25, N'Túi',  'THUC_PHAM',      '2027-04-30', NULL, NULL),
('GD01', N'Nồi cơm điện Sharp 1.8L', 890000,   8, N'Cái',  'DO_GIA_DUNG',    NULL,         12,   NULL),
('GD02', N'Ấm siêu tốc Sunhouse 1.7L',245000,  15, N'Cái',  'DO_GIA_DUNG',    NULL,         12,   NULL),
('GD03', N'Bộ 6 ly thủy tinh Luminarc',95000, 20, N'Bộ',   'DO_GIA_DUNG',    NULL,          0,   NULL),
('NGK01',N'Coca Cola lon 330ml',      10000,  80, N'Lon',  'NUOC_GIAI_KHAT', NULL,         NULL,  330),
('NGK02',N'Trà xanh Không Độ 500ml',  11000,  60, N'Chai', 'NUOC_GIAI_KHAT', NULL,         NULL,  500),
('NGK03',N'Nước khoáng Lavie 1.5L',   12000,  50, N'Chai', 'NUOC_GIAI_KHAT', NULL,         NULL, 1500);
GO

-- 3. Thêm 2 Hóa đơn mẫu
INSERT INTO hoa_don (ma_hd, ngay_lap, ma_nv) VALUES
('HD001', GETDATE(), 'NV02'),
('HD002', GETDATE(), 'NV02');
GO

INSERT INTO chi_tiet_hoa_don (ma_hd, ma_sp, so_luong, don_gia) VALUES
('HD001', 'TP01',  2, 34000),
('HD001', 'TP02', 10,  4500),
('HD001', 'NGK01', 6, 10000),
('HD002', 'GD02',  1, 245000),
('HD002', 'NGK02', 4, 11000);
GO