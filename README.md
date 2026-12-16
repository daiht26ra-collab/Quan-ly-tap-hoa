# Hệ Thống Quản Lý Bán Hàng Cửa Hàng Tạp Hóa (Desktop App)

Ứng dụng quản lý bán hàng cửa hàng tạp hóa trên nền tảng **Windows Desktop** được xây dựng bằng **Java Swing** kết nối **Microsoft SQL Server** qua **JDBC** theo kiến trúc 3 lớp (Model - DAO - UI/Util).

---

## Tính năng chính

1. **Bán hàng & Lập hóa đơn:**
   - Chọn sản phẩm, kiểm tra tồn kho trực tiếp, tự động tính tổng tiền thanh toán.
   - Sử dụng **JDBC Transaction** đảm bảo lưu hóa đơn và trừ số lượng tồn kho đồng bộ, an toàn dữ liệu.
2. **Quản lý Sản phẩm:**
   - Xem danh sách mặt hàng, thêm mới, cập nhật giá bán/số lượng tồn, xóa và tìm kiếm sản phẩm.
3. **Quản lý Nhân viên:**
   - Quản lý thông tin nhân viên thu ngân phục vụ việc lập hóa đơn và đối soát doanh thu.
4. **Báo cáo & Tra cứu Hóa đơn:**
   - Thống kê doanh thu, tra cứu chi tiết các hóa đơn đã lập.

---

## Hướng dẫn cài đặt & sử dụng

### Cách 1: Dành cho người dùng cuối (Chạy bản đóng gói .exe — Không cần cài JDK)
1. Truy cập mục **[Releases](../../releases)** ở cột bên phải và tải về tệp **QuanLyTapHoa-Windows.zip** mới nhất.
2. Giải nén tệp vừa tải về máy.
3. Mở **SQL Server Management Studio (SSMS)** và chạy kịch bản SQL trong thư mục `database/` để tạo cơ sở dữ liệu `quan_ly_tap_hoa` cùng dữ liệu mẫu.
4. Mở tệp **db.properties** trong thư mục đã giải nén để kiểm tra/chỉnh sửa thông tin kết nối SQL Server cho phù hợp với máy của bạn.
5. Nhấp đúp chuột vào **QuanLyTapHoa.exe** để khởi động phần mềm.

### Cách 2: Dành cho lập trình viên (Chạy trực tiếp từ mã nguồn)
1. **Yêu cầu môi trường:** JDK 17 trở lên và Microsoft SQL Server.
2. **Khởi tạo cơ sở dữ liệu:** Chạy các tệp kịch bản trong thư mục `database/` trên SQL Server.
3. **Cấu hình kết nối:** Sao chép tệp `db.properties.example` thành `db.properties` và cập nhật chuỗi kết nối SQL Server.
4. **Khởi chạy nhanh:** Nhấp đúp chuột vào tệp **RunApp.bat** ở thư mục gốc dự án (tệp sẽ tự động biên dịch mã nguồn và mở giao diện ứng dụng).

---

## Cấu trúc dự án

```text
Quan-ly-tap-hoa/
├── database/               # Kịch bản SQL tạo bảng và dữ liệu mẫu
├── lib/                    # Thư viện driver Microsoft JDBC cho SQL Server
├── src/
│   ├── model/              # Các lớp thực thể (SanPham, NhanVien, HoaDon...)
│   ├── dao/                # Truy xuất dữ liệu SQL Server (JDBC)
│   ├── util/               # Tiện ích kết nối cơ sở dữ liệu (DBConnection)
│   ├── ui/                 # Giao diện người dùng Java Swing (MainFrame)
│   └── Main.java           # Điểm khởi chạy ứng dụng Desktop
├── db.properties.example   # Tệp mẫu cấu hình kết nối SQL Server
├── RunApp.bat              # Tệp biên dịch và chạy nhanh ứng dụng trên Windows
└── README.md               # Tài liệu hướng dẫn dự án
```
