package model;

/**
 * Sản phẩm thuộc nhóm nước giải khát có dung tích tính theo ml.
 */
public class NuocGiaiKhat extends SanPham {
    private double dungTich;

    public NuocGiaiKhat() {
    }

    public NuocGiaiKhat(String maSP, String tenSP, double gia, int soLuongTon, String donViTinh, double dungTich) {
        super(maSP, tenSP, gia, soLuongTon, donViTinh);
        validateDungTich(dungTich);
        this.dungTich = dungTich;
    }

    private static void validateDungTich(double dungTich) {
        if (Double.isNaN(dungTich) || dungTich < 0) {
            throw new IllegalArgumentException("Dung tích phải >= 0");
        }
    }

    public double getDungTich() {
        return dungTich;
    }

    public void setDungTich(double dungTich) {
        validateDungTich(dungTich);
        this.dungTich = dungTich;
    }

    @Override
    public String moTa() {
        return String.format("[Nước giải khát] %s | Dung tích: %s ml",
                moTaCoBan(),
                dungTich == Math.floor(dungTich) ? String.format("%.0f", dungTich) : String.valueOf(dungTich));
    }
}
