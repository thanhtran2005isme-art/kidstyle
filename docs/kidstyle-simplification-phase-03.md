# KidStyle — phase 3: core MySQL schema (2026-12-12)

## Source scope
Baseline: 51 tables. Fresh-install SQL now creates 35; static statement audit found 25 remaining FK references and 51 explicit indexes, all referencing retained tables. The init script expects 35 tables. Existing local database has NOT been migrated yet; it was last verified with 51 tables. No live data was deleted.

Retired (16): BoSuuTap, KhuyenMai, FlashSale, ChiTietFlashSale, Lookbook, LookbookHotspot, TrangTinh, MenuDieuHuong, CauHinhTrangChu, HomepageBlock, CuocHoiThoai, TinNhan, SanPhamEmbedding, LichSuDiem, DangKyNewsletter, GioiThieu.
Retained (35): NguoiDung, DanhMuc, SanPham, ThuocTinhSanPham, GioHang, DonHang, ChiTietDonHang, DanhSachYeuThich, DanhGia, DiaChi, MaGiamGia, Banner, TonKho_LichSu, CanhBaoTonKho, CauHinhCuaHang, LichSuThanhToan, ThongBao, NhatKyHoatDong, NhaCungCap, PhieuNhap, ChiTietPhieuNhap, TonKhoBienThe, PasswordResetToken, OtpCode, LoginActivity, EmailVerificationToken, BangSize, CauHoiSanPham, PhienXemSanPham, LichSuTrangThaiVanChuyen, VaiTro, QuyenHan, VaiTro_QuyenHan, NhanVien, LichSuDangNhapNV.

Admin/Customer DbContexts removed retired mappings. Product models and API mapping no longer access SanPham.BoSuuTapId. Auth DbContext unchanged. Chat services and old chat-only tests excluded from compilation, historical source retained. Added 3 EF model regression tests across all DbContexts (not executed yet); 3 catalog tests remain active. Legacy loyalty/referral/social columns and permission seeds are retained for compatibility; no account or permission deletion. CauHoiSanPham and PhienXemSanPham still have active product-detail calls, so deferred. BangSize and product attributes retained. Payment/inventory/audit tables retained even where not currently populated.

## FK audit and migration
Known dependency order: SanPham.BoSuuTapId FK and nullable column removed before BoSuuTap; ChiTietFlashSale before FlashSale; LookbookHotspot before Lookbook; TinNhan before CuocHoiThoai. MenuDieuHuong self-FK is removed with the empty table. Retired child tables referencing products/users do not require deleting those parents.

BACKEND/scripts/simplify-mysql-schema.ps1 defaults to read-only. It compares the actual table set to the exact 51-table baseline, checks row counts for all tables, refuses if any retired table has data or product collection references exist, checks actual incoming FK metadata, rejects unexpected cross-schema/inbound FKs and unsafe order, and refuses custom views/triggers/routines/events. With -Apply, all KidStyle services must be stopped, and other database sessions closed. A private mysqldump backup and SHA256 are created before DDL. Table row counts are rechecked; FK checks are never disabled. DDL auto-commits; script stops on failure and does not attempt automatic restore. On success, validates the exact 35-table set, absence of the retired product column and unchanged counts in retained tables. Backup is stored outside the repo under LOCALAPPDATA. The migration and backup have not been executed. Do not re-run bootstrap against an existing database.

## Next verification
Stop owned local stack, pull, build, run core EF/catalog tests, run dry-run, then apply only after successful preflight and backup. Restart services, verify categories, catalog, admin session and all retained APIs, then conduct actual customer/order CRUD with QA data. No live MySQL or runtime acceptance claimed for this phase yet.


## Execution and acceptance evidence — 2026-12-12
Supersedes the pending status above. User explicitly approved stopping the owned session and running the sequential commands.
- Owned session c6f6ca0f-6ef7-4cdf-a685-4657e609a585 stopped; termination confirmed.
- Backend build: PASS, seven projects, 22 warnings, zero errors. Core tests: 6/6 PASS (3 catalog + 3 EF model), zero failures/skips. 26 historical chat tests excluded intentionally, not counted as passing.
- Read-only preflight: PASS, actual 51 tables and 36 FK column references; all 16 retired tables empty, zero product collection references.
- Apply: PASS, private mysqldump created and SHA256 checked before DDL; 51 -> 35 tables; all 35 retained table counts unchanged; no FK checks disabled. Admin 1, categories 10, roles 4, permissions 41, role-permission rows 76, staff login logs 4, customer login logs 2; products/customers/orders empty. Backup path and hash are private local evidence, not stored in Git.
- Restarted approved launcher: session f9a1ad0a-04c9-4e7e-a7a2-6dbb82e07232; all four BE services listening, FE build PASS, gateway health/products and FE root HTTP 200.
- Direct gateway browser checks: categories/products/banners/shipping providers HTTP 200; retired collections 404; unauthenticated admin products/account/cart 401. 8/8 expected statuses.
- Fresh browser smoke home/products/cart/login/register PASS; no horizontal overflow at 375/768/1280. Captured console/page/http errors zero; network capture capped, with dropped records. Admin dashboard redirects to staff login after restart. Existing admin row preserved, but authenticated admin and customer workflows not retested; no successful login or CRUD claim.
- Remaining: 22 build warnings, large FE chunk warning, legacy shipping provider display name, actual authenticated CRUD/order regression, seed QA product/customer data. No backup restoration test performed.
