# KidStyle QA — TS_12 / TS_13 (2026-12-13)

Source: KidStyle_280_TestCase_Katalon_25_Nhom(1).docx pages 27–30. TS12 8 banner cases; TS13 8 statistics/report cases. Original IDs preserved, total authored cases 134/280. Use isolated local fixtures, not repetitive UI setup.

## TS12
BannerChecks creates/deletes only exact unique QA Banner titles with /images/qa/banner-ts12.png. Dedicated 640x240 PNG generated locally in public/images/qa; no existing image replaced. Case 12-02 creates through UI; 12-05/07/08 use fixtures and actual edit/disable/delete UI. Homepage checks verify the rendered image and link, and fallback after removal. Case 12-04 is conditional [ĐK]: current banner editor accepts URL only, has no upload widget, so mark explicitly BLOCKED (Katalon ERROR) if absent, not PASS. No upload subsystem added outside test scope.

Fixes: e5e83b0 persists banner toggle to backend, displays save errors, uses AdminPageDialog; b0858f8 preserves date fields; e615ab8 validates required fields/type/status/date and length at API; 329503f fallback image on homepage.

## TS13
ReportChecks seeds independent QA orders with explicit UTC timestamps, compares UI totals and status counts against SQL for the same calendar-day interval, and cross-checks order list. Only the actual completion action is performed through order UI in TC13-08. Retain synthetic transactions for audit, cancel pending test orders at cleanup and hide QA products.

Fixes: 264dc67 consistent explicit date bounds and actual completed item quantities and line revenue, deterministic top product sorting; 00570aa/e3e4312 report client/custom date filter and validation, load errors, all-status order count, quantity and status detail table; 2b8e0fb order date filter normalized to local calendar. Revenue definition remains completed orders by creation date. Product revenue is gross line revenue, not order-level net revenue after discount/shipping. Existing unrelated report categories and new customer/trend metrics not expanded by this change.

## Deployment
Windows fast-forward pull to 1b10c8f; backend rebuilt and local services restarted via session 9b2d1a89-5367-496b-abb2-084c85a4155c. Gateway, public product API and frontend HTTP 200. Frontend build PASS (bundle-size warning). BannerChecks and ReportChecks versioned in qa/katalon/Keywords/kidstyle/qa. Created 8 cases in each original suite. TS12 first full Chrome run 20261213_140045, TS13 to run separately to reduce resource contention. No new UI PASS claimed until reports finish. Previous cumulative acceptance 118/280; 134/280 implemented.

## TS12 initial acceptance and TS13 sequential execution
- TS12 20261213_140045: completed 14:03:59 ICT, 7/8 PASS, 0 FAIL, 1 ERROR (conditional TC12-04 BLOCKED because upload widget is absent). All available banner functions passed in one execution, including homepage display, click, hide, deletion/fallback. Do not count TC12-04 as PASS.
- 57f52e5 adds reproducible local image generator BACKEND/scripts/prepare-katalon-banner-fixture.ps1; Windows verified PNG HTTP 200 image/png. The generated PNG is a local untracked QA artifact, not a real banner image.
- TS13 full suite 20261213_140424 started 14:04:24 ICT after TS12 ended. Final report pending. Cumulative confirmed 125/280 (118 previous + 7 TS12); implemented 134/280.

## Final acceptance, 2026-12-13
- TS13 full run 20261213_140424 completed 14:10:55 ICT: 8/8 PASS, 0 FAIL, 0 ERROR, 0 skipped/incomplete, duration 390.557 seconds (~6m31s). TC13-01 through TC13-08 all passed in the same execution, including database reconciliation, invalid date input, order-status comparison, product quantity and actual order completion followed by refreshed revenue.
- TS12 full run 20261213_140045: 7/8 PASS, 0 FAIL, 1 ERROR representing TC12-04 conditional BLOCKED (upload widget absent). Do not count this as PASS; no new upload functionality added because the plan explicitly conditions the test on an existing upload widget.
- TS12–TS13 consolidated 15/16 PASS, one conditional BLOCKED. Cumulative authored 134/280 (47.86%); accepted PASS 133/280 (47.50%), with historical PASS preserved for TS01–11. TS13 accepted in full, TS12 applicable cases accepted only. Full post-refactor regression of earlier 118 cases still not performed.
- Next original suite TS14 (16 staff/settings cases); preserve Super Admin and use isolated QA accounts.

## Conditional case resolved (2026-12-13)
- TC12-04 was previously BLOCKED because there was no upload widget. Implemented authenticated local banner upload (PNG/JPG/JPEG/WebP, up to 5 MB, file signature/content type checks, generated storage names and constrained public image route). TC12-04 20261213_165338 PASS: TXT and text disguised as PNG rejected, no banner row created. TC12-02 20261213_165547 PASS: valid PNG uploaded, persisted and rendered. TS12 consolidated 8/8 PASS; TS13 unchanged. Full suite not rerun after upload change.
