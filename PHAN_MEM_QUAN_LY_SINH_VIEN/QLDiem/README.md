# QLDiem – Phần mềm quản lý điểm sinh viên

Đề tài: Quản lý sinh viên và kết quả học tập. Ngôn ngữ Java (Swing), cơ sở dữ liệu SQL Server, kết nối bằng JDBC.

## Đăng nhập
Khi mở chương trình sẽ hiện form đăng nhập. Tài khoản mặc định: **admin** / mật khẩu **123456**.
Mật khẩu được lưu dạng mã băm SHA-256 trong bảng TAIKHOAN. Nhập sai 5 lần chương trình tự đóng.
Trong chương trình: menu Hệ thống > Đổi mật khẩu, Đăng xuất (Ctrl+L).
Nếu đã tạo CSDL từ bản cũ, chạy thêm `database/them_TAIKHOAN.sql` để có bảng TAIKHOAN.

## Chức năng
- Quản lý sinh viên: thêm, sửa, xóa, tìm theo mã hoặc họ tên, lọc theo lớp.
- Quản lý môn học: thêm, sửa, xóa, tìm kiếm.
- Quản lý điểm: nhập điểm chuyên cần, giữa kỳ, thi; tự tính điểm trung bình (10% - 30% - 60%) và điểm chữ.
- Tra cứu bảng điểm của một sinh viên theo học kỳ, có điểm trung bình và xếp loại.
- Thống kê điểm trung bình học kỳ và số lượng theo xếp loại.

## Cấu trúc thư mục
```
database/QLDiem.sql        Tạo CSDL QLDiem, bảng (có TAIKHOAN), ràng buộc, chỉ mục, view, hàm, thủ tục, dữ liệu mẫu
database/them_TAIKHOAN.sql Chỉ thêm bảng TAIKHOAN và tài khoản admin cho CSDL đã có
ketnoi.properties         Thông tin kết nối SQL Server (server, port, instance, database, user, password)
lib/                       Đặt mssql-jdbc.jar vào đây
nbproject/                 Cấu hình project NetBeans
src/util                   DBConnect
src/model                  Lop, SinhVien, MonHoc, KetQua, TaiKhoan
src/dao                    SinhVienDAO, MonHocDAO, KetQuaDAO, TaiKhoanDAO
src/view                   FrmDangNhap, MainFrame, DesktopBackground, AppMenuBar, các form
```

## Cài đặt và chạy bằng NetBeans
1. Mở SQL Server Management Studio, mở file `database/QLDiem.sql` và bấm Execute. Script xóa và tạo lại CSDL QLDiem.
2. Bật SQL Server Authentication và giao thức TCP/IP cổng 1433 (SQL Server Configuration Manager), khởi động lại dịch vụ SQL Server.
3. Tải Microsoft JDBC Driver for SQL Server, đặt file jar vào `lib/` với tên `mssql-jdbc.jar` (xem `lib/HUONG_DAN_THEM_DRIVER.txt`).
4. NetBeans: File > Open Project > chọn thư mục `QLDiem`. NetBeans tự tạo file `nbproject/build-impl.xml` lần đầu mở.
5. Mở file `ketnoi.properties` ở thư mục gốc project, sửa `server`, `user`, `password` cho đúng máy của bạn (không cần biên dịch lại). Với SQL Server Express (tên máy\SQLEXPRESS): đặt `server=tên máy`, `instance=SQLEXPRESS`, để trống `port`, và bật dịch vụ SQL Server Browser.
6. Chuột phải project > Clean and Build, sau đó Run (F6). Lớp chính là `view.MainFrame` (mở form đăng nhập trước).

## Kiểm tra kết nối
Trên form đăng nhập bấm **Kiểm tra kết nối**, hoặc menu Hệ thống > Kiểm tra kết nối CSDL. Chương trình hiện máy chủ và CSDL đang dùng, và liệt kê bảng/cột còn thiếu nếu CSDL chưa đúng cấu trúc.

## Chạy không cần NetBeans
Windows: bấm đúp `chay_chuong_trinh.bat` (chạy được cả khi đường dẫn có dấu cách hoặc tiếng Việt). Linux/macOS: `./chay_chuong_trinh.sh`.

## Phím tắt
Ctrl+1 sinh viên, Ctrl+2 môn học, Ctrl+3 điểm, Ctrl+4 tra cứu bảng điểm, Ctrl+5 thống kê, F1 hướng dẫn, Ctrl+L đăng xuất, Ctrl+Q thoát.
