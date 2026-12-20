package ui;
import util.DatabaseBackupUtil;

import javax.swing.ImageIcon;
import java.net.URL;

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

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final ThongKeDAO thongKeDAO = new ThongKeDAO();

    // --- Components Tab 1: Ban hang ---
    private JTextField txtMaHD;
    private JComboBox<String> cboNhanVien;
    private JComboBox<String> cboSanPham;
    private JSpinner spnSoLuong;
    private DefaultTableModel modelGioHang;
    private JLabel lblTongTien;
    private HoaDon hoaDonHienTai;
    private List<NhanVien> dsNhanVienCache = new ArrayList<>();
    private List<SanPham> dsSanPhamCache = new ArrayList<>();

    // --- Components Tab 2: San pham ---
    private JTable tblSanPham;
    private DefaultTableModel modelSanPham;
    private JTextField txtTimSP, txtMaSP, txtTenSP, txtGia, txtTonKho, txtDonVi, txtThuocTinhRieng;
    private JComboBox<String> cboLoaiSP;
    private JLabel lblThuocTinhRieng;

    // --- Components Tab 3: Nhan vien ---
    private JTable tblNhanVien;
    private DefaultTableModel modelNhanVien;
    private JTextField txtMaNV, txtHoTen, txtSDT, txtChucVu, txtLuong;

    // --- Components Tab 4: Thong ke & Hoa don ---
    private JTextArea txtBaoCao;
    private JTextField txtTuNgay, txtDenNgay;

    public MainFrame() {
        setTitle("HỆ THỐNG QUẢN LÝ BÁN HÀNG CỬA HÀNG TẠP HÓA");
URL iconURL = getClass().getResource("/resources/app_icon.png");
if (iconURL != null) {
    ImageIcon icon = new ImageIcon(iconURL);
    setIconImage(icon.getImage());
}
        setSize(1120, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setJMenuBar(createBackupMenuBar());
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("  1. Bán hàng & Lập hóa đơn  ", createTabBanHang());
        tabbedPane.addTab("  2. Quản lý Sản phẩm  ", createTabSanPham());
        tabbedPane.addTab("  3. Quản lý Nhân viên  ", createTabNhanVien());
        tabbedPane.addTab("  4. Báo cáo & Tra cứu Hóa đơn  ", createTabThongKe());

        add(tabbedPane);

        // Tai du lieu ban dau
        loadAllData();
    }

    private void loadAllData() {
        loadTableSanPham(null);
        loadTableNhanVien();
        refreshComboBoxesBanHang();
    }

    // =========================================================================
    // TAB 1: BAN HANG & LAP HOA DON
    // =========================================================================
    private JPanel createTabBanHang() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top: Thong tin hoa don & chon san pham
        JPanel pnlTop = new JPanel(new GridLayout(2, 1, 8, 8));

        JPanel pnlHDInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        pnlHDInfo.setBorder(new TitledBorder("Thông tin Hóa đơn"));
        txtMaHD = new JTextField("HD" + (System.currentTimeMillis() % 100000), 12);
        cboNhanVien = new JComboBox<>();
        cboNhanVien.setPreferredSize(new Dimension(240, 28));
        JButton btnTaoMoiHD = new JButton("Tạo mã HĐ mới");
        btnTaoMoiHD.addActionListener(e -> resetGioHang());

        pnlHDInfo.add(new JLabel("Mã Hóa Đơn:"));
        pnlHDInfo.add(txtMaHD);
        pnlHDInfo.add(new JLabel("Nhân viên thu ngân:"));
        pnlHDInfo.add(cboNhanVien);
        pnlHDInfo.add(btnTaoMoiHD);

        JPanel pnlChonSP = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        pnlChonSP.setBorder(new TitledBorder("Chọn mặt hàng"));
        cboSanPham = new JComboBox<>();
        cboSanPham.setPreferredSize(new Dimension(360, 28));
        spnSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        spnSoLuong.setPreferredSize(new Dimension(70, 28));
        JButton btnThemVaoGio = new JButton("Thêm vào giỏ");
        btnThemVaoGio.setBackground(new Color(0, 120, 215));
        btnThemVaoGio.setOpaque(true); btnThemVaoGio.setBorderPainted(false); btnThemVaoGio.setForeground(Color.WHITE);
        btnThemVaoGio.addActionListener(e -> themVaoGioHang());

        pnlChonSP.add(new JLabel("Sản phẩm:"));
        pnlChonSP.add(cboSanPham);
        pnlChonSP.add(new JLabel("Số lượng:"));
        pnlChonSP.add(spnSoLuong);
        pnlChonSP.add(btnThemVaoGio);

        pnlTop.add(pnlHDInfo);
        pnlTop.add(pnlChonSP);
        panel.add(pnlTop, BorderLayout.NORTH);

        // Center: Bang gio hang
        String[] cols = {"Mã SP", "Tên sản phẩm", "Đơn vị", "Đơn giá (VNĐ)", "Số lượng", "Thành tiền (VNĐ)"};
        modelGioHang = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblGioHang = new JTable(modelGioHang);
        tblGioHang.setRowHeight(26);
        panel.add(new JScrollPane(tblGioHang), BorderLayout.CENTER);

        // Bottom: Tong tien & Thanh toan
        JPanel pnlBottom = new JPanel(new BorderLayout());
        lblTongTien = new JLabel("TỔNG THANH TOÁN: 0 VNĐ");
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTongTien.setForeground(new Color(200, 0, 0));

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnXoaDong = new JButton("Xóa món đã chọn");
        btnXoaDong.addActionListener(e -> {
            int row = tblGioHang.getSelectedRow();
            if (row >= 0 && hoaDonHienTai != null) {
                hoaDonHienTai.getDanhSachChiTiet().remove(row);
                capNhatBangGioHang();
            }
        });

        JButton btnThanhToan = new JButton("THANH TOÁN");
        btnThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnThanhToan.setBackground(new Color(40, 167, 69));
        btnThanhToan.setOpaque(true); btnThanhToan.setBorderPainted(false); btnThanhToan.setForeground(Color.WHITE);
        btnThanhToan.setPreferredSize(new Dimension(250, 38));
        btnThanhToan.addActionListener(e -> thanhToanHoaDon());

        pnlActions.add(btnXoaDong);
        pnlActions.add(btnThanhToan);

        pnlBottom.add(lblTongTien, BorderLayout.WEST);
        pnlBottom.add(pnlActions, BorderLayout.EAST);
        panel.add(pnlBottom, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshComboBoxesBanHang() {
        try {
            dsNhanVienCache = nhanVienDAO.getAll();
            cboNhanVien.removeAllItems();
            for (NhanVien nv : dsNhanVienCache) {
                cboNhanVien.addItem(nv.getMaNV() + " - " + nv.getHoTen());
            }

            dsSanPhamCache = sanPhamDAO.getAll();
            cboSanPham.removeAllItems();
            for (SanPham sp : dsSanPhamCache) {
                cboSanPham.addItem(String.format("%s - %s (Tồn: %d %s | %,.0fđ)",
                        sp.getMaSP(), sp.getTenSP(), sp.getSoLuongTon(), sp.getDonViTinh(), sp.getGia()));
            }
        } catch (Exception ex) {
            showError("Lỗi nạp danh sách bán hàng: " + ex.getMessage());
        }
    }

    private void resetGioHang() {
        txtMaHD.setText("HD" + (System.currentTimeMillis() % 100000));
        hoaDonHienTai = null;
        modelGioHang.setRowCount(0);
        lblTongTien.setText("TỔNG THANH TOÁN: 0 VNĐ");
    }

    private void themVaoGioHang() {
        int idxNV = cboNhanVien.getSelectedIndex();
        int idxSP = cboSanPham.getSelectedIndex();
        if (idxNV < 0 || idxSP < 0) {
            showError("Vui lòng chọn nhân viên và sản phẩm!");
            return;
        }
        try {
            if (hoaDonHienTai == null) {
                hoaDonHienTai = new HoaDon(txtMaHD.getText().trim(), dsNhanVienCache.get(idxNV));
            }
            SanPham sp = dsSanPhamCache.get(idxSP);
            int sl = (Integer) spnSoLuong.getValue();
            if (sl > sp.getSoLuongTon()) {
                showError("Số lượng tồn kho không đủ (Còn lại: " + sp.getSoLuongTon() + ")");
                return;
            }
            hoaDonHienTai.themChiTiet(new ChiTietHoaDon(sp, sl));
            capNhatBangGioHang();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void capNhatBangGioHang() {
        modelGioHang.setRowCount(0);
        if (hoaDonHienTai == null) return;
        for (ChiTietHoaDon ct : hoaDonHienTai.getDanhSachChiTiet()) {
            SanPham sp = ct.getSanPham();
            modelGioHang.addRow(new Object[]{
                    sp.getMaSP(),
                    sp.getTenSP(),
                    sp.getDonViTinh(),
                    String.format("%,.0f", ct.getDonGia()),
                    ct.getSoLuong(),
                    String.format("%,.0f", ct.tinhThanhTien())
            });
        }
        lblTongTien.setText(String.format("TỔNG THANH TOÁN: %,.0f VNĐ", hoaDonHienTai.tinhTongTien()));
    }

    private void thanhToanHoaDon() {
        if (hoaDonHienTai == null || hoaDonHienTai.getDanhSachChiTiet().isEmpty()) {
            showError("Giỏ hàng đang trống!");
            return;
        }
        try {
            hoaDonHienTai.setMaHD(txtMaHD.getText().trim());
            int idxNV = cboNhanVien.getSelectedIndex();
            hoaDonHienTai.setNhanVien(dsNhanVienCache.get(idxNV));

            if (hoaDonDAO.insertHoaDon(hoaDonHienTai)) {
                JOptionPane.showMessageDialog(this,
                        "Thanh toán thành công hóa đơn " + hoaDonHienTai.getMaHD() + "!\nTồn kho đã được cập nhật.",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                resetGioHang();
                loadAllData();
            }
        } catch (Exception ex) {
            showError("Lỗi lưu hóa đơn: " + ex.getMessage());
        }
    }

    // =========================================================================
    // TAB 2: QUAN LY SAN PHAM
    // =========================================================================
    private JPanel createTabSanPham() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top: Tim kiem
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtTimSP = new JTextField(25);
        JButton btnTim = new JButton("Tìm kiếm theo tên");
        JButton btnTaiLai = new JButton("Hiển thị tất cả");
        btnTim.addActionListener(e -> loadTableSanPham(txtTimSP.getText().trim()));
        btnTaiLai.addActionListener(e -> {
            txtTimSP.setText("");
            loadTableSanPham(null);
        });
        pnlSearch.add(new JLabel("Từ khóa:"));
        pnlSearch.add(txtTimSP);
        pnlSearch.add(btnTim);
        pnlSearch.add(btnTaiLai);
        panel.add(pnlSearch, BorderLayout.NORTH);

        // Center: Bang san pham
        String[] cols = {"Mã SP", "Tên sản phẩm", "Loại", "Giá bán (VNĐ)", "Tồn kho", "Đơn vị", "Chi tiết đặc thù"};
        modelSanPham = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSanPham = new JTable(modelSanPham);
        tblSanPham.setRowHeight(25);
        tblSanPham.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblSanPham.getSelectedRow() >= 0) {
                dienFormSanPhamTuBang(tblSanPham.getSelectedRow());
            }
        });
        panel.add(new JScrollPane(tblSanPham), BorderLayout.CENTER);

        // Bottom: Form nhap lieu + Nut bam
        JPanel pnlFormWrap = new JPanel(new BorderLayout(5, 5));
        pnlFormWrap.setBorder(new TitledBorder("Thông tin chi tiết Sản phẩm"));

        JPanel pnlFields = new JPanel(new GridLayout(2, 4, 10, 8));
        txtMaSP = new JTextField();
        txtTenSP = new JTextField();
        txtGia = new JTextField();
        txtTonKho = new JTextField();
        txtDonVi = new JTextField();
        cboLoaiSP = new JComboBox<>(new String[]{"THUC_PHAM", "DO_GIA_DUNG", "NUOC_GIAI_KHAT"});
        txtThuocTinhRieng = new JTextField();
        lblThuocTinhRieng = new JLabel("Hạn sử dụng (yyyy-MM-dd):");

        cboLoaiSP.addActionListener(e -> {
            String loai = (String) cboLoaiSP.getSelectedItem();
            if ("THUC_PHAM".equals(loai)) lblThuocTinhRieng.setText("Hạn sử dụng (yyyy-MM-dd):");
            else if ("DO_GIA_DUNG".equals(loai)) lblThuocTinhRieng.setText("Bảo hành (tháng):");
            else lblThuocTinhRieng.setText("Dung tích (ml):");
        });

        pnlFields.add(taoCapNhap("Mã sản phẩm:", txtMaSP));
        pnlFields.add(taoCapNhap("Tên sản phẩm:", txtTenSP));
        pnlFields.add(taoCapNhap("Giá bán (VNĐ):", txtGia));
        pnlFields.add(taoCapNhap("Số lượng tồn:", txtTonKho));
        pnlFields.add(taoCapNhap("Đơn vị tính:", txtDonVi));
        pnlFields.add(taoCapNhap("Phân loại:", cboLoaiSP));
        pnlFields.add(taoCapNhapCustom(lblThuocTinhRieng, txtThuocTinhRieng));
        pnlFields.add(new JLabel(""));

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnThem = new JButton("Thêm mới");
        JButton btnSua = new JButton("Cập nhật");
        JButton btnXoa = new JButton("Xóa sản phẩm");
        JButton btnClear = new JButton("Làm trắng form");

        btnThem.addActionListener(e -> xuLyLuuSanPham(true));
        btnSua.addActionListener(e -> xuLyLuuSanPham(false));
        btnXoa.addActionListener(e -> xuLyXoaSanPham());
        btnClear.addActionListener(e -> {
            txtMaSP.setText("");
            txtTenSP.setText("");
            txtGia.setText("");
            txtTonKho.setText("");
            txtDonVi.setText("");
            txtThuocTinhRieng.setText("");
            txtMaSP.setEditable(true);
        });

        pnlBtns.add(btnThem);
        pnlBtns.add(btnSua);
        pnlBtns.add(btnXoa);
        pnlBtns.add(btnClear);

        pnlFormWrap.add(pnlFields, BorderLayout.CENTER);
        pnlFormWrap.add(pnlBtns, BorderLayout.SOUTH);
        panel.add(pnlFormWrap, BorderLayout.SOUTH);

        return panel;
    }

    private void loadTableSanPham(String keyword) {
        try {
            List<SanPham> list = (keyword == null || keyword.isEmpty())
                    ? sanPhamDAO.getAll()
                    : sanPhamDAO.searchByName(keyword);
            modelSanPham.setRowCount(0);
            for (SanPham sp : list) {
                String loai = "";
                String dacThu = "";
                if (sp instanceof ThucPham tp) {
                    loai = "THUC_PHAM";
                    dacThu = tp.getHanSuDung() != null ? tp.getHanSuDung().toString() : "";
                } else if (sp instanceof DoGiaDung dgd) {
                    loai = "DO_GIA_DUNG";
                    dacThu = dgd.getThoiGianBaoHanh() + " tháng";
                } else if (sp instanceof NuocGiaiKhat ngk) {
                    loai = "NUOC_GIAI_KHAT";
                    dacThu = String.format("%.0f ml", ngk.getDungTich());
                }
                modelSanPham.addRow(new Object[]{
                        sp.getMaSP(), sp.getTenSP(), loai,
                        String.format("%.0f", sp.getGia()),
                        sp.getSoLuongTon(), sp.getDonViTinh(), dacThu
                });
            }
        } catch (Exception ex) {
            showError("Lỗi tải sản phẩm: " + ex.getMessage());
        }
    }

    private void dienFormSanPhamTuBang(int row) {
        txtMaSP.setText(modelSanPham.getValueAt(row, 0).toString());
        txtMaSP.setEditable(false);
        txtTenSP.setText(modelSanPham.getValueAt(row, 1).toString());
        String loai = modelSanPham.getValueAt(row, 2).toString();
        cboLoaiSP.setSelectedItem(loai);
        txtGia.setText(modelSanPham.getValueAt(row, 3).toString());
        txtTonKho.setText(modelSanPham.getValueAt(row, 4).toString());
        txtDonVi.setText(modelSanPham.getValueAt(row, 5).toString());
        String dacThu = modelSanPham.getValueAt(row, 6).toString().replace(" tháng", "").replace(" ml", "").trim();
        txtThuocTinhRieng.setText(dacThu);
    }

    private void xuLyLuuSanPham(boolean isInsert) {
        try {
            String ma = txtMaSP.getText().trim();
            String ten = txtTenSP.getText().trim();
            double gia = Double.parseDouble(txtGia.getText().trim());
            int ton = Integer.parseInt(txtTonKho.getText().trim());
            String dvt = txtDonVi.getText().trim();
            String loai = (String) cboLoaiSP.getSelectedItem();
            String rieng = txtThuocTinhRieng.getText().trim();

            SanPham sp;
            if ("THUC_PHAM".equals(loai)) {
                LocalDate hsd = rieng.isEmpty() ? null : LocalDate.parse(rieng);
                sp = new ThucPham(ma, ten, gia, ton, dvt, hsd);
            } else if ("DO_GIA_DUNG".equals(loai)) {
                int bh = rieng.isEmpty() ? 0 : Integer.parseInt(rieng);
                sp = new DoGiaDung(ma, ten, gia, ton, dvt, bh);
            } else {
                double dt = rieng.isEmpty() ? 0 : Double.parseDouble(rieng);
                sp = new NuocGiaiKhat(ma, ten, gia, ton, dvt, dt);
            }

            boolean ok = isInsert ? sanPhamDAO.insert(sp) : sanPhamDAO.update(sp);
            if (ok) {
                JOptionPane.showMessageDialog(this, isInsert ? "Thêm sản phẩm thành công!" : "Cập nhật thành công!");
                loadAllData();
            }
        } catch (Exception ex) {
            showError("Dữ liệu không hợp lệ hoặc lỗi SQL: " + ex.getMessage());
        }
    }

    private void xuLyXoaSanPham() {
        String ma = txtMaSP.getText().trim();
        if (ma.isEmpty()) {
            showError("Vui lòng chọn sản phẩm cần xóa trên bảng!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa sản phẩm " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (sanPhamDAO.delete(ma)) {
                    JOptionPane.showMessageDialog(this, "Đã xóa sản phẩm!");
                    loadAllData();
                }
            } catch (Exception ex) {
                showError("Không thể xóa (sản phẩm có thể đã nằm trong hóa đơn): " + ex.getMessage());
            }
        }
    }

    // =========================================================================
    // TAB 3: QUAN LY NHAN VIEN
    // =========================================================================
    private JPanel createTabNhanVien() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] cols = {"Mã NV", "Họ và tên", "Số điện thoại", "Chức vụ", "Lương cơ bản (VNĐ)"};
        modelNhanVien = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblNhanVien = new JTable(modelNhanVien);
        tblNhanVien.setRowHeight(25);
        tblNhanVien.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblNhanVien.getSelectedRow() >= 0) {
                int r = tblNhanVien.getSelectedRow();
                txtMaNV.setText(modelNhanVien.getValueAt(r, 0).toString());
                txtMaNV.setEditable(false);
                txtHoTen.setText(modelNhanVien.getValueAt(r, 1).toString());
                txtSDT.setText(modelNhanVien.getValueAt(r, 2).toString());
                txtChucVu.setText(modelNhanVien.getValueAt(r, 3).toString());
                txtLuong.setText(modelNhanVien.getValueAt(r, 4).toString());
            }
        });
        panel.add(new JScrollPane(tblNhanVien), BorderLayout.CENTER);

        JPanel pnlForm = new JPanel(new BorderLayout(5, 5));
        pnlForm.setBorder(new TitledBorder("Thông tin Nhân viên"));
        JPanel pnlFields = new JPanel(new GridLayout(1, 5, 10, 5));
        txtMaNV = new JTextField();
        txtHoTen = new JTextField();
        txtSDT = new JTextField();
        txtChucVu = new JTextField();
        txtLuong = new JTextField();

        pnlFields.add(taoCapNhap("Mã NV:", txtMaNV));
        pnlFields.add(taoCapNhap("Họ tên:", txtHoTen));
        pnlFields.add(taoCapNhap("SĐT (10 số):", txtSDT));
        pnlFields.add(taoCapNhap("Chức vụ:", txtChucVu));
        pnlFields.add(taoCapNhap("Lương (VNĐ):", txtLuong));

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnThem = new JButton("Thêm NV");
        JButton btnSua = new JButton("Cập nhật NV");
        JButton btnXoa = new JButton("Xóa NV");
        JButton btnClear = new JButton("Làm mới");

        btnThem.addActionListener(e -> xuLyLuuNhanVien(true));
        btnSua.addActionListener(e -> xuLyLuuNhanVien(false));
        btnXoa.addActionListener(e -> {
            String ma = txtMaNV.getText().trim();
            if (!ma.isEmpty() && JOptionPane.showConfirmDialog(this, "Xóa nhân viên " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    if (nhanVienDAO.delete(ma)) {
                        loadAllData();
                    }
                } catch (Exception ex) {
                    showError("Lỗi xóa nhân viên: " + ex.getMessage());
                }
            }
        });
        btnClear.addActionListener(e -> {
            txtMaNV.setText("");
            txtHoTen.setText("");
            txtSDT.setText("");
            txtChucVu.setText("");
            txtLuong.setText("");
            txtMaNV.setEditable(true);
        });

        pnlBtns.add(btnThem);
        pnlBtns.add(btnSua);
        pnlBtns.add(btnXoa);
        pnlBtns.add(btnClear);

        pnlForm.add(pnlFields, BorderLayout.CENTER);
        pnlForm.add(pnlBtns, BorderLayout.SOUTH);
        panel.add(pnlForm, BorderLayout.SOUTH);

        return panel;
    }

    private void loadTableNhanVien() {
        try {
            modelNhanVien.setRowCount(0);
            for (NhanVien nv : nhanVienDAO.getAll()) {
                modelNhanVien.addRow(new Object[]{
                        nv.getMaNV(), nv.getHoTen(), nv.getSoDienThoai(), nv.getChucVu(),
                        String.format("%.0f", nv.getLuong())
                });
            }
        } catch (Exception ex) {
            showError("Lỗi tải nhân viên: " + ex.getMessage());
        }
    }

    private void xuLyLuuNhanVien(boolean isInsert) {
        try {
            NhanVien nv = new NhanVien(
                    txtMaNV.getText().trim(),
                    txtHoTen.getText().trim(),
                    txtSDT.getText().trim(),
                    txtChucVu.getText().trim(),
                    Double.parseDouble(txtLuong.getText().trim())
            );
            boolean ok = isInsert ? nhanVienDAO.insert(nv) : nhanVienDAO.update(nv);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Lưu thông tin nhân viên thành công!");
                loadAllData();
            }
        } catch (Exception ex) {
            showError("Lỗi lưu nhân viên: " + ex.getMessage());
        }
    }

    // =========================================================================
    // TAB 4: BAO CAO THONG KE & TRA CUU HOA DON
    // =========================================================================
    private JPanel createTabThongKe() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtTuNgay = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
        txtDenNgay = new JTextField(LocalDate.now().toString(), 10);

        JButton btnDoanhThu = new JButton("Thống kê Doanh thu");
        JButton btnTop5 = new JButton("Top 5 Bán chạy");
        JButton btnCanhBaoKho = new JButton("Cảnh báo Tồn kho & Hạn dùng");
        JButton btnXemTatCaHD = new JButton("Lịch sử Hóa đơn");

        btnDoanhThu.addActionListener(e -> xemDoanhThu());
        btnTop5.addActionListener(e -> xemTop5());
        btnCanhBaoKho.addActionListener(e -> xemCanhBaoKho());
        btnXemTatCaHD.addActionListener(e -> xemLichSuHoaDon());

        pnlControls.add(new JLabel("Từ ngày:"));
        pnlControls.add(txtTuNgay);
        pnlControls.add(new JLabel("Đến ngày:"));
        pnlControls.add(txtDenNgay);
        pnlControls.add(btnDoanhThu);
        pnlControls.add(btnTop5);
        pnlControls.add(btnCanhBaoKho);
        pnlControls.add(btnXemTatCaHD);

        panel.add(pnlControls, BorderLayout.NORTH);

        txtBaoCao = new JTextArea();
        txtBaoCao.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtBaoCao.setEditable(false);
        panel.add(new JScrollPane(txtBaoCao), BorderLayout.CENTER);

        return panel;
    }

    private void xemDoanhThu() {
        try {
            LocalDate tu = LocalDate.parse(txtTuNgay.getText().trim());
            LocalDate den = LocalDate.parse(txtDenNgay.getText().trim());
            double[] kq = thongKeDAO.thongKeDoanhThu(tu, den);
            txtBaoCao.setText(String.format(
                    "=== BÁO CÁO DOANH THU TỪ %s ĐẾN %s ===\n\n" +
                    "- Tổng số hóa đơn đã lập : %.0f hóa đơn\n" +
                    "- Tổng doanh thu đạt được: %,.0f VNĐ\n",
                    tu, den, kq[0], kq[1]
            ));
        } catch (Exception ex) {
            showError("Lỗi thống kê doanh thu (kiểm tra định dạng ngày yyyy-MM-dd): " + ex.getMessage());
        }
    }

    private void xemTop5() {
        try {
            List<String> list = thongKeDAO.getTopSanPhamBanChay(5);
            StringBuilder sb = new StringBuilder("=== TOP 5 SẢN PHẨM BÁN CHẠY NHẤT ===\n\n");
            for (String s : list) sb.append(s).append("\n");
            txtBaoCao.setText(sb.toString());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void xemCanhBaoKho() {
        try {
            StringBuilder sb = new StringBuilder("=== CẢNH BÁO HÀNG SẮP HẾT (TỒN <= 10) ===\n");
            List<String> sapHet = thongKeDAO.getSanPhamSapHetHang(10);
            if (sapHet.isEmpty()) sb.append("Không có sản phẩm nào dưới mức tồn kho an toàn.\n");
            else for (String s : sapHet) sb.append(s).append("\n");

            sb.append("\n=== CẢNH BÁO THỰC PHẨM SẮP HẾT HẠN (TRONG 30 NGÀY TỚI) ===\n");
            List<String> hetHan = thongKeDAO.getThucPhamSapHetHan(30);
            if (hetHan.isEmpty()) sb.append("Không có thực phẩm nào sắp hết hạn.\n");
            else for (String s : hetHan) sb.append(s).append("\n");

            txtBaoCao.setText(sb.toString());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void xemLichSuHoaDon() {
        try {
            List<HoaDon> dsHD = hoaDonDAO.getAll();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            StringBuilder sb = new StringBuilder("=== DANH SÁCH LỊCH SỬ HÓA ĐƠN ===\n\n");
            for (HoaDon hd : dsHD) {
                sb.append(String.format("Mã HĐ: %-10s | Ngày: %-19s | Thu ngân: %-20s | Tổng tiền: %,.0f VNĐ\n",
                        hd.getMaHD(), hd.getNgayLap().format(fmt),
                        hd.getNhanVien() != null ? hd.getNhanVien().getHoTen() : "N/A",
                        hd.tinhTongTien()));
                for (ChiTietHoaDon ct : hd.getDanhSachChiTiet()) {
                    sb.append(String.format("    + %-28s x %d %s = %,.0f VNĐ\n",
                            ct.getSanPham().getTenSP(), ct.getSoLuong(),
                            ct.getSanPham().getDonViTinh(), ct.tinhThanhTien()));
                }
                sb.append("--------------------------------------------------------------------------------------\n");
            }
            txtBaoCao.setText(sb.toString());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // --- Helper UI ---
    private JPanel taoCapNhap(String label, JComponent comp) {
        return taoCapNhapCustom(new JLabel(label), comp);
    }

    private JPanel taoCapNhapCustom(JLabel lbl, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(2, 2));
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }
private javax.swing.JMenuBar createBackupMenuBar() {
        javax.swing.JMenuBar menuBar = new javax.swing.JMenuBar();
        javax.swing.JMenu menuSystem = new javax.swing.JMenu("Hệ thống");

        javax.swing.JMenuItem itemBackup = new javax.swing.JMenuItem("Sao lưu dữ liệu (.db)...");
        javax.swing.JMenuItem itemRestore = new javax.swing.JMenuItem("Khôi phục dữ liệu (.db)...");

        itemBackup.addActionListener(e -> handleBackup());
        itemRestore.addActionListener(e -> handleRestore());

        menuSystem.add(itemBackup);
        menuSystem.add(itemRestore);
        menuBar.add(menuSystem);
        return menuBar;
    }

    private void handleBackup() {
        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setDialogTitle("Chọn nơi lưu bản sao lưu CSDL");
        String defaultName = "backup_taphoa_" +
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".db";
        chooser.setSelectedFile(new java.io.File(defaultName));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("SQLite Database (*.db)", "db"));

        if (chooser.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File dest = chooser.getSelectedFile();
            if (!dest.getName().toLowerCase().endsWith(".db")) {
                dest = new java.io.File(dest.getAbsolutePath() + ".db");
            }
            try {
                DatabaseBackupUtil.backupDatabase(dest);
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Sao lưu thành công!\nĐã lưu tại: " + dest.getAbsolutePath(),
                        "Thành công", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Lỗi sao lưu: " + ex.getMessage(),
                        "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleRestore() {
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
                "Khôi phục sẽ GHI ĐÈ toàn bộ dữ liệu hiện tại.\n" +
                "(Hệ thống tự động tạo bản dự phòng .bak trước khi ghi đè)\n\n" +
                "Bạn có chắc chắn muốn tiếp tục?",
                "Xác nhận khôi phục",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);

        if (confirm != javax.swing.JOptionPane.YES_OPTION) return;

        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
        chooser.setDialogTitle("Chọn file sao lưu (.db) để khôi phục");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("SQLite Database (*.db)", "db"));

        if (chooser.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            try {
                java.nio.file.Path bakPath = DatabaseBackupUtil.restoreDatabase(chooser.getSelectedFile());
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Khôi phục thành công!\nBản dự phòng cũ lưu tại: " + bakPath.toAbsolutePath() +
                        "\n\nVui lòng KHỞI ĐỘNG LẠI ứng dụng.",
                        "Hoàn tất", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Lỗi khôi phục: " + ex.getMessage(),
                        "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }}