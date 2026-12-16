package model;

public class ChiTietHoaDon {
    private SanPham sanPham;
    private int soLuong;
    private double donGia; // Luu gia tai thoi diem ban

    public ChiTietHoaDon() {
    }

    public ChiTietHoaDon(SanPham sanPham, int soLuong) {
        setSanPham(sanPham);
        setSoLuong(soLuong);
        this.donGia = sanPham.tinhGiaBan();
    }

    public ChiTietHoaDon(SanPham sanPham, int soLuong, double donGia) {
        setSanPham(sanPham);
        setSoLuong(soLuong);
        setDonGia(donGia);
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        if (sanPham == null) {
            throw new IllegalArgumentException("San pham khong duoc de trong!");
        }
        this.sanPham = sanPham;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("So luong mua phai lon hon 0!");
        }
        this.soLuong = soLuong;
    }

    public double getDonGia() {
        return donGia;
    }

    public void setDonGia(double donGia) {
        if (donGia < 0) {
            throw new IllegalArgumentException("Don gia khong duoc am!");
        }
        this.donGia = donGia;
    }

    public double tinhThanhTien() {
        return soLuong * donGia;
    }
}