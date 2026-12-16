package dao;

import model.NhanVien;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    // 1. Lay toan bo danh sach nhan vien
    public List<NhanVien> getAll() throws SQLException {
        List<NhanVien> danhSach = new ArrayList<>();
        String sql = "SELECT ma_nv, ho_ten, so_dien_thoai, chuc_vu, luong FROM nhan_vien ORDER BY ma_nv";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapRowToNhanVien(rs));
            }
        }
        return danhSach;
    }

    // 2. Tim nhan vien theo ma (Tra ve null neu khong thay)
    public NhanVien findById(String maNV) throws SQLException {
        String sql = "SELECT ma_nv, ho_ten, so_dien_thoai, chuc_vu, luong FROM nhan_vien WHERE ma_nv = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToNhanVien(rs);
                }
            }
        }
        return null;
    }

    // 3. Tim kiem gan dung theo ho ten nhan vien (ho tro tieng Viet co dau)
    public List<NhanVien> searchByName(String keyword) throws SQLException {
        List<NhanVien> ketQua = new ArrayList<>();
        String sql = "SELECT ma_nv, ho_ten, so_dien_thoai, chuc_vu, luong FROM nhan_vien " +
                     "WHERE ho_ten LIKE ? ORDER BY ho_ten";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(mapRowToNhanVien(rs));
                }
            }
        }
        return ketQua;
    }

    // 4. Them moi mot nhan vien
    public boolean insert(NhanVien nv) throws SQLException {
        String sql = "INSERT INTO nhan_vien (ma_nv, ho_ten, so_dien_thoai, chuc_vu, luong) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nv.getMaNV());
            ps.setNString(2, nv.getHoTen());
            ps.setString(3, nv.getSoDienThoai());
            ps.setNString(4, nv.getChucVu());
            ps.setDouble(5, nv.getLuong());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Cap nhat thong tin nhan vien theo ma_nv
    public boolean update(NhanVien nv) throws SQLException {
        String sql = "UPDATE nhan_vien SET ho_ten = ?, so_dien_thoai = ?, chuc_vu = ?, luong = ? " +
                     "WHERE ma_nv = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, nv.getHoTen());
            ps.setString(2, nv.getSoDienThoai());
            ps.setNString(3, nv.getChucVu());
            ps.setDouble(4, nv.getLuong());
            ps.setString(5, nv.getMaNV());

            return ps.executeUpdate() > 0;
        }
    }

    // 6. Xoa nhan vien theo ma
    public boolean delete(String maNV) throws SQLException {
        String sql = "DELETE FROM nhan_vien WHERE ma_nv = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNV);
            return ps.executeUpdate() > 0;
        }
    }

    // --- HAM HO TRO NOI BO (HELPER) ---

    private NhanVien mapRowToNhanVien(ResultSet rs) throws SQLException {
        String maNV = rs.getString("ma_nv");
        String hoTen = rs.getNString("ho_ten");
        String soDienThoai = rs.getString("so_dien_thoai");
        String chucVu = rs.getNString("chuc_vu");
        double luong = rs.getDouble("luong");

        return new NhanVien(maNV, hoTen, soDienThoai, chucVu, luong);
    }
}