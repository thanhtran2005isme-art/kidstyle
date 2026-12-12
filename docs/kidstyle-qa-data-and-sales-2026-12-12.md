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
