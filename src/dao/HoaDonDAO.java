package dao;

import model.ChiTietHoaDon;
import model.HoaDon;
import model.NhanVien;
import model.SanPham;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    private static final DateTimeFormatter SQLITE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();

    /**
     * Luu hoa don moi kem danh sach chi tiet va tu dong tru ton kho.
     * Su dung JDBC Transaction (setAutoCommit = false) de dam bao tinh toan ven du lieu.
     */
    public boolean insertHoaDon(HoaDon hoaDon) throws SQLException {
        if (hoaDon == null || hoaDon.getDanhSachChiTiet() == null || hoaDon.getDanhSachChiTiet().isEmpty()) {
            throw new IllegalArgumentException("Hoa don phai co it nhat 1 san pham!");
        }

        String sqlInsertHD = "INSERT INTO hoa_don (ma_hd, ngay_lap, ma_nv) VALUES (?, ?, ?)";
        String sqlInsertCT = "INSERT INTO chi_tiet_hoa_don (ma_hd, ma_sp, so_luong, don_gia) VALUES (?, ?, ?, ?)";
        String sqlTruTonKho = "UPDATE san_pham SET so_luong_ton = so_luong_ton - ? " +
                              "WHERE ma_sp = ? AND so_luong_ton >= ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Luu thong tin chung cua Hoa Don (luu dang chuoi ISO yyyy-MM-dd HH:mm:ss)
            try (PreparedStatement psHD = conn.prepareStatement(sqlInsertHD)) {
                psHD.setString(1, hoaDon.getMaHD());
                LocalDateTime ngayLap = (hoaDon.getNgayLap() != null) ? hoaDon.getNgayLap() : LocalDateTime.now();
                psHD.setString(2, ngayLap.format(SQLITE_FORMATTER));
                psHD.setString(3, hoaDon.getNhanVien().getMaNV());
                psHD.executeUpdate();
            }

            // 2. Luu tung dong Chi Tiet Hoa Don & Tru ton kho tuong ung
            try (PreparedStatement psCT = conn.prepareStatement(sqlInsertCT);
                 PreparedStatement psKho = conn.prepareStatement(sqlTruTonKho)) {

                for (ChiTietHoaDon ct : hoaDon.getDanhSachChiTiet()) {
                    String maSP = ct.getSanPham().getMaSP();
                    int soLuongMua = ct.getSoLuong();

                    // 2a. Tru ton kho truoc
                    psKho.setInt(1, soLuongMua);
                    psKho.setString(2, maSP);
                    psKho.setInt(3, soLuongMua);
                    int rowsUpdated = psKho.executeUpdate();
                    if (rowsUpdated == 0) {
                        throw new SQLException("San pham [" + maSP + "] khong ton tai hoac khong du so luong ton kho!");
                    }

                    // 2b. Them dong vao chi_tiet_hoa_don
                    psCT.setString(1, hoaDon.getMaHD());
                    psCT.setString(2, maSP);
                    psCT.setInt(3, soLuongMua);
                    psCT.setDouble(4, ct.getDonGia());
                    psCT.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Tim hoa don day du (kem nhan vien va danh sach chi tiet) theo ma_hd
    public HoaDon findById(String maHD) throws SQLException {
        String sqlHD = "SELECT ma_hd, ngay_lap, ma_nv FROM hoa_don WHERE ma_hd = ?";
        String sqlCT = "SELECT ma_sp, so_luong, don_gia FROM chi_tiet_hoa_don WHERE ma_hd = ? ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psHD = conn.prepareStatement(sqlHD)) {

            psHD.setString(1, maHD);
            try (ResultSet rsHD = psHD.executeQuery()) {
                if (!rsHD.next()) {
                    return null;
                }

                LocalDateTime ngayLap = parseLocalDateTime(rsHD.getString("ngay_lap"));
                String maNV = rsHD.getString("ma_nv");
                NhanVien nv = nhanVienDAO.findById(maNV);

                HoaDon hoaDon = new HoaDon(maHD, nv);
                hoaDon.setNgayLap(ngayLap);

                // Nap danh sach chi tiet hoa don
                try (PreparedStatement psCT = conn.prepareStatement(sqlCT)) {
                    psCT.setString(1, maHD);
                    try (ResultSet rsCT = psCT.executeQuery()) {
                        while (rsCT.next()) {
                            String maSP = rsCT.getString("ma_sp");
                            int soLuong = rsCT.getInt("so_luong");
                            double donGia = rsCT.getDouble("don_gia");

                            SanPham sp = sanPhamDAO.findById(maSP);
                            if (sp != null) {
                                hoaDon.themChiTiet(new ChiTietHoaDon(sp, soLuong, donGia));
                            }
                        }
                    }
                }
                return hoaDon;
            }
        }
    }

    // Lay danh sach tat ca hoa don (kem chi tiet de tinh tong doanh thu)
    public List<HoaDon> getAll() throws SQLException {
        List<HoaDon> danhSach = new ArrayList<>();
        String sql = "SELECT ma_hd FROM hoa_don ORDER BY ngay_lap DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                HoaDon hd = findById(rs.getString("ma_hd"));
                if (hd != null) {
                    danhSach.add(hd);
                }
            }
        }
        return danhSach;
    }

    // Xoa hoa don (ON DELETE CASCADE tu xoa chi_tiet_hoa_don)
    public boolean delete(String maHD) throws SQLException {
        String sql = "DELETE FROM hoa_don WHERE ma_hd = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maHD);
            return ps.executeUpdate() > 0;
        }
    }

    private LocalDateTime parseLocalDateTime(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return LocalDateTime.now();
        }
        String trimmed = raw.trim();
        if (trimmed.matches("\\d+")) {
            long millis = Long.parseLong(trimmed);
            return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        String normalized = trimmed.replace('T', ' ');
        if (normalized.length() >= 19) {
            return LocalDateTime.parse(normalized.substring(0, 19), SQLITE_FORMATTER);
        }
        return LocalDateTime.now();
    }
}