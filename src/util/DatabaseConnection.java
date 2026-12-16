package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {
    private static String url = "jdbc:sqlite:qltaphoa.db";
    private static String user = "";
    private static String password = "";

    static {
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            Properties props = new Properties();
            props.load(fis);
            String propUrl = props.getProperty("url");
            if (propUrl != null && !propUrl.trim().isEmpty()) {
                url = propUrl.trim();
            }
            user = props.getProperty("user", "");
            password = props.getProperty("password", "");
        } catch (IOException e) {
            System.out.println("Su dung cau hinh SQLite mac dinh: " + url);
        }

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Loi: Khong tim thay driver SQLite JDBC trong thu muc lib/!");
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = (user == null || user.isEmpty())
                ? DriverManager.getConnection(url)
                : DriverManager.getConnection(url, user, password);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initDatabase() {
        String[] ddl = {
            """
            CREATE TABLE IF NOT EXISTS san_pham (
                ma_sp TEXT PRIMARY KEY,
                ten_sp TEXT NOT NULL,
                gia REAL NOT NULL CHECK (gia >= 0),
                so_luong_ton INTEGER NOT NULL CHECK (so_luong_ton >= 0),
                don_vi_tinh TEXT NOT NULL,
                loai TEXT NOT NULL CHECK (loai IN ('THUC_PHAM', 'DO_GIA_DUNG', 'NUOC_GIAI_KHAT')),
                han_su_dung TEXT NULL,
                bao_hanh_thang INTEGER NULL CHECK (bao_hanh_thang IS NULL OR bao_hanh_thang >= 0),
                dung_tich_ml INTEGER NULL CHECK (dung_tich_ml IS NULL OR dung_tich_ml > 0)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS nhan_vien (
                ma_nv TEXT PRIMARY KEY,
                ho_ten TEXT NOT NULL,
                so_dien_thoai TEXT NOT NULL CHECK (length(so_dien_thoai) = 10 AND so_dien_thoai NOT GLOB '*[^0-9]*'),
                chuc_vu TEXT NOT NULL,
                luong REAL NOT NULL CHECK (luong >= 0)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS hoa_don (
                ma_hd TEXT PRIMARY KEY,
                ngay_lap TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                ma_nv TEXT NOT NULL,
                FOREIGN KEY (ma_nv) REFERENCES nhan_vien(ma_nv)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS chi_tiet_hoa_don (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ma_hd TEXT NOT NULL,
                ma_sp TEXT NOT NULL,
                so_luong INTEGER NOT NULL CHECK (so_luong > 0),
                don_gia REAL NOT NULL CHECK (don_gia >= 0),
                FOREIGN KEY (ma_hd) REFERENCES hoa_don(ma_hd) ON DELETE CASCADE,
                FOREIGN KEY (ma_sp) REFERENCES san_pham(ma_sp)
            );
            """
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String sql : ddl) {
                stmt.execute(sql);
            }

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM nhan_vien");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("""
                    INSERT INTO nhan_vien (ma_nv, ho_ten, so_dien_thoai, chuc_vu, luong) VALUES
                    ('NV01', 'Nguyễn Minh Tuấn', '0905111222', 'Quản lý cửa hàng', 12000000),
                    ('NV02', 'Lê Thị Thu Hà',    '0914333444', 'Thu ngân',          7500000),
                    ('NV03', 'Trần Quốc Bảo',    '0935555666', 'Nhân viên kho',     8000000);
                """);

                stmt.execute("""
                    INSERT INTO san_pham (ma_sp, ten_sp, gia, so_luong_ton, don_vi_tinh, loai, han_su_dung, bao_hanh_thang, dung_tich_ml) VALUES
                    ('TP01',  'Sữa tươi Vinamilk 100% 1L', 34000,  40, 'Hộp',  'THUC_PHAM',      '2027-06-15', NULL, NULL),
                    ('TP02',  'Mì Hảo Hảo tôm chua cay',    4500, 120, 'Gói',  'THUC_PHAM',      '2027-08-20', NULL, NULL),
                    ('TP03',  'Gạo ST25 túi 5kg',         165000,  25, 'Túi',  'THUC_PHAM',      '2027-04-30', NULL, NULL),
                    ('GD01',  'Nồi cơm điện Sharp 1.8L',  890000,   8, 'Cái',  'DO_GIA_DUNG',    NULL,         12,   NULL),
                    ('GD02',  'Ấm siêu tốc Sunhouse 1.7L',245000,  15, 'Cái',  'DO_GIA_DUNG',    NULL,         12,   NULL),
                    ('GD03',  'Bộ 6 ly thủy tinh Luminarc',95000,  20, 'Bộ',   'DO_GIA_DUNG',    NULL,         0,    NULL),
                    ('NGK01', 'Coca Cola lon 330ml',       10000,  80, 'Lon',  'NUOC_GIAI_KHAT', NULL,         NULL, 330),
                    ('NGK02', 'Trà xanh Không Độ 500ml',   11000,  60, 'Chai', 'NUOC_GIAI_KHAT', NULL,         NULL, 500),
                    ('NGK03', 'Nước khoáng Lavie 1.5L',    12000,  50, 'Chai', 'NUOC_GIAI_KHAT', NULL,         NULL, 1500);
                """);

                stmt.execute("""
                    INSERT INTO hoa_don (ma_hd, ngay_lap, ma_nv) VALUES
                    ('HD001', datetime('now', 'localtime'), 'NV02'),
                    ('HD002', datetime('now', 'localtime'), 'NV02');
                """);

                stmt.execute("""
                    INSERT INTO chi_tiet_hoa_don (ma_hd, ma_sp, so_luong, don_gia) VALUES
                    ('HD001', 'TP01',  2, 34000),
                    ('HD001', 'TP02', 10,  4500),
                    ('HD001', 'NGK01', 6, 10000),
                    ('HD002', 'GD02',  1, 245000),
                    ('HD002', 'NGK02', 4, 11000);
                """);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        initDatabase();
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("KET NOI SQLITE THANH CONG!");
            }
        } catch (SQLException e) {
            System.err.println("Ket noi that bai: " + e.getMessage());
        }
    }
}