# Hệ Thống Quản Lý Bán Hàng Cửa Hàng Tạp Hóa (Java Swing + SQLite)

Ứng dụng Desktop quản lý bán hàng cửa hàng tạp hóa được xây dựng bằng **Java Swing** kết hợp cơ sở dữ liệu nhúng **SQLite**, cho phép chạy độc lập (**Portable**) trên mọi máy tính Windows mà không cần cài đặt máy chủ cơ sở dữ liệu hay JDK.

## ✨ Tính năng chính
1. **Bán hàng & Lập hóa đơn:** Chọn sản phẩm, tự động tính thành tiền, trừ tồn kho và lưu hóa đơn tức thì thông qua JDBC Transaction.
2. **Quản lý Sản phẩm:** Thêm, sửa, xóa, tìm kiếm theo 3 nhóm hàng (`THUC_PHAM`, `DO_GIA_DUNG`, `NUOC_GIAI_KHAT`) kèm thuộc tính đặc thù (hạn sử dụng, thời gian bảo hành, dung tích).
3. **Quản lý Nhân viên:** Quản lý thông tin hồ sơ, chức vụ và mức lương nhân viên.
4. **Báo cáo & Tra cứu Hóa đơn:** Thống kê doanh thu, Top 5 sản phẩm bán chạy nhất, cảnh báo sản phẩm sắp hết hạn và tra cứu chi tiết từng hóa đơn.
5. **Hệ thống (Sao lưu & Khôi phục):** Cho phép sao lưu và khôi phục trực tiếp tệp cơ sở dữ liệu (`qltaphoa.db`) ngay trên giao diện, kèm cơ chế tự động tương thích ngược với dữ liệu cũ.

## 📥 Hướng dẫn sử dụng

### Cách 1: Dành cho người dùng cuối (Bản Portable — Chạy ngay, không cần cài đặt)
1. Truy cập mục **Releases** ở cột bên phải và tải về tệp **`QuanLyTapHoa-Windows-Portable.zip`** mới nhất.
2. Giải nén tệp vừa tải về máy.
3. Nhấp đúp chuột vào **`QuanLyTapHoa.exe`** để khởi động phần mềm (tệp cơ sở dữ liệu `qltaphoa.db` cùng dữ liệu mẫu sẽ tự động được khởi tạo ngay lần chạy đầu tiên).

### Cách 2: Dành cho lập trình viên (Chạy trực tiếp từ mã nguồn)
1. **Yêu cầu môi trường:** JDK 17 trở lên.
2. **Cấu hình kết nối (tùy chọn):** Tệp `db.properties` mặc định trỏ tới `jdbc:sqlite:qltaphoa.db` (có thể tham khảo mẫu tại `db.properties.example`).
3. **Khởi chạy nhanh:** Nhấp đúp chuột vào tệp `RunApp.bat` ở thư mục gốc dự án để biên dịch và mở giao diện ứng dụng.

## 🗂️ Cấu trúc thư mục
* `src/`: Mã nguồn Java (`Main.java`, `model/`, `dao/`, `ui/`, `util/`).
* `lib/`: Thư viện trình điều khiển kết nối cơ sở dữ liệu (`sqlite-jdbc-3.55.0.0.jar`).
* `database/`: Kịch bản khởi tạo bảng và dữ liệu mẫu tham khảo.

## 📝 Lịch sử phiên bản (Changelog)

### v1.1.1 (20/12/2026)
- **Tính năng mới:** Thêm menu **Hệ thống** hỗ trợ **Sao lưu & Khôi phục** cơ sở dữ liệu (`.db`) trực tiếp trên ứng dụng.
- **Sửa lỗi xóa sản phẩm:** Áp dụng cơ chế **xóa mềm** (`TrangThai`) giúp xử lý dứt điểm lỗi khóa ngoại (`FOREIGN KEY constraint failed`) khi xóa sản phẩm đã từng bán hoặc tồn kho bằng 0, đồng thời giữ nguyên lịch sử hóa đơn cũ.
- **Tương thích ngược:** Tự động kiểm tra và bổ sung cột `TrangThai` khi mở ứng dụng để chạy ổn định với các file dữ liệu `.db` cũ sau khi khôi phục.
- **Giao diện:** Sửa lỗi cắt chữ trên nút **THANH TOÁN** tại màn hình bán hàng.
