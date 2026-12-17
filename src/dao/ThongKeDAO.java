package dao;

import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ThongKeDAO {

    // 1. Thong ke tong doanh thu va so luong hoa don trong khoang ngay [tuNgay, denNgay]
    public double[] thongKeDoanhThu(LocalDate tuNgay, LocalDate denNgay) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT hd.ma_hd) AS so_hoa_don, " +
                     "       COALESCE(SUM(ct.so_luong * ct.don_gia), 0) AS tong_doanh_thu " +
                     "FROM hoa_don hd " +
                     "LEFT JOIN chi_tiet_hoa_don ct ON hd.ma_hd = ct.ma_hd " +
                     "WHERE date(hd.ngay_lap) BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tuNgay.toString());
            ps.setString(2, denNgay.toString());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double soHoaDon = rs.getInt("so_hoa_don");
                    double tongDoanhThu = rs.getDouble("tong_doanh_thu");
                    return new double[]{soHoaDon, tongDoanhThu};
                }
            }
        }
        return new double[]{0, 0};
    }

    // 2. Top N san pham ban chay nhat
    public List<String> getTopSanPhamBanChay(int topN) throws SQLException {
        List<String> ketQua = new ArrayList<>();
        String sql = "SELECT sp.ma_sp, sp.ten_sp, sp.don_vi_tinh, " +
                     "       SUM(ct.so_luong) AS tong_ban, " +
                     "       SUM(ct.so_luong * ct.don_gia) AS doanh_thu " +
                     "FROM chi_tiet_hoa_don ct " +
                     "JOIN san_pham sp ON ct.ma_sp = sp.ma_sp " +
                     "GROUP BY sp.ma_sp, sp.ten_sp, sp.don_vi_tinh " +
                     "ORDER BY tong_ban DESC, doanh_thu DESC " +
                     "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, topN);
            try (ResultSet rs = ps.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    String line = String.format("#%d | %-10s | %-28s | Da ban: %4d %-6s | Doanh thu: %12.0f VND",
                            rank++,
                            rs.getString("ma_sp"),
                            rs.getString("ten_sp"),
                            rs.getInt("tong_ban"),
                            rs.getString("don_vi_tinh"),
                            rs.getDouble("doanh_thu"));
                    ketQua.add(line);
                }
            }
        }
        return ketQua;
    }

    // 3. Canh bao san pham sap het hang (so_luong_ton <= nguongCanhBao)
    public List<String> getSanPhamSapHetHang(int nguongCanhBao) throws SQLException {
        List<String> ketQua = new ArrayList<>();
        String sql = "SELECT ma_sp, ten_sp, so_luong_ton, don_vi_tinh FROM san_pham " +
                     "WHERE so_luong_ton <= ? ORDER BY so_luong_ton ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nguongCanhBao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(String.format("%-10s | %-30s | Ton kho: %3d %s",
                            rs.getString("ma_sp"),
                            rs.getString("ten_sp"),
                            rs.getInt("so_luong_ton"),
                            rs.getString("don_vi_tinh")));
                }
            }
        }
        return ketQua;
    }

    // 4. Canh bao thuc pham sap het han (trong vong soNgayToi ngay hoac da het han)
    public List<String> getThucPhamSapHetHan(int soNgayToi) throws SQLException {
        List<String> ketQua = new ArrayList<>();
        String sql = "SELECT ma_sp, ten_sp, so_luong_ton, don_vi_tinh, han_su_dung " +
                     "FROM san_pham " +
                     "WHERE loai = 'THUC_PHAM' AND han_su_dung IS NOT NULL " +
                     "  AND date(han_su_dung) <= date('now', 'localtime', '+' || ? || ' days') " +
                     "ORDER BY date(han_su_dung) ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, soNgayToi);
            try (ResultSet rs = ps.executeQuery()) {
                LocalDate homNay = LocalDate.now();
                while (rs.next()) {
                    LocalDate hsd = parseLocalDate(rs.getString("han_su_dung"));
                    if (hsd == null) continue;
                    String trangThai = hsd.isBefore(homNay) ? "DA HET HAN!" : "Sap het han";
                    ketQua.add(String.format("%-10s | %-28s | Ton: %3d %-5s | HSD: %s (%s)",
                            rs.getString("ma_sp"),
                            rs.getString("ten_sp"),
                            rs.getInt("so_luong_ton"),
                            rs.getString("don_vi_tinh"),
                            hsd,
                            trangThai));
                }
            }
        }
        return ketQua;
    }

    private LocalDate parseLocalDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.matches("\\d+")) {
            long millis = Long.parseLong(trimmed);
            return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (trimmed.length() >= 10) {
            return LocalDate.parse(trimmed.substring(0, 10));
        }
        return LocalDate.parse(trimmed);
    }
}