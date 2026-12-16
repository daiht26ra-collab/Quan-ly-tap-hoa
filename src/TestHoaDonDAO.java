import dao.HoaDonDAO;
import dao.NhanVienDAO;
import dao.SanPhamDAO;
import model.ChiTietHoaDon;
import model.HoaDon;
import model.NhanVien;
import model.NuocGiaiKhat;
import model.SanPham;
import model.ThucPham;

import java.sql.SQLException;
import java.time.LocalDate;

public class TestHoaDonDAO {
    public static void main(String[] args) {
        SanPhamDAO spDAO = new SanPhamDAO();
        NhanVienDAO nvDAO = new NhanVienDAO();
        HoaDonDAO hdDAO = new HoaDonDAO();

        try {
            System.out.println("=== 0. CHUAN BI DU LIEU NEN (NHAN VIEN & SAN PHAM) ===");
            hdDAO.delete("TEST_HD01");
            hdDAO.delete("TEST_HD_LOI");
            spDAO.delete("TEST_SP1");
            spDAO.delete("TEST_SP2");
            nvDAO.delete("TEST_NV_BH");

            NhanVien nv = new NhanVien("TEST_NV_BH", "Lê Thu Hà", "0909888777", "Thu ngân", 8000000);
            nvDAO.insert(nv);

            SanPham sp1 = new ThucPham("TEST_SP1", "Mì Hảo Hảo tôm chua cay", 4500, 20, "Gói", LocalDate.now().plusMonths(8));
            SanPham sp2 = new NuocGiaiKhat("TEST_SP2", "Coca Cola lon 330ml", 10000, 10, "Lon", 330);
            spDAO.insert(sp1);
            spDAO.insert(sp2);

            System.out.println("Ton kho ban dau -> SP1: " + spDAO.findById("TEST_SP1").getSoLuongTon()
                    + " | SP2: " + spDAO.findById("TEST_SP2").getSoLuongTon());

            System.out.println("\n=== 1. LAP HOA DON HOP LE & TU DONG TRU TON KHO ===");
            HoaDon hd1 = new HoaDon("TEST_HD01", nv);
            hd1.themChiTiet(new ChiTietHoaDon(sp1, 5)); // Mua 5 goi mi (con 15)
            hd1.themChiTiet(new ChiTietHoaDon(sp2, 3)); // Mua 3 lon Coca (con 7)

            boolean ketQua = hdDAO.insertHoaDon(hd1);
            System.out.println("Luu hoa don TEST_HD01 thanh cong: " + ketQua);
            System.out.println("Ton kho SAU KHI BAN -> SP1: " + spDAO.findById("TEST_SP1").getSoLuongTon()
                    + " | SP2: " + spDAO.findById("TEST_SP2").getSoLuongTon());

            System.out.println("\n=== 2. DOC LAI HOA DON TU SQL SERVER & IN PHIEU ===");
            HoaDon hdDocLai = hdDAO.findById("TEST_HD01");
            if (hdDocLai != null) {
                hdDocLai.inHoaDon();
            }

            System.out.println("\n=== 3. KIEM THU ROLLBACK KHI MUA VUOT TON KHO ===");
            HoaDon hdLoi = new HoaDon("TEST_HD_LOI", nv);
            hdLoi.themChiTiet(new ChiTietHoaDon(sp1, 2));   // Du ton kho
            hdLoi.themChiTiet(new ChiTietHoaDon(sp2, 999)); // Vuot ton kho -> phai Rollback ca SP1!

            try {
                hdDAO.insertHoaDon(hdLoi);
            } catch (SQLException ex) {
                System.out.println("Da chan giao dich loi thanh cong: " + ex.getMessage());
            }
            System.out.println("Ton kho SP1 sau khi Rollback (van phai giu nguyen 15): "
                    + spDAO.findById("TEST_SP1").getSoLuongTon());

            System.out.println("\n>>> HOAN TAT KIEM THU HOADONDAO & TRANSACTION THANH CONG! <<<");

        } catch (SQLException e) {
            System.err.println("Loi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}