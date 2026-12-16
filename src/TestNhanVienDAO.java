import dao.NhanVienDAO;
import model.NhanVien;

import java.sql.SQLException;
import java.util.List;

public class TestNhanVienDAO {
    public static void main(String[] args) {
        NhanVienDAO dao = new NhanVienDAO();

        try {
            System.out.println("=== 0. DON DEP DU LIEU TEST CU ===");
            dao.delete("TEST_NV01");
            dao.delete("TEST_NV02");

            System.out.println("\n=== 1. THEM MOI NHAN VIEN ===");
            NhanVien nv1 = new NhanVien("TEST_NV01", "Nguyễn Văn An", "0905123456", "Thu ngân", 7500000);
            NhanVien nv2 = new NhanVien("TEST_NV02", "Trần Thị Bình", "0914987654", "Quản lý kho", 9500000);

            System.out.println("Insert NV01: " + dao.insert(nv1));
            System.out.println("Insert NV02: " + dao.insert(nv2));

            System.out.println("\n=== 2. LAY TOAN BO DANH SACH ===");
            for (NhanVien nv : dao.getAll()) {
                System.out.println(nv.hienThiThongTin());
            }

            System.out.println("\n=== 3. TIM KIEM THEO TEN ('Bình') ===");
            List<NhanVien> ketQua = dao.searchByName("Bình");
            for (NhanVien nv : ketQua) {
                System.out.println("Tim thay: " + nv.hienThiThongTin());
            }

            System.out.println("\n=== 4. CAP NHAT CHUC VU & LUONG NV01 ===");
            nv1.setChucVu("Cửa hàng phó");
            nv1.setLuong(11000000);
            dao.update(nv1);
            System.out.println("Sau khi sua NV01: " + dao.findById("TEST_NV01").hienThiThongTin());

            System.out.println("\n=== 5. XOA NHAN VIEN TEST_NV02 ===");
            System.out.println("Delete NV02: " + dao.delete("TEST_NV02"));
            System.out.println("Tim lai NV02 sau khi xoa: " + dao.findById("TEST_NV02"));

            System.out.println("\n>>> HOAN TAT KIEM THU NHANVIENDAO THANH CONG! <<<");

        } catch (SQLException e) {
            System.err.println("Loi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}