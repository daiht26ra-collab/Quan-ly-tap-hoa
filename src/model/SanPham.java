package model;

/**
 * Lớp trừu tượng đại diện cho một sản phẩm trong cửa hàng tạp hóa.
 */
public abstract class SanPham {
    private String maSP;
    private String tenSP;
    private double gia;
    private int soLuongTon;
    private String donViTinh;

    public SanPham() {
    }

    public SanPham(String maSP, String tenSP, double gia, int soLuongTon, String donViTinh) {
        validateGia(gia);
        validateSoLuongTon(soLuongTon);
        this.maSP = maSP;
        this.tenSP = tenSP;
        this.gia = gia;
        this.soLuongTon = soLuongTon;
        this.donViTinh = donViTinh;
    }

    private static void validateGia(double gia) {
        if (Double.isNaN(gia) || gia < 0) {
            throw new IllegalArgumentException("Giá sản phẩm phải >= 0");
        }
    }

    private static void validateSoLuongTon(int soLuongTon) {
        if (soLuongTon < 0) {
            throw new IllegalArgumentException("Số lượng tồn phải >= 0");
        }
    }

    public String getMaSP() {
        return maSP;
    }

    public void setMaSP(String maSP) {
        this.maSP = maSP;
    }

    public String getTenSP() {
        return tenSP;
    }

    public void setTenSP(String tenSP) {
        this.tenSP = tenSP;
    }

    public double getGia() {
        return gia;
    }

    public void setGia(double gia) {
        validateGia(gia);
        this.gia = gia;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        validateSoLuongTon(soLuongTon);
        this.soLuongTon = soLuongTon;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    /**
     * Tính giá bán mặc định của sản phẩm.
     *
     * @return giá bán (mặc định trả về giá gốc)
     */
    public double tinhGiaBan() {
        return gia;
    }

    /**
     * Trả về chuỗi thông tin cơ bản dùng chung cho các lớp con khi ghi đè {@link #moTa()}.
     */
    protected String moTaCoBan() {
        return String.format("Mã SP: %s | Tên: %s | Giá: %,.0f | Tồn kho: %d %s",
                maSP, tenSP, gia, soLuongTon, donViTinh);
    }

    /**
     * Mô tả chi tiết sản phẩm.
     *
     * @return chuỗi mô tả sản phẩm
     */
    public abstract String moTa();

    @Override
    public String toString() {
        return moTa();
    }
}
