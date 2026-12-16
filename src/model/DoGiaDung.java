package model;

/**
 * Sản phẩm thuộc nhóm đồ gia dụng có thời gian bảo hành tính theo tháng.
 */
public class DoGiaDung extends SanPham {
    private int thoiGianBaoHanh;

    public DoGiaDung() {
    }

    public DoGiaDung(String maSP, String tenSP, double gia, int soLuongTon, String donViTinh, int thoiGianBaoHanh) {
        super(maSP, tenSP, gia, soLuongTon, donViTinh);
        validateThoiGianBaoHanh(thoiGianBaoHanh);
        this.thoiGianBaoHanh = thoiGianBaoHanh;
    }

    private static void validateThoiGianBaoHanh(int thoiGianBaoHanh) {
        if (thoiGianBaoHanh < 0) {
            throw new IllegalArgumentException("Thời gian bảo hành phải >= 0");
        }
    }

    public int getThoiGianBaoHanh() {
        return thoiGianBaoHanh;
    }

    public void setThoiGianBaoHanh(int thoiGianBaoHanh) {
        validateThoiGianBaoHanh(thoiGianBaoHanh);
        this.thoiGianBaoHanh = thoiGianBaoHanh;
    }

    @Override
    public String moTa() {
        return String.format("[Đồ gia dụng] %s | Bảo hành: %d tháng", moTaCoBan(), thoiGianBaoHanh);
    }
}
