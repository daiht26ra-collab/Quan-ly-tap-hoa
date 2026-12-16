package model;

import java.time.LocalDate;

/**
 * Sản phẩm thuộc nhóm thực phẩm có hạn sử dụng.
 */
public class ThucPham extends SanPham {
    private LocalDate hanSuDung;

    public ThucPham() {
    }

    public ThucPham(String maSP, String tenSP, double gia, int soLuongTon, String donViTinh, LocalDate hanSuDung) {
        super(maSP, tenSP, gia, soLuongTon, donViTinh);
        this.hanSuDung = hanSuDung;
    }

    public LocalDate getHanSuDung() {
        return hanSuDung;
    }

    public void setHanSuDung(LocalDate hanSuDung) {
        this.hanSuDung = hanSuDung;
    }

    /**
     * Kiểm tra thực phẩm đã hết hạn sử dụng so với ngày hiện tại hay chưa.
     *
     * @return {@code true} nếu đã quá hạn sử dụng, {@code false} nếu còn hạn hoặc chưa có hạn sử dụng
     */
    public boolean kiemTraHetHan() {
        if (hanSuDung == null) {
            return false;
        }
        return hanSuDung.isBefore(LocalDate.now());
    }

    @Override
    public String moTa() {
        String hsd = hanSuDung != null ? hanSuDung.toString() : "Chưa xác định";
        String trangThai = kiemTraHetHan() ? "Đã hết hạn" : "Còn hạn";
        return String.format("[Thực phẩm] %s | HSD: %s (%s)", moTaCoBan(), hsd, trangThai);
    }
}
