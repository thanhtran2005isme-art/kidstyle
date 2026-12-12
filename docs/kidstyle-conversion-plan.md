# KidStyle — chuyển đổi sang thời trang trẻ em

Ngày: 2026-12-12
Baseline: 3706467c5d8028fdca21ad1df022647bf00858b6
Trạng thái: Đã khảo sát mã nguồn và thiết kế phạm vi; chưa triển khai/nghiệm thu chức năng.

## Mục tiêu
KidStyle là website mua sắm và quản lý cửa hàng thời trang trẻ em. Khách mua hàng có thể là phụ huynh. Loại bỏ thời trang người lớn khỏi danh mục kinh doanh mới; giữ phụ kiện, giày dép phù hợp trẻ em. Giữ kiến trúc React/TypeScript, ASP.NET Core, SQL Server, Gateway, Auth, Admin và Customer.

## Phát hiện baseline
- App.tsx, Header.tsx, Home.tsx và productTaxonomy.ts vẫn có menu, route và nội dung Nam/Nữ người lớn.
- ProductService.cs và SearchService.cs truy vấn sản phẩm active không giới hạn trẻ em; các luồng image search, collection, flash sale, wishlist, cart và chatbot cần rà soát riêng.
- AdminProductAdd.tsx cho phép menu nu/nam/treem; AdminCategories.tsx còn taxonomy người lớn.
- Product.Gender và SanPham.GioiTinh hiện kiêm phân loại đối tượng. AgeGroup/NhomTuoi đã tồn tại trên model, nhưng ProductFilterDTO chưa khai báo AgeGroup; AdminProductsController.Update chưa gán NhomTuoi và Menu.
- KaitoKid_Database.sql có seed thời trang người lớn, bộ sưu tập công sở, menu cũ và size người lớn.
- README và nhận diện Kaito Kid Shop cần chuyển thành KidStyle. Hình ảnh cần kiểm tra nội dung và quyền sử dụng.

## Mô hình mục tiêu (đề xuất)
- Đối tượng: bé trai, bé gái, dùng chung; giữ trường phân loại trẻ em độc lập với giới tính hoặc quy ước dữ liệu tương thích, không gán Nam/Nữ người lớn thành trẻ em tự động.
- Nhóm tuổi gợi ý: 0–2, 3–5, 6–8, 9–12, 13–16 tuổi (tương thích taxonomy hiện tại); có thể tinh chỉnh theo danh mục thực tế.
- Danh mục: áo, quần, váy/đầm, đồ bộ, áo khoác, đồ ngủ, giày dép, phụ kiện trẻ em. Size theo tuổi/chiều cao (cm), size giày riêng; không áp một bảng size chung cho mọi sản phẩm.
- Giữ giá, tồn kho, SKU theo biến thể, đơn hàng, thanh toán, giao hàng, quản lý nhà cung cấp, nhân viên, báo cáo, đánh giá, chatbot, tìm kiếm ảnh/giọng nói.

## Các nhóm triển khai
1. P0 — dữ liệu và contract: kiểm tra schema/data thật, quy ước đối tượng/tuổi/size, sửa contract API, migration có thể kiểm tra, seed trẻ em và hình ảnh hợp lệ. Không xóa lịch sử giao dịch; vô hiệu hóa sản phẩm ngoài phạm vi sau khi xác minh tác động.
2. P0 — danh mục public: áp dụng quy tắc trẻ em nhất quán trước phân trang ở API danh sách/chi tiết/tìm kiếm/suggestion/ảnh/khuyến mãi/collection; kiểm tra cart và đặt hàng. API truy cập ID trực tiếp không được vượt phạm vi.
3. P0 — quản trị: tạo/sửa sản phẩm, danh mục, biến thể, nhóm tuổi, kích thước; validation server; kiểm tra quyền, stock, lịch sử giao dịch.
4. P1 — UI và branding: desktop/mobile, header, home, SEO, footer, bộ lọc, chi tiết, bảng size, collection/lookbook; route người lớn chuyển hướng hợp lý; thay banner và asset người lớn; cập nhật tên KidStyle.
5. P1 — nội dung động: menu/banner/homepage blocks, cài đặt, email, chatbot, sitemap và dữ liệu cache. Không chỉ sửa fallback frontend.
6. P1 — hồi quy: unit/build, migration trên database test độc lập, browser/UI/API/Console/Network, test CRUD sản phẩm, filter tuổi/size, tìm kiếm, biến thể, cart, checkout, order, kho, RBAC. Katalon/Postman/JMeter theo phạm vi được chốt.

## Điều kiện nghiệm thu
- Catalog mới không chứa sản phẩm người lớn; truy cập trực tiếp ID/slug hoặc API cũng không làm lộ chúng.
- Bé trai/bé gái/dùng chung và độ tuổi lọc đúng; phân trang, tổng số, tồn kho và biến thể nhất quán.
- Admin không thể tạo mới sản phẩm người lớn qua UI hoặc API; nhóm tuổi lưu được khi sửa.
- Đơn hàng cũ, tồn kho và liên kết dữ liệu không bị mất; database mẫu mới độc lập với hệ thống nguồn.
- Không còn menu/route/ảnh/banner quảng cáo người lớn trên giao diện public; desktop/mobile không lỗi console hoặc network bất thường.
- Không kết luận PASS nếu chưa có bằng chứng chạy thực tế.

## Quy trình
GitHub-first: đọc docs/commit/code → thiết kế → sửa và kiểm tra diff/commit GitHub → pull Windows workspace kidstyle → lint/build/migration/test → nghiệm thu browser → sửa lại nếu FAIL → cập nhật docs cùng commit SHA và bằng chứng. Không push dữ liệu bí mật, không chạy migration phá hủy trên DB chưa xác định.
