# Hệ Thống Quản Lý Bán Hàng Cửa Hàng Tạp Hóa (Java Swing + SQLite)

Ứng dụng Desktop quản lý bán hàng cửa hàng tạp hóa được xây dựng bằng **Java Swing** kết hợp cơ sở dữ liệu nhúng **SQLite**, cho phép chạy độc lập (**Portable**) trên mọi máy tính Windows mà không cần cài đặt máy chủ cơ sở dữ liệu hay JDK.

## Tính năng chính
1. **Bán hàng & Lập hóa đơn:** Chọn sản phẩm, tự động tính thành tiền, trừ tồn kho và lưu hóa đơn tức thì.
2. **Quản lý Sản phẩm:** Thêm, sửa, xóa, tìm kiếm theo 3 nhóm hàng (`THUC_PHAM`, `DO_GIA_DUNG`, `NUOC_GIAI_KHAT`) kèm hạn sử dụng, bảo hành, dung tích.
3. **Quản lý Nhân viên:** Quản lý thông tin, chức vụ và mức lương nhân viên.
4. **Báo cáo & Tra cứu Hóa đơn:** Thống kê doanh thu, Top 5 sản phẩm bán chạy, cảnh báo sản phẩm sắp hết hạn và xem chi tiết từng hóa đơn.

## Hướng dẫn sử dụng

### Cách 1: Dành cho người dùng cuối (Chạy ngay — Không cần cài đặt gì thêm)
1. Truy cập mục **Releases** ở cột bên phải và tải về tệp **`QuanLyTapHoa-Windows-Portable.zip`** mới nhất.
2. Giải nén tệp vừa tải về máy.
3. Nhấp đúp chuột vào **`QuanLyTapHoa.exe`** để khởi động phần mềm (cơ sở dữ liệu `qltaphoa.db` và dữ liệu mẫu sẽ tự động được khởi tạo ở lần chạy đầu tiên).

### Cách 2: Dành cho lập trình viên (Chạy trực tiếp từ mã nguồn)
1. **Yêu cầu môi trường:** JDK 17 trở lên.
2. **Cấu hình kết nối (tùy chọn):** Sao chép tệp `db.properties.example` thành `db.properties` (mặc định trỏ tới `jdbc:sqlite:qltaphoa.db`).
3. **Khởi chạy nhanh:** Nhấp đúp chuột vào tệp `RunApp.bat` ở thư mục gốc dự án để biên dịch và mở giao diện ứng dụng.