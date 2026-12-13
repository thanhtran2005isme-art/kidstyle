# KidStyle: fixture-based Katalon optimization — 13 December 2026

Scope: 11 existing suites, 118 original cases. TS01 authentication assertions unchanged. TS02–TS11 setup paths refactored where redundant UI setup was used. Do not treat historical PASS as post-refactor PASS.

## Design
- Local QA-only MySQL 127.0.0.1:3306/kidstyle through existing XAMPP executable; refuse unexpected seed database (QA-KS-001 and QA-NCC-01 guards).
- Unique QA-FX-* product and supplier keys, synthetic qa-order-* customer addresses, isolated order and review fixtures. BCrypt generated locally from synthetic passwords. No production API, no existing account credentials, no modification of admin records.
- SQL fixtures are preparation, not replacements for the operation under test. UI creates products/categories/suppliers/receipts/coupons in creation cases and checks their invalid inputs. Inventory adjustment, order status transition, coupon apply/rejection, lock/unlock, review moderation/reply/delete all remain UI actions.
- Independent product fixtures for TS03 edit scenarios; use draft records for filtering. Category filter checks both named seed records and all returned rows matching category, no longer assumes exactly two catalog entries when additional QA fixtures exist.
- TS02-03 generates a pending order after dashboard baseline, TS02-04 generates shipping order and completes it through UI, no externally supplied order code needed.
- TS05 initializes six units without UI receipt; TS07 creation tests still submit actual receipt UI, search/cancel tests seed receipt plus stock/history.
- TS08 seeds initial order states and stock/coupon counters; detail TC08-08 keeps real checkout on required seed product QA-KS-001. TC09-07/08 still test actual customer login in new browser. TS10-10/11 retain checkout verification; TS11 creates completed orders and review fixtures without going through customer checkout.
- Teardown removes unreferenced fixture products/reviews and suppliers where appropriate, otherwise retains synthetic order/receipt/history records and hides fixture products for audit. Not a database-wide reset. Original seed QA10 may be incremented during TS08-14 setup then must be restored by actual cancellation. Avoid concurrent runs of suites that compare global counts.
- Per-case admin login remains to preserve browser isolation and reuse existing credential configuration; no session-sharing optimization yet. No application production source changes in this refactor.

## Implementation
Versioned keyword snapshots under qa/katalon/Keywords/kidstyle/qa and two TS02 scripts under qa/katalon/scripts/TS_02_Dashboard. Actual Katalon project scripts edited in place. Fixture helper commits f329fc6, 39f214e, d65145a.

## Execution
- Pre-refactor TS11 20261213_130137: 2 PASS, 1 ERROR (product setup), 1 incomplete, 2 not run.
- Refactor TS11 20261213_132127: MariaDB collation setup error (1267); fixed explicit collation and transaction guard.
- 20261213_132341: six setup errors from PHP CLI quoting (exit 255); switched to stdin PHP bcrypt generator.
- 20261213_132559: third execution started 13:25:59 ICT; final report pending.
- Created TS_Regression_Fixtures_01_10 with 15 existing representative cases, to run sequentially after TS11. Full 118-case regression pending. No measured full-suite speedup yet.

## TS11 optimized acceptance
- Full TS11 20261213_132559: 6/6 PASS; completed ~13:28:40 ICT. Duration approximately 161s (2m41s). All review cases completed on one run with isolated SQL setup, no browser purchase/registration/stock receipt setup. Historical 20261213_130137 had 2 PASS and was interrupted after ~12 minutes. Do not calculate exact speedup from that incomplete run.
- TS_Regression_Fixtures_01_10 started 13:29:05 ICT, execution 20261213_132905. 15 existing representative cases; final result pending. No full post-refactor regression of 118 cases yet.

## Representative regression, 13:38 ICT
- 20261213_132905: 12/15 PASS, 1 FAIL, 2 ERROR. TS03-05 failed because QA catalog has grown beyond one 8-row page. TS10-09/11 failed because fixture was inserted after coupon list was fetched, while same-route search reused old in-memory data. No production application bug inferred from these setup/assertion failures.
- 69b098c: inspect all pages for category and status assertions, retain expected seed membership and excluded fixture checks. 9fa9dd8: reload coupon route after SQL fixture insert and assert new row before executing actual UI operation.
- Retest TS_Regression_Fixtures_Retest 20261213_134042: 6 existing cases (03-05/06 and 10-09/10/11/12), running; full 118-case regression still pending. Historical results preserved.

## Final representative regression acceptance
- Retest 20261213_134042 completed 13:45:09 ICT: 6/6 PASS, 0 FAIL/ERROR/skipped, duration 4m27s. All three prior regression failures resolved; adjacent cases TC03-06, TC10-10 and TC10-12 also PASS.
- Consolidated unique post-refactor representative coverage: 24/24 PASS (12 initially passing representative cases, 6 retest cases including 3 additional cases, and full TS11 6 cases). All 11 suites represented. Full 118-case post-refactor regression not executed; historical acceptance remains 118/280, not a fresh 118/118 regression result.
