import dao.SanPhamDAO;
import model.DoGiaDung;
import model.NuocGiaiKhat;
import model.SanPham;
import model.ThucPham;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TestSanPhamDAO {
    public static void main(String[] args) {
        SanPhamDAO dao = new SanPhamDAO();

        try {
            System.out.println("=== 0. DON DEP DU LIEU TEST CU (NEU CO) ===");
            dao.delete("TEST_TP01");
            dao.delete("TEST_GD01");
            dao.delete("TEST_NGK01");

            System.out.println("\n=== 1. THEM MOI 3 LOAI SAN PHAM ===");
            SanPham sp1 = new ThucPham("TEST_TP01", "Sữa tươi Vinamilk 1L", 32000, 50, "Hộp", LocalDate.now().plusMonths(6));
            SanPham sp2 = new DoGiaDung("TEST_GD01", "Nồi cơm điện Sharp 1.8L", 850000, 10, "Cái", 12);
            SanPham sp3 = new NuocGiaiKhat("TEST_NGK01", "Trà xanh Không Độ", 10000, 100, "Chai", 500);

            System.out.println("Insert TP01: " + dao.insert(sp1));
            System.out.println("Insert GD01: " + dao.insert(sp2));
            System.out.println("Insert NGK01: " + dao.insert(sp3));

            System.out.println("\n=== 2. LAY TOAN BO DANH SACH (KIEM TRA DA HINH) ===");
            List<SanPham> list = dao.getAll();
            for (SanPham sp : list) {
                System.out.println(sp.getMaSP() + " -> " + sp.moTa());
            }

            System.out.println("\n=== 3. TIM KIEM GAN DUNG THEO TEN ('Sữa') ===");
            List<SanPham> timThay = dao.searchByName("Sữa");
            for (SanPham sp : timThay) {
                System.out.println("Tim thay: " + sp.moTa());
            }

            System.out.println("\n=== 4. CAP NHAT GIA & SO LUONG TON ===");
            sp1.setGia(35000);
            dao.update(sp1);
            dao.updateSoLuongTon("TEST_NGK01", 85);
            System.out.println("Sau khi sua TP01: " + dao.findById("TEST_TP01").moTa());
            System.out.println("Sau khi tru ton NGK01: " + dao.findById("TEST_NGK01").moTa());

            System.out.println("\n=== 5. XOA SAN PHAM TEST_GD01 ===");
            System.out.println("Delete GD01: " + dao.delete("TEST_GD01"));
            System.out.println("Tim lai GD01 sau khi xoa: " + dao.findById("TEST_GD01"));

            System.out.println("\n>>> HOAN TAT KIEM THU SANPHAMDAO THANH CONG! <<<");

        } catch (SQLException e) {
            System.err.println("Loi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}