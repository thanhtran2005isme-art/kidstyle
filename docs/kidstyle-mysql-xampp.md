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
- Windows: chưa pull/build/test/import. Chưa xác minh XAMPP, phiên bản server, kết nối EF thực tế hoặc kiểm thử API/UI. Cần thực hiện trước khi xác nhận PASS.
- Dữ liệu SQL Server cũ: chưa đọc, sửa hoặc xóa. Không có chuyển dữ liệu lịch sử trong đợt này.

## Tiếp theo
Pull --ff-only origin main, build Backend, chạy xUnit, kiểm tra XAMPP, khởi tạo schema mới, kiểm tra CRUD thực tế của cả ba service; tạo tài khoản quản trị an toàn và dữ liệu sản phẩm trẻ em. Kiểm tra các dependency cảnh báo bảo mật và hồi quy giao diện trong giai đoạn tiếp theo.
