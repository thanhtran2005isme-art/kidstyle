# Giai đoạn 01 — giới hạn catalog trẻ em và chuyển đổi nhận diện ban đầu

- Ngày: 2026-12-12.
- Nhánh: main.
- Baseline kế hoạch: af0b7bd227393b28d63f82e61c69fdfb37e5ee94.
- Commit mã nguồn cuối của đợt này: efe6eb4a61be75f707f7eedd9b0cf16737377cdb.
- Trạng thái: đã commit và kiểm tra danh sách diff trên GitHub; **chưa build/chạy test/nghiệm thu**.

## Đã triển khai
- Dùng quy ước dữ liệu hiện có Gender/GioiTinh = "Tre em". ProductService giới hạn danh sách, chi tiết ID/slug, related, mới/bán chạy/sale trước phân trang; thêm lọc AgeGroup và Subcategory, trả AgeGroup trong DTO.
- Text search, suggestion, image search và image indexer giới hạn sản phẩm trẻ em. Flash sale public loại sản phẩm không đủ điều kiện.
- Cart add/update/reorder/cross-sell và tạo đơn kiểm tra phạm vi kinh doanh; giữ dữ liệu và đơn cũ. Cart controller trả 400 cho lỗi nghiệp vụ.
- Admin product create từ chối loại sản phẩm người lớn; update chặn mở bán sản phẩm người lớn, lưu NhomTuoi và Menu. UI tạo/sửa ưu tiên danh mục trẻ em, nhóm tuổi, size; không tự động phân loại lại hàng cũ.
- Thay menu desktop/mobile bằng taxonomy trẻ em, chuyển hướng /women và /men sang /kids. Thêm sơ sinh, giày dép, phụ kiện; chỉnh URL filter danh mục, sửa ánh xạ totalCount.
- Đổi tên tại header/footer, SEO và README; thêm SVG fallback tạm thời, bỏ review mẫu và ảnh người lớn khỏi fallback home; loại route người lớn khỏi sitemap.
- Thêm 3 xUnit regression tests trong BACKEND/API.Customer.Tests/KidStyleCatalogTests.cs: lọc trước phân trang, không lộ chi tiết/related người lớn, lọc độ tuổi/danh mục.

## Giới hạn và việc chưa làm
- Chưa pull Windows, lint, build, test, kiểm thử browser/API. Không đánh dấu PASS.
- Chưa chạy migration/seed hoặc xóa dữ liệu; không giả định database cũ là database riêng của KidStyle. Dữ liệu cũ có thể làm catalog mới trống; cần rà soát SQL Server trước khi tạo dữ liệu trẻ em.
- Chưa tạo trường đối tượng bé trai/bé gái/dùng chung độc lập; đang dựa vào taxonomy danh mục con và nhóm tuổi hiện có.
- Chưa hoàn thiện API filter size/màu/collection, quản trị danh mục/thuộc tính, xác thực độ tuổi/size server, wishlist, chatbot, collection/lookbook, nội dung CMS và nhận diện ở các trang còn lại. Banner hoặc blocks từ DB cũ vẫn có thể hiện nội dung cũ. Menu hiện dùng taxonomy cố định trong giai đoạn chuyển đổi; cần đồng bộ danh mục động sau khi seed.
- SVG chỉ là đồ họa tạm thời, không phải thiết kế UI cuối. Không thay toàn bộ logo, PWA, asset, email.
- Kiểm tra các regression test đã có, đặc biệt các nghiệp vụ phụ thuộc dữ liệu người lớn.

## Checklist nghiệm thu tiếp theo
1. Pull --ff-only origin main ở workspace kidstyle; đối chiếu HEAD và trạng thái Git.
2. Kiểm tra .NET SDK, Node/npm; cài dependencies nếu thiếu; chạy dotnet build, dotnet test, npm lint và build.
3. Xác định database riêng, schema và kết nối đã che thông tin nhạy cảm; thiết kế migration/seed không phá hủy.
4. Chạy FE và các service, kiểm thử API danh sách, detail, search, filter, cart/order, flash sale và admin; kiểm thử menu desktop/mobile, Console và Network.
5. Nếu lỗi sửa trên GitHub, pull và chạy lại; ghi bằng chứng PASS/FAIL thực tế.
