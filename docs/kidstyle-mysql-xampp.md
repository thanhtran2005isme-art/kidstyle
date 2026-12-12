# Chuyển đổi KidStyle sang MySQL/MariaDB (XAMPP)

Ngày: 2026-12-12

## Phạm vi
- API.Auth, API.Admin, API.Customer dùng chung database kidstyle.
- Giữ ASP.NET Core .NET 10, EF Core 10.0.14; provider Microting.EntityFrameworkCore.MySql 10.0.14.
- API.Gateway và frontend không thay đổi giao thức.
- Cấu hình local mặc định: 127.0.0.1:3306, root không mật khẩu, MariaDB 10.4.32 (cần xác minh phiên bản thực tế). Không sử dụng cấu hình này cho production.
- SQL Server migrations lịch sử giữ trong Git nhưng được loại khỏi compile. Khởi tạo bằng BACKEND/Database/kidstyle-mysql.sql, không chạy dotnet ef database update cho migration cũ.

## Khởi tạo
1. Start MySQL trong XAMPP.
2. Tại thư mục gốc: powershell -NoProfile -File BACKEND/scripts/init-mysql-xampp.ps1
3. Script chỉ kết nối 127.0.0.1, từ chối import nếu database kidstyle đã tồn tại, kiểm tra exit code và 51 bảng. Không DROP/TRUNCATE. Nếu import lỗi có thể còn schema mới một phần; cần kiểm tra trước khi chạy tiếp.
4. Nếu vị trí XAMPP khác, dùng tham số -MySqlExe. Nếu cổng khác, dùng -Port và cập nhật ConnectionStrings__DefaultConnection của cả ba service.
5. Mật khẩu và tài khoản khác cấu hình local phải đặt riêng, không commit bí mật.

## Schema
51 bảng, 62 câu lệnh CREATE INDEX; chuyển kiểu dữ liệu, khóa tự tăng, thời gian UTC, khóa ngoại. Bổ sung 5 cột còn thiếu khi đối chiếu model. Seed danh mục trẻ em và phân quyền, không sao chép dữ liệu, mật khẩu hay tài khoản cũ. Chưa có admin, sản phẩm hoặc đơn hàng mới; cần tạo dữ liệu kiểm thử riêng.

## Nghiệm thu
- GitHub: đã thay đổi provider, cấu hình kết nối, csproj, schema SQL, script bootstrap, README.
- Static review: đếm bảng/index, kiểm tra thứ tự khóa ngoại và các từ khóa SQL Server còn sót trong schema mới.
- Windows (commit 3973e09): pull fast-forward 17 file thành công; dotnet build PASS, 0 error/46 warning, 37.35s; dotnet test PASS 29/29 (SQLite in-memory, chưa phải MariaDB integration test).
- XAMPP: bootstrap PASS, server 10.4.32-MariaDB, 51 bảng, 10 danh mục, 41 quyền, 4 vai trò; không import tài khoản hoặc dữ liệu cũ. Exit code 0.
- Chưa kiểm thử kết nối EF trên MariaDB, API/UI hoặc CRUD thực tế. Chưa nghiệm thu website hoàn chỉnh.
- Dữ liệu SQL Server cũ: chưa đọc, sửa hoặc xóa. Không có chuyển dữ liệu lịch sử trong đợt này.

## Tiếp theo
Kiểm tra CRUD thực tế của cả ba service trên database kidstyle; tạo tài khoản quản trị an toàn và dữ liệu sản phẩm trẻ em. Kiểm tra các dependency cảnh báo bảo mật và hồi quy giao diện trong giai đoạn tiếp theo.
