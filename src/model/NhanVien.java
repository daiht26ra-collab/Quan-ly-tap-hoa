package model;

public class NhanVien {
    // Thuoc tinh private de dam bao tinh dong goi (Encapsulation)
    private String maNV;
    private String hoTen;
    private String soDienThoai;
    private String chucVu;
    private double luong;

    // Constructor khong tham so
    public NhanVien() {
    }

    // Constructor day du tham so (goi setter de kiem tra du lieu)
    public NhanVien(String maNV, String hoTen, String soDienThoai, String chucVu, double luong) {
        setMaNV(maNV);
        setHoTen(hoTen);
        setSoDienThoai(soDienThoai);
        setChucVu(chucVu);
        setLuong(luong);
    }

    // Getter va Setter
    public String getMaNV() {
        return maNV;
    }

    public void setMaNV(String maNV) {
        if (maNV == null || maNV.trim().isEmpty()) {
            throw new IllegalArgumentException("Ma nhan vien khong duoc de trong!");
        }
        this.maNV = maNV.trim();
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        if (hoTen == null || hoTen.trim().isEmpty()) {
            throw new IllegalArgumentException("Ho ten khong duoc de trong!");
        }
        this.hoTen = hoTen.trim();
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        // Kiem tra chuoi phai gom dung 10 chu so (0-9)
        if (soDienThoai == null || !soDienThoai.matches("\\d{10}")) {
            throw new IllegalArgumentException("So dien thoai phai gom dung 10 chu so!");
        }
        this.soDienThoai = soDienThoai;
    }

    public String getChucVu() {
        return chucVu;
    }

    public void setChucVu(String chucVu) {
        this.chucVu = chucVu;
    }

    public double getLuong() {
        return luong;
    }

    public void setLuong(double luong) {
        if (luong < 0) {
            throw new IllegalArgumentException("Luong khong duoc am!");
        }
        this.luong = luong;
    }

    // Phuong thuc hien thi thong tin nhan vien
    public String hienThiThongTin() {
        return String.format("Ma NV: %s | Ho ten: %s | SDT: %s | Chuc vu: %s | Luong: %.0f VND",
                maNV, hoTen, soDienThoai, chucVu, luong);
    }
}