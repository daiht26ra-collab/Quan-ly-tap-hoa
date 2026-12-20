package dao;

import model.DoGiaDung;
import model.NuocGiaiKhat;
import model.SanPham;
import model.ThucPham;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class SanPhamDAO {

    // 1. Lay toan bo danh sach san pham
    public List<SanPham> getAll() throws SQLException {
        try (Connection cInit = DatabaseConnection.getConnection()) { damBaoCotTrangThai(cInit); }
        List<SanPham> danhSach = new ArrayList<>();
        String sql = "SELECT ma_sp, ten_sp, gia, so_luong_ton, don_vi_tinh, loai, " +
                     "han_su_dung, bao_hanh_thang, dung_tich_ml FROM san_pham WHERE TrangThai = 1 OR TrangThai IS NULL ORDER BY ma_sp";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapRowToSanPham(rs));
            }
        }
        return danhSach;
    }

    // 2. Tim san pham theo ma (Tra ve null neu khong thay)
    public SanPham findById(String maSP) throws SQLException {
        String sql = "SELECT ma_sp, ten_sp, gia, so_luong_ton, don_vi_tinh, loai, " +
                     "han_su_dung, bao_hanh_thang, dung_tich_ml FROM san_pham WHERE ma_sp = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToSanPham(rs);
                }
            }
        }
        return null;
    }

    // 3. Tim kiem gan dung theo ten san pham (ho tro tim tieng Viet co dau)
    public List<SanPham> searchByName(String keyword) throws SQLException {
        List<SanPham> ketQua = new ArrayList<>();
        String sql = "SELECT ma_sp, ten_sp, gia, so_luong_ton, don_vi_tinh, loai, " +
                     "han_su_dung, bao_hanh_thang, dung_tich_ml FROM san_pham " +
                     "WHERE ten_sp LIKE ? ORDER BY ten_sp";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(mapRowToSanPham(rs));
                }
            }
        }
        return ketQua;
    }

    // 4. Them moi mot san pham (tu dong nhan dien lop con qua instanceof)
    public boolean insert(SanPham sp) throws SQLException {
        String sql = "INSERT INTO san_pham (ma_sp, ten_sp, gia, so_luong_ton, don_vi_tinh, loai, " +
                     "han_su_dung, bao_hanh_thang, dung_tich_ml) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sp.getMaSP());
            ps.setString(2, sp.getTenSP());
            ps.setDouble(3, sp.getGia());
            ps.setInt(4, sp.getSoLuongTon());
            ps.setString(5, sp.getDonViTinh());
            setSubclassParameters(ps, sp, 6);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Cap nhat thong tin san pham theo ma_sp
    public boolean update(SanPham sp) throws SQLException {
        String sql = "UPDATE san_pham SET ten_sp = ?, gia = ?, so_luong_ton = ?, don_vi_tinh = ?, " +
                     "loai = ?, han_su_dung = ?, bao_hanh_thang = ?, dung_tich_ml = ? WHERE ma_sp = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sp.getTenSP());
            ps.setDouble(2, sp.getGia());
            ps.setInt(3, sp.getSoLuongTon());
            ps.setString(4, sp.getDonViTinh());
            setSubclassParameters(ps, sp, 5);
            ps.setString(9, sp.getMaSP());

            return ps.executeUpdate() > 0;
        }
    }

    // 6. Cap nhat rieng so luong ton kho (dung khi ban hang / nhap hang)
    public boolean updateSoLuongTon(String maSP, int soLuongMoi) throws SQLException {
        String sql = "UPDATE san_pham SET so_luong_ton = ? WHERE ma_sp = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, soLuongMoi);
            ps.setString(2, maSP);
            return ps.executeUpdate() > 0;
        }
    }

    // 7. Xoa san pham theo ma
    public boolean delete(String maSP) throws SQLException {
        String sql = "UPDATE san_pham SET TrangThai = 0 WHERE ma_sp = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSP);
            return ps.executeUpdate() > 0;
        }
    }

    // --- HAM HO TRO NOI BO (HELPER) ---

    private SanPham mapRowToSanPham(ResultSet rs) throws SQLException {
        String maSP = rs.getString("ma_sp");
        String tenSP = rs.getString("ten_sp");
        double gia = rs.getDouble("gia");
        int soLuongTon = rs.getInt("so_luong_ton");
        String donViTinh = rs.getString("don_vi_tinh");
        String loai = rs.getString("loai");

        switch (loai) {
            case "THUC_PHAM":
                String rawDate = rs.getString("han_su_dung");
                LocalDate hanSuDung = parseLocalDate(rawDate);
                return new ThucPham(maSP, tenSP, gia, soLuongTon, donViTinh, hanSuDung);

            case "DO_GIA_DUNG":
                int baoHanh = rs.getInt("bao_hanh_thang");
                return new DoGiaDung(maSP, tenSP, gia, soLuongTon, donViTinh, baoHanh);

            case "NUOC_GIAI_KHAT":
                double dungTich = rs.getInt("dung_tich_ml");
                return new NuocGiaiKhat(maSP, tenSP, gia, soLuongTon, donViTinh, dungTich);

            default:
                throw new SQLException("Loai san pham khong hop le trong CSDL: " + loai);
        }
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

    private void setSubclassParameters(PreparedStatement ps, SanPham sp, int startIndex) throws SQLException {
        if (sp instanceof ThucPham tp) {
            ps.setString(startIndex, "THUC_PHAM");
            if (tp.getHanSuDung() != null) {
                ps.setString(startIndex + 1, tp.getHanSuDung().toString());
            } else {
                ps.setNull(startIndex + 1, Types.VARCHAR);
            }
            ps.setNull(startIndex + 2, Types.INTEGER);
            ps.setNull(startIndex + 3, Types.INTEGER);

        } else if (sp instanceof DoGiaDung dgd) {
            ps.setString(startIndex, "DO_GIA_DUNG");
            ps.setNull(startIndex + 1, Types.VARCHAR);
            ps.setInt(startIndex + 2, dgd.getThoiGianBaoHanh());
            ps.setNull(startIndex + 3, Types.INTEGER);

        } else if (sp instanceof NuocGiaiKhat ngk) {
            ps.setString(startIndex, "NUOC_GIAI_KHAT");
            ps.setNull(startIndex + 1, Types.VARCHAR);
            ps.setNull(startIndex + 2, Types.INTEGER);
            ps.setInt(startIndex + 3, (int) Math.round(ngk.getDungTich()));

        } else {
            throw new SQLException("Lop con SanPham khong duoc ho tro: " + sp.getClass().getName());
        }
    }
private static boolean daKiemTraCotTrangThai = false;

public void damBaoCotTrangThai(java.sql.Connection conn) {
    if (daKiemTraCotTrangThai) return;
    try (java.sql.Statement stmt = conn.createStatement()) {
        stmt.execute("ALTER TABLE san_pham ADD COLUMN TrangThai INTEGER DEFAULT 1");
    } catch (java.sql.SQLException ignored) {
        // Cột TrangThai đã tồn tại -> bỏ qua
    }
    daKiemTraCotTrangThai = true;
}
}