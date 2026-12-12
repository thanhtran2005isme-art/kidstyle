# KidStyle — QA data and simplified sales (2026-12-12)

Source head verified locally: f116d7d8704a7acbb8153a7d10bdfb91b54a3ec8. Existing 35-table schema is unchanged.

## One-time QA fixture
BACKEND/Database/kidstyle-qa-seed.sql and BACKEND/scripts/seed-qa-data.ps1 prepare 12 children's products across six existing child categories; 72 variants, 18 distinct sizes, 9 colors, 400 units (including one low-stock product and zero-stock variants), 3 suppliers, 3 receipts, 70 positive receipt lines and matching stock-history entries, 3 fictional customers with 3 addresses, coupon QA10, and illustrative local SVG images. Total purchase cost VND 43,096,000. No sales, payments or fake completed orders seeded. The 18 distinct sizes include shoe sizes; child garment size guide uses reference height only.

Script requires stopped services, 35 tables, and empty target tables; transaction with SQL CHECK guards and no --force. Generates three distinct local BCrypt passwords, stores them outside the repository in LOCALAPPDATA/KidStyle-QA, never prints them. No staff insert/update/delete. Existing data is never overwritten. Seed has NOT been executed; SQL runtime behavior and customer credentials are unverified. Previous server session f9a1ad0a-04c9-4e7e-a7a2-6dbb82e07232 was timed out when inspected. Keep services stopped for seed. The SQL template must not be imported directly because password placeholders require local replacement.

## Changes
Simplified dashboard, products, orders, inventory, customers, reports by removing redundant hero/overview content. Retained CRUD/navigation. Other admin screens and full responsive design not redesigned. Cart validates positive quantity, rejects unknown variants and excess stock; FE propagates failure rather than false success. Single internal standard delivery option: VND 30,000 per order, estimated 72 hours for QA (not a real delivery commitment). Server derives shipping fee and rejects unsupported service/payment codes, validates coupon and stock, saves order in serializable transaction. Automatic combo retired; old API returns ineligible for compatibility. Removed misleading free shipping text. Order and cart sequential regression tests cover reserve/release, stock, invalid quantity/variant, checkout coupon, shipping fee, ownership and cancel restoring stock/coupon. External email stubbed during tests. No production payment or delivery initiated.

## Evidence
- GitHub changes pulled successfully.
- dotnet build BACKEND/BACKEND.slnx: 7 projects, PASS, 0 errors, 22 warnings.
- dotnet test BACKEND/API.Customer.Tests/API.Customer.Tests.csproj: 12/12 PASS, zero fail/skip (6 existing + 6 new cases). SQLite in-memory relational database, not live MySQL or browser integration.
- First FE build failed due to JSX remnants after removing combo UI. Fixed on main f116d7d and pulled. Final npm run build PASS; 880 modules, JS 1461.95 kB gzip 389.35 kB, CSS 599.32 kB; chunk-size warning remains.
- No runtime browser or authenticated customer/admin workflow executed in this phase. Seed command needs explicit approval. Next: run seed script, check counts, start approved launcher, verify catalog/product detail and logged-in customer/admin; perform COD QA order, admin handling, cancellation, stock and coupon reconciliation. No real payment/fulfillment or outbound communication. Parallel load and admin state transition/import atomicity need separate tests.

## Commands
From workspace root: powershell -NoProfile -File BACKEND/scripts/seed-qa-data.ps1
After successful seed: powershell -NoProfile -File BACKEND/scripts/run-kidstyle-local.ps1


## Live MySQL seed and browser verification
- Approved seed executed successfully (8.659s), exit 0, QA_SEED_COMMITTED. Database contains 12 products, 27 attribute rows, 72 variants, 400 units, 3 suppliers, 3 stock receipts, 70 receipt lines, 70 inventory history rows, 3 customers, 3 addresses, 12 size-guide rows, 1 coupon. Staff unchanged. Generated password file stored privately outside Git. No order/payment created.
- Local launcher session c9451bef-0521-4528-9880-be6cf5fe689f: BE build 0 errors/22 warnings; FE build PASS (large chunk warning remains); all four services listening, health/products/FE root HTTP 200.
- Nine fresh Chrome page checks: home, products, category (2 boy shirts), sale, search (polo 1), product 1, product 12 (4 units low stock), cart empty, checkout redirect; assertions PASS, 375/768/1280 no horizontal overflow, captured console/page/HTTP errors zero, network capture dropped records beyond cap. Actual CDP navigation to product 1, select size 110 and blue, click Buy Now, correctly redirects unauthenticated visitor to login. Admin protected route redirects to staff login.
- Direct API checks via browser: product 1 variants (6 rows, 36 units), product 12 variants (4 positive-stock rows, 4 units), shipping providers (only mock KidStyle internal delivery) HTTP 200; unauthenticated admin products and customer orders HTTP 401, expected. Zero-stock variants omitted by API, not proof of physical deletion.
- FAIL: actual catalog size filter 56 returns 12 products instead of 1; black color filter returns 12 instead of 2. Filter UI changes but results unchanged. Catalog size options omit shoe sizes; product detail retains sample size M text, 499k free shipping claim, unverified hotline and service claims, incompatible with fixed fee. These are open defects. No fixes applied in this verification turn.
- BLOCKED: both Chrome user and staff sessions unauthenticated. Private generated credentials require interactive login; no password bypass or credentials exported. Full COD placement, admin CRUD/status changes and actual MySQL stock/coupon reconciliation not performed. Existing 12/12 automated test results remain SQLite-only. User needs to sign in with QA customer and admin accounts in the MCP-accessible Chrome profile before authenticated E2E testing. No real payment, external delivery or order submission occurred.


## Catalog fix acceptance — 2026-12-12
Source commit tested: 5c20976f259bc3ed2cf30fcc7d1b7df2ecb545a3. BUG-018–023 fixed in source and retested on the live local MySQL QA catalog.
- Stopped user-approved owned session a0f1f2af-6bb1-4cfa-bc52-1cf3b4796b48; termination confirmed. Resolved locked DLL build errors MSB3027/MSB3021 by stopping the running services. Backend build PASS (7 projects, 22 warnings, 0 errors); SQLite automated suite 13/13 PASS, 0 failed/skipped. FE build PASS; chunk-size warning remains.
- Restarted launcher session a1ec01fa-8df3-407b-a7ac-f26556ad1f0e; all four backend services listening, gateway health and products and FE root HTTP 200.
- Actual Chrome clicks: size 56 -> 1 result, black -> 2, shoe size 29 -> 1, blue -> 2, size 56 + black -> 0, size 29 + black -> 1, clear filter -> 12. All seven PASS. Direct gateway filter requests confirmed totals 1/2 before page-size-1 pagination and combined pair totals 1/0; filter-options HTTP 200 with 18 sizes and 9 colors. Product 12 variants HTTP 200 with 6 rows including two zero-stock black variants.
- Product details 1 and 12: shipping tab and size guidance text corrected; former fake model size M, free-shipping 499k, hotline, unsupported delivery and quality claims absent from captured page text. Both PASS. Actual Chrome variant selection: black sizes 30/31 disabled; selecting black 29 (one unit) disables increase quantity; changing to pink makes size 30 available. PASS.
- Responsive checks on four single-filter cases and both detail cases: no horizontal overflow at 375/768/1280, no captured console/page/HTTP errors. Network capture remains bounded and may omit requests. No database migration, order placement or actual payment performed. Existing customer session was visible on last interactive detail snapshot; authenticated COD and admin workflow not exercised in this fix acceptance. Not claiming full application acceptance.
