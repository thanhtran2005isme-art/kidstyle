# KidStyle QA — TS_18 / TS_19 (2026-12-13)

Source: KidStyle_280_TestCase_Katalon_25_Nhom(1).docx pages 40–44. TS18 product list 18 cases; TS19 product detail 12 cases. Original IDs preserved, total authored 212/280 across 19/25 planned suites. Prior accepted 180 PASS, 2 conditional BLOCKED.

## Baseline
SQL verified original 12 QA-KS seed products and 72 seed variant records; current public catalog has 17 active child products, including five retained QA-TS08 products. CatalogChecks checks exact seed subset counts/identities AND all actual UI IDs/prices against independent SQL queries, without resetting or hiding historical data. Page-size 12 and ordering are verified across every page. TC18-18 creates one owned product and hides/removes only that fixture. TC19 uses original QA-KS-001/012, verifying baseline specific stock (110/Trắng=6; 29/Đen=1; 30/31 Đen=0; 30/Hồng=1). TC19-06 uses a new isolated verified QA account instead of C1; no cart row should be created; disables the account afterward. TC19-03 seed has one unique image; checks thumbnail selection and matching loaded main image, not a multi-image gallery.

## Code changes
- ee7b044 ProductDetail renders fetched kids size-chart rather than hard-coded adult S–XXL, exposes available stock for chosen size including 6, marks variant loading, clears stale detail on error, and labels size dialog/close.
- f930fa6 ProductListPage exposes loading/error separately, accessible filter pressed/selection, pagination labels/current page, minmax(0,1fr) grid.
- cf22eb6 CatalogChecks and 96d83a1 DetailChecks keyword snapshots. 18 and 12 local test cases; ordinary combined TS_18_19_Sequential uses identical original IDs in order.
- Windows pulled f930fa6, frontend build PASS (existing large bundle warning), Vite dev server already running on localhost:5173. No backend change required.
- Initial execution 20261213_155207 started 15:52:07 ICT. No new PASS counted until final report. Prior blocked cases unchanged (TC12-04 and TC16-12).
