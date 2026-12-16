# Hệ Thống Quản Lý Bán Hàng Cửa Hàng Tạp Hóa

Đồ án môn học xây dựng ứng dụng quản lý bán hàng tạp hóa trên giao diện Console bằng **Java** kết nối **SQL Server** qua **JDBC**.

## Chức năng chính
- **Quản lý sản phẩm:** Thêm, sửa, xóa, tìm kiếm sản phẩm theo 3 nhóm (Thực phẩm, Đồ gia dụng, Nước giải khát).
- **Quản lý nhân viên:** Thêm, cập nhật thông tin và chức vụ nhân viên.
- **Bán hàng & Lập hóa đơn:** Tạo hóa đơn, tự động tính tiền và cập nhật trừ số lượng tồn kho.
- **Thống kê & Cảnh báo:** Xem doanh thu theo ngày/khoảng thời gian, top sản phẩm bán chạy, cảnh báo hàng sắp hết tồn kho và thực phẩm sắp hết hạn.

## Công nghệ sử dụng
- **Ngôn ngữ:** Java (JDK 25)
- **Cơ sở dữ liệu:** Microsoft SQL Server
- **Thư viện:** SQL Server JDBC Driver (`mssql-jdbc`)
- **Mô hình tổ chức:** Chia 3 gói chính `model`, `dao`, `util`

## Cấu trúc thư mục
```text
Quan-ly-tap-hoa/
├── database/
│   ├── schema.sql          # Tạo database và các bảng
│   └── seed_data.sql       # Dữ liệu mẫu
├── lib/                    # Thư viện JDBC Driver (.jar)
├── src/
│   ├── model/              # Các lớp đối tượng (SanPham, NhanVien, HoaDon,...)
│   ├── dao/                # Các lớp truy xuất dữ liệu SQL Server
│   ├── util/               # Kết nối CSDL (DatabaseConnection)
│   └── Main.java           # Menu chương trình chính
└── db.properties.example   # File mẫu cấu hình kết nối SQL Server
```
## Cách chạy chương trình
1. Mở SSMS, chạy file `database/schema.sql` rồi chạy tiếp `database/seed_data.sql`.
2. **Quan trọng:** Tìm file `db.properties.example`, xóa đuôi `.example` để đổi tên thành `db.properties` (chương trình bắt buộc đọc file này để kết nối CSDL), sau đó mở lên và chỉnh lại chuỗi kết nối cho đúng với SQL Server trên máy của bạn.
3. Mở PowerShell tại thư mục dự án, biên dịch và chạy:
```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
javac -encoding UTF-8 -d out src\model\*.java src\util\*.java src\dao\*.java src\Main.java
java --enable-native-access=ALL-UNNAMED "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp "out;lib/*" Main
```
