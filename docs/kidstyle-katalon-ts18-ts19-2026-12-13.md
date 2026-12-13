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

## Environment recovery and initial regression
- 20261213_155207: all 30 recorded ERROR before execution due to SWTError: No more handles; no website assertions executed. Isolated 20261213_155428 could not execute.
- After Katalon session recovery, TC18-01 20261213_160652 revealed a Groovy SQL regex anchor compilation error. First patch 140d73f did not resolve it; restored correct literal in 6920b0a. 20261213_160858 revealed inherited filter method signature collision; fixed in 00b1d1e by renaming catalogFilter. 
- TC18-01 20261213_160948 PASS 1/1 after both corrections; original 12 seed rows plus actual active child catalog reconciled. Full 30-case run 20261213_161025 submitted, pending report. Cumulative confirmed PASS 181/280, 2 conditional BLOCKED, 29 not accepted yet, 68 unimplemented.

## Final acceptance
- Full run 20261213_161025 completed at 16:14:25 ICT: 29/30 PASS, 1 ERROR, 0 FAIL, duration 239.259s. TS18-01–17 and all TS19-01–12 passed. TC18-18 stopped before page reconciliation because SQL rows used numeric IDs but QaFixtures returned a string ID; the fixture was present in SQL.
- 6efd50b: compare the numeric fixture ID and exact owned SKU, retaining all pagination, page size, ordered ID, duplicate and return-page checks. Targeted retest 20261213_161556 completed PASS 1/1, 0 FAIL/ERROR. Consolidated TS18 18/18 PASS, TS19 12/12 PASS from latest per-case evidence, not a fresh full-suite rerun after the final keyword fix.
- Total accepted 210/280 PASS (75%), 2 conditional BLOCKED (TC12-04, TC16-12), 68 not implemented. Authored 212/280 across 19/25 planned suites. Next TS20 cart (14 cases), TS21 checkout/payment (18 cases).
