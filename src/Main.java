import dao.HoaDonDAO;
import dao.NhanVienDAO;
import dao.SanPhamDAO;
import dao.ThongKeDAO;
import model.ChiTietHoaDon;
import model.DoGiaDung;
import model.HoaDon;
import model.NhanVien;
import model.NuocGiaiKhat;
import model.SanPham;
import model.ThucPham;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final SanPhamDAO spDAO = new SanPhamDAO();
    private static final NhanVienDAO nvDAO = new NhanVienDAO();
    private static final HoaDonDAO hdDAO = new HoaDonDAO();
    private static final ThongKeDAO tkDAO = new ThongKeDAO();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=======================================================");
            System.out.println("       HE THONG QUAN LY BAN HANG CUA HANG TAP HOA      ");
            System.out.println("=======================================================");
            System.out.println("  1. Quan ly San pham (Xem, Them, Sua, Xoa, Tim kiem)");
            System.out.println("  2. Quan ly Nhan vien (Xem, Them, Sua, Xoa)");
            System.out.println("  3. Ban hang & Lap Hoa don (Tu dong tru ton kho)");
            System.out.println("  4. Xem & In lai Hoa don theo ma");
            System.out.println("  5. Bao cao Thong ke Doanh thu & Canh bao Ton kho");
            System.out.println("  0. Thoat chuong trinh");
            System.out.println("-------------------------------------------------------");
            int chon = nhapSoNguyen("Nhap lua chon cua ban: ");

            try {
                switch (chon) {
                    case 1 -> menuSanPham();
                    case 2 -> menuNhanVien();
                    case 3 -> lapHoaDonBanHang();
                    case 4 -> xemChiTietHoaDon();
                    case 5 -> menuThongKe();
                    case 0 -> {
                        System.out.println("Cam on ban da su dung phan mem. Tam biet!");
                        return;
                    }
                    default -> System.out.println("Lua chon khong hop le, vui long thu lai!");
                }
            } catch (SQLException e) {
                System.err.println("[LOI CSDL]: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.err.println("[DU LIEU KHONG HOP LE]: " + e.getMessage());
            }
        }
    }

    // ==================== 1. QUAN LY SAN PHAM ====================
    private static void menuSanPham() throws SQLException {
        while (true) {
            System.out.println("\n--- QUAN LY SAN PHAM ---");
            System.out.println("1. Hien thi tat ca san pham");
            System.out.println("2. Them san pham moi");
            System.out.println("3. Cap nhat gia / ton kho san pham");
            System.out.println("4. Tim kiem san pham theo ten");
            System.out.println("5. Xoa san pham");
            System.out.println("0. Quay lai menu chinh");
            int chon = nhapSoNguyen("Chon chuc nang: ");

            switch (chon) {
                case 1 -> {
                    List<SanPham> list = spDAO.getAll();
                    if (list.isEmpty()) System.out.println("Danh sach san pham dang trong.");
                    else list.forEach(sp -> System.out.println("  " + sp.moTa()));
                }
                case 2 -> themSanPhamMoi();
                case 3 -> {
                    String ma = nhapChuoi("Nhap ma san pham can sua: ");
                    SanPham sp = spDAO.findById(ma);
                    if (sp == null) {
                        System.out.println("Khong tim thay san pham ma: " + ma);
                        break;
                    }
                    System.out.println("Thong tin hien tai: " + sp.moTa());
                    double giaMoi = nhapSoThuc("Nhap gia ban moi: ");
                    int tonMoi = nhapSoNguyen("Nhap so luong ton kho moi: ");
                    sp.setGia(giaMoi);
                    sp.setSoLuongTon(tonMoi);
                    System.out.println(spDAO.update(sp) ? "Cap nhat thanh cong!" : "Cap nhat that bai!");
                }
                case 4 -> {
                    String kw = nhapChuoi("Nhap tu khoa ten san pham: ");
                    List<SanPham> kq = spDAO.searchByName(kw);
                    if (kq.isEmpty()) System.out.println("Khong tim thay san pham phu hop.");
                    else kq.forEach(sp -> System.out.println("  " + sp.moTa()));
                }
                case 5 -> {
                    String ma = nhapChuoi("Nhap ma san pham can xoa: ");
                    System.out.println(spDAO.delete(ma) ? "Da xoa san pham!" : "Khong tim thay ma san pham!");
                }
                case 0 -> { return; }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    private static void themSanPhamMoi() throws SQLException {
        System.out.println("Chon loai san pham: 1. Thuc pham | 2. Do gia dung | 3. Nuoc giai khat");
        int loai = nhapSoNguyen("Loai: ");
        String ma = nhapChuoi("Ma SP: ");
        String ten = nhapChuoi("Ten SP: ");
        double gia = nhapSoThuc("Gia ban (VND): ");
        int ton = nhapSoNguyen("So luong ton ban dau: ");
        String dvt = nhapChuoi("Don vi tinh (Hop, Goi, Chai, Cai...): ");

        SanPham sp = switch (loai) {
            case 1 -> {
                LocalDate hsd = nhapNgay("Han su dung (yyyy-MM-dd, vi du 2027-06-30): ");
                yield new ThucPham(ma, ten, gia, ton, dvt, hsd);
            }
            case 2 -> {
                int bh = nhapSoNguyen("Thoi gian bao hanh (thang): ");
                yield new DoGiaDung(ma, ten, gia, ton, dvt, bh);
            }
            case 3 -> {
                double dt = nhapSoThuc("Dung tich (ml): ");
                yield new NuocGiaiKhat(ma, ten, gia, ton, dvt, dt);
            }
            default -> throw new IllegalArgumentException("Loai san pham chi chon 1, 2 hoac 3!");
        };

        System.out.println(spDAO.insert(sp) ? "Them san pham thanh cong!" : "Them that bai!");
    }

    // ==================== 2. QUAN LY NHAN VIEN ====================
    private static void menuNhanVien() throws SQLException {
        while (true) {
            System.out.println("\n--- QUAN LY NHAN VIEN ---");
            System.out.println("1. Danh sach nhan vien");
            System.out.println("2. Them nhan vien moi");
            System.out.println("3. Cap nhat chuc vu / luong nhan vien");
            System.out.println("4. Xoa nhan vien");
            System.out.println("0. Quay lai menu chinh");
            int chon = nhapSoNguyen("Chon chuc nang: ");

            switch (chon) {
                case 1 -> {
                    List<NhanVien> list = nvDAO.getAll();
                    if (list.isEmpty()) System.out.println("Chua co nhan vien nao.");
                    else list.forEach(nv -> System.out.println("  " + nv.hienThiThongTin()));
                }
                case 2 -> {
                    String ma = nhapChuoi("Ma NV: ");
                    String ten = nhapChuoi("Ho ten: ");
                    String sdt = nhapChuoi("So dien thoai (10 chu so): ");
                    String cv = nhapChuoi("Chuc vu: ");
                    double luong = nhapSoThuc("Luong co ban (VND): ");
                    NhanVien nv = new NhanVien(ma, ten, sdt, cv, luong);
                    System.out.println(nvDAO.insert(nv) ? "Them nhan vien thanh cong!" : "Them that bai!");
                }
                case 3 -> {
                    String ma = nhapChuoi("Nhap ma NV can cap nhat: ");
                    NhanVien nv = nvDAO.findById(ma);
                    if (nv == null) {
                        System.out.println("Khong tim thay nhan vien!");
                        break;
                    }
                    System.out.println("Hien tai: " + nv.hienThiThongTin());
                    nv.setChucVu(nhapChuoi("Chuc vu moi: "));
                    nv.setLuong(nhapSoThuc("Luong moi: "));
                    System.out.println(nvDAO.update(nv) ? "Cap nhat thanh cong!" : "Cap nhat that bai!");
                }
                case 4 -> {
                    String ma = nhapChuoi("Nhap ma NV can xoa: ");
                    System.out.println(nvDAO.delete(ma) ? "Da xoa nhan vien!" : "Khong tim thay ma NV!");
                }
                case 0 -> { return; }
                default -> System.out.println("Lua chon khong hop le!");
            }
        }
    }

    // ==================== 3. BAN HANG & LAP HOA DON ====================
    private static void lapHoaDonBanHang() throws SQLException {
        System.out.println("\n--- LAP HOA DON BAN HANG ---");
        String maHD = nhapChuoi("Nhap ma hoa don moi (vi du HD001): ");
        if (hdDAO.findById(maHD) != null) {
            System.out.println("Ma hoa don da ton tai! Vui long chon ma khac.");
            return;
        }

        String maNV = nhapChuoi("Nhap ma nhan vien thu ngan: ");
        NhanVien nv = nvDAO.findById(maNV);
        if (nv == null) {
            System.out.println("Khong tim thay nhan vien ma: " + maNV);
            return;
        }

        HoaDon hoaDon = new HoaDon(maHD, nv);
        while (true) {
            String maSP = nhapChuoi("Nhap ma san pham khach mua (go 'XONG' de thanh toan): ");
            if (maSP.equalsIgnoreCase("XONG")) break;

            SanPham sp = spDAO.findById(maSP);
            if (sp == null) {
                System.out.println("  -> Khong tim thay san pham ma: " + maSP);
                continue;
            }
            System.out.printf("  -> %s | Gia: %.0f | Ton kho hien tai: %d %s%n",
                    sp.getTenSP(), sp.getGia(), sp.getSoLuongTon(), sp.getDonViTinh());
            int sl = nhapSoNguyen("  Nhap so luong mua: ");
            hoaDon.themChiTiet(new ChiTietHoaDon(sp, sl));
            System.out.println("  Da them vao gio hang!");
        }

        if (hoaDon.getDanhSachChiTiet().isEmpty()) {
            System.out.println("Hoa don rong, da huy giao dich.");
            return;
        }

        if (hdDAO.insertHoaDon(hoaDon)) {
            System.out.println("\n>>> THANH TOAN THANH CONG & DA TRU TON KHO! <<<");
            hoaDon.inHoaDon();
        }
    }

    private static void xemChiTietHoaDon() throws SQLException {
        String maHD = nhapChuoi("Nhap ma hoa don can xem: ");
        HoaDon hd = hdDAO.findById(maHD);
        if (hd == null) System.out.println("Khong tim thay hoa don ma: " + maHD);
        else hd.inHoaDon();
    }

    // ==================== 4. THONG KE & CANH BAO KHO ====================
    private static void menuThongKe() throws SQLException {
        System.out.println("\n--- BAO CAO THONG KE & CANH BAO KHO ---");
        System.out.println("1. Thong ke doanh thu hom nay");
        System.out.println("2. Thong ke doanh thu theo khoang ngay");
        System.out.println("3. Top 5 san pham ban chay nhat");
        System.out.println("4. Canh bao hang sap het & thuc pham sap het han");
        int chon = nhapSoNguyen("Chon bao cao: ");

        switch (chon) {
            case 1 -> {
                LocalDate today = LocalDate.now();
                double[] kq = tkDAO.thongKeDoanhThu(today, today);
                System.out.printf("Ngay %s: So hoa don = %.0f | Tong doanh thu = %.0f VND%n", today, kq[0], kq[1]);
            }
            case 2 -> {
                LocalDate tu = nhapNgay("Tu ngay (yyyy-MM-dd): ");
                LocalDate den = nhapNgay("Den ngay (yyyy-MM-dd): ");
                double[] kq = tkDAO.thongKeDoanhThu(tu, den);
                System.out.printf("Tu %s den %s: So hoa don = %.0f | Tong doanh thu = %.0f VND%n", tu, den, kq[0], kq[1]);
            }
            case 3 -> {
                List<String> top = tkDAO.getTopSanPhamBanChay(5);
                if (top.isEmpty()) System.out.println("Chua co du lieu ban hang.");
                else top.forEach(System.out::println);
            }
            case 4 -> {
                System.out.println("[CANH BAO TON KHO <= 10]:");
                List<String> sapHet = tkDAO.getSanPhamSapHetHang(10);
                if (sapHet.isEmpty()) System.out.println("  Tat ca san pham deu du ton kho.");
                else sapHet.forEach(s -> System.out.println("  " + s));

                System.out.println("\n[CANH BAO THUC PHAM HET HAN TRONG 30 NGAY TOI]:");
                List<String> hetHan = tkDAO.getThucPhamSapHetHan(30);
                if (hetHan.isEmpty()) System.out.println("  Khong co thuc pham nao sap het han.");
                else hetHan.forEach(s -> System.out.println("  " + s));
            }
            default -> System.out.println("Lua chon khong hop le!");
        }
    }

    // ==================== TIEN ICH NHAP LIEU AN TOAN ====================
    private static String nhapChuoi(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Khong duoc de trong, vui long nhap lai!");
        }
    }

    private static int nhapSoNguyen(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap mot so nguyen hop le!");
            }
        }
    }

    private static double nhapSoThuc(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap mot so hop le!");
            }
        }
    }

    private static LocalDate nhapNgay(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Sai dinh dang ngay! Vui long nhap theo mau yyyy-MM-dd (vi du: 2026-12-31).");
            }
        }
    }
}