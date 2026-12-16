package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HoaDon {
    private String maHD;
    private LocalDateTime ngayLap;
    private NhanVien nhanVien;
    private List<ChiTietHoaDon> danhSachChiTiet;

    public HoaDon() {
        this.ngayLap = LocalDateTime.now();
        this.danhSachChiTiet = new ArrayList<>();
    }

    public HoaDon(String maHD, NhanVien nhanVien) {
        setMaHD(maHD);
        setNhanVien(nhanVien);
        this.ngayLap = LocalDateTime.now();
        this.danhSachChiTiet = new ArrayList<>();
    }

    public String getMaHD() {
        return maHD;
    }

    public void setMaHD(String maHD) {
        if (maHD == null || maHD.trim().isEmpty()) {
            throw new IllegalArgumentException("Ma hoa don khong duoc de trong!");
        }
        this.maHD = maHD.trim();
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(LocalDateTime ngayLap) {
        this.ngayLap = ngayLap;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        if (nhanVien == null) {
            throw new IllegalArgumentException("Nhan vien lap hoa don khong duoc de trong!");
        }
        this.nhanVien = nhanVien;
    }

    public List<ChiTietHoaDon> getDanhSachChiTiet() {
        return danhSachChiTiet;
    }

    public void setDanhSachChiTiet(List<ChiTietHoaDon> danhSachChiTiet) {
        this.danhSachChiTiet = (danhSachChiTiet != null) ? danhSachChiTiet : new ArrayList<>();
    }

    // Them chi tiet hoa don: neu trung ma san pham thi cong don so luong
    public void themChiTiet(ChiTietHoaDon chiTietMoi) {
        if (chiTietMoi == null) {
            throw new IllegalArgumentException("Chi tiet hoa don khong hop le!");
        }
        String maSPMoi = chiTietMoi.getSanPham().getMaSP();
        for (ChiTietHoaDon ct : danhSachChiTiet) {
            if (ct.getSanPham().getMaSP().equalsIgnoreCase(maSPMoi)) {
                ct.setSoLuong(ct.getSoLuong() + chiTietMoi.getSoLuong());
                return;
            }
        }
        danhSachChiTiet.add(chiTietMoi);
    }

    // Tinh tong tien toan bo hoa don
    public double tinhTongTien() {
        double tong = 0;
        for (ChiTietHoaDon ct : danhSachChiTiet) {
            tong += ct.tinhThanhTien();
        }
        return tong;
    }

    // In hoa don dang bang ra man hinh console
    public void inHoaDon() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        System.out.println("==========================================================================");
        System.out.println("                        HOA DON BAN HANG TAP HOA                          ");
        System.out.println("==========================================================================");
        System.out.printf("Ma HD: %-20s | Ngay lap: %s%n", maHD, ngayLap.format(fmt));
        System.out.printf("Nhan vien thu ngan: %s (%s)%n", nhanVien.getHoTen(), nhanVien.getMaNV());
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("%-10s | %-25s | %5s | %12s | %12s%n",
                "Ma SP", "Ten san pham", "SL", "Don gia", "Thanh tien");
        System.out.println("--------------------------------------------------------------------------");
        for (ChiTietHoaDon ct : danhSachChiTiet) {
            SanPham sp = ct.getSanPham();
            System.out.printf("%-10s | %-25s | %5d | %12.0f | %12.0f%n",
                    sp.getMaSP(), sp.getTenSP(), ct.getSoLuong(), ct.getDonGia(), ct.tinhThanhTien());
        }
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("TONG CONG THANH TOAN: %.0f VND%n", tinhTongTien());
        System.out.println("==========================================================================");
    }
}